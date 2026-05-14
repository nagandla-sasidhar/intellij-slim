package dev.slim

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

/**
 * SLIM Lexer — line-oriented, state-machine based.
 *
 * State encoding (stored as Int for IntelliJ restart):
 *   bit 0: 0 = header zone, 1 = body zone
 */
class SLIMLexer : LexerBase() {

    companion object {
        private val DIRECTIVE_KW = setOf("CALL", "ASSERT", "YIELD", "EMIT", "LOG", "ABORT", "WAIT", "RETRY")
        private val HEADER_RE    = Regex("""^@(\+?)([a-z][a-z0-9_-]*)\s*:""")
        private val SCHEMA_RE    = Regex("""^:[a-z][a-z0-9_-]*\s*$""")
        private val VAR_RE       = Regex("""\$[a-zA-Z][a-zA-Z0-9_]*""")
    }

    private lateinit var myBuf: CharSequence
    private var myEnd        = 0
    private var myPos        = 0          // end of current token (= start of next)
    private var myTokStart   = 0
    private var myTokType: IElementType? = null
    private var myInHeader   = true

    // Sub-line token queue: (type, absStart, absEnd)
    private val myPending = ArrayDeque<Triple<IElementType, Int, Int>>()

    // ── Lexer lifecycle ──────────────────────────────────────

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        myBuf      = buffer
        myEnd      = endOffset
        myPos      = startOffset
        myTokStart = startOffset
        myInHeader = (initialState and 1) == 0
        myPending.clear()
        advance()
    }

    override fun getState(): Int      = if (myInHeader) 0 else 1
    override fun getTokenType()       = myTokType
    override fun getTokenStart(): Int = myTokStart
    override fun getTokenEnd(): Int   = myPos

    override fun advance() {
        // Drain pending sub-line tokens first
        if (myPending.isNotEmpty()) {
            val (t, s, e) = myPending.removeFirst()
            myTokType = t; myTokStart = s; myPos = e
            return
        }

        if (myPos >= myEnd) { myTokType = null; return }

        // Scan to end of line
        val ls = myPos
        var le = ls
        while (le < myEnd && myBuf[le] != '\n') le++
        val lineEnd   = if (le < myEnd) le + 1 else le  // include \n
        val lineText  = myBuf.subSequence(ls, le).toString()

        // Tokenize the line into pending list
        tokenizeLine(lineText, ls, lineEnd)

        // Emit first pending, queue rest
        if (myPending.isNotEmpty()) {
            val (t, s, e) = myPending.removeFirst()
            myTokType = t; myTokStart = s; myPos = e
        } else {
            // fallback: whole line as plain text
            myTokType = SLIMTokenTypes.PLAIN_TEXT; myTokStart = ls; myPos = lineEnd
        }
    }

    // ── Line tokenizer ───────────────────────────────────────

    private fun tokenizeLine(line: String, offset: Int, lineEnd: Int) {
        myPending.clear()
        val t = line.trim()

        if (t.isEmpty()) {
            // Blank line: terminates header zone
            if (myInHeader) myInHeader = false
            myPending.add(Triple(SLIMTokenTypes.PLAIN_TEXT, offset, lineEnd))
            return
        }

        if (myInHeader) {
            val m = HEADER_RE.find(t)
            if (m != null) {
                val indent   = line.indexOf(t[0])
                val isLlm    = m.groupValues[1] == "+"
                val atAbs    = offset + indent              // '@'
                val keyAbs   = atAbs + if (isLlm) 2 else 1  // skip '@' or '@+'
                val colonAbs = offset + indent + m.range.last + 1  // after ':'
                val valAbs   = colonAbs  // includes the space after ':'

                myPending.add(Triple(SLIMTokenTypes.AT_SIGN, atAbs, keyAbs))
                val keyType = if (isLlm) SLIMTokenTypes.HEADER_KEY_LLM else SLIMTokenTypes.HEADER_KEY
                myPending.add(Triple(keyType, keyAbs, colonAbs))
                if (valAbs < lineEnd)
                    myPending.add(Triple(SLIMTokenTypes.HEADER_VALUE, valAbs, lineEnd))
                return
            }
            // Non-header line found → switch to body zone
            myInHeader = false
        }

        // ── Body zone ────────────────────────────────────────

        when {
            t.startsWith("~") -> {
                myPending.add(Triple(SLIMTokenTypes.COMMENT, offset, lineEnd))
            }
            (t.startsWith(":::") && !t.startsWith("::::") && t.length > 3 && t[3].isLetter()) ||
            (t.startsWith("::") && !t.startsWith(":::") && t.length > 2 && t[2].isLetter()) -> {
                myPending.add(Triple(SLIMTokenTypes.BLOCK_START, offset, lineEnd))
            }
            t.startsWith("> ") -> {
                val rest = t.drop(2).trimStart()
                val kw   = rest.split("(", " ", "\t").first()
                if (kw in DIRECTIVE_KW) {
                    myPending.add(Triple(SLIMTokenTypes.DIRECTIVE, offset, lineEnd))
                } else {
                    tokenizePlainWithVars(line, offset, lineEnd)
                }
            }
            SCHEMA_RE.matches(t) -> {
                myPending.add(Triple(SLIMTokenTypes.SCHEMA_DEF, offset, lineEnd))
            }
            t.startsWith("#") -> {
                myPending.add(Triple(SLIMTokenTypes.HEADING, offset, lineEnd))
            }
            else -> tokenizePlainWithVars(line, offset, lineEnd)
        }
    }

    /** Emit PLAIN_TEXT interspersed with VARIABLE tokens for $var references. */
    private fun tokenizePlainWithVars(line: String, offset: Int, lineEnd: Int) {
        val matches = VAR_RE.findAll(line).toList()
        if (matches.isEmpty()) {
            myPending.add(Triple(SLIMTokenTypes.PLAIN_TEXT, offset, lineEnd))
            return
        }
        var cur = offset
        for (vm in matches) {
            val vs = offset + vm.range.first
            val ve = offset + vm.range.last + 1
            if (cur < vs) myPending.add(Triple(SLIMTokenTypes.PLAIN_TEXT, cur, vs))
            myPending.add(Triple(SLIMTokenTypes.VARIABLE, vs, ve))
            cur = ve
        }
        if (cur < lineEnd) myPending.add(Triple(SLIMTokenTypes.PLAIN_TEXT, cur, lineEnd))
    }
}
