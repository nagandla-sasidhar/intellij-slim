package dev.slim

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors as D
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey as key
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.tree.IElementType

object SLIMHighlighterColors {
    // Header zone
    @JvmField val HEADER_KEY     = key("SLIM_HEADER_KEY",     D.METADATA)
    @JvmField val HEADER_KEY_LLM = key("SLIM_HEADER_KEY_LLM", D.FUNCTION_DECLARATION)
    @JvmField val HEADER_VALUE   = key("SLIM_HEADER_VALUE",   D.STRING)
    @JvmField val AT_SIGN        = key("SLIM_AT_SIGN",        D.KEYWORD)

    // Body
    @JvmField val COMMENT        = key("SLIM_COMMENT",        D.LINE_COMMENT)
    @JvmField val BLOCK_START    = key("SLIM_BLOCK_START",    D.CLASS_NAME)
    @JvmField val BLOCK_END      = key("SLIM_BLOCK_END",      D.CLASS_NAME)
    @JvmField val DIRECTIVE      = key("SLIM_DIRECTIVE",      D.FUNCTION_CALL)
    @JvmField val SCHEMA_DEF     = key("SLIM_SCHEMA_DEF",     D.INSTANCE_METHOD)
    @JvmField val HEADING        = key("SLIM_HEADING",        D.LABEL)
    @JvmField val VARIABLE       = key("SLIM_VARIABLE",       D.INSTANCE_FIELD)

    @JvmField val BAD_CHAR       = key("SLIM_BAD_CHARACTER",  HighlighterColors.BAD_CHARACTER)
}

class SLIMSyntaxHighlighter : SyntaxHighlighterBase() {

    override fun getHighlightingLexer(): Lexer = SLIMLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> =
        when (tokenType) {
            SLIMTokenTypes.AT_SIGN        -> pack(SLIMHighlighterColors.AT_SIGN)
            SLIMTokenTypes.HEADER_KEY     -> pack(SLIMHighlighterColors.HEADER_KEY)
            SLIMTokenTypes.HEADER_KEY_LLM -> pack(SLIMHighlighterColors.HEADER_KEY_LLM)
            SLIMTokenTypes.HEADER_VALUE   -> pack(SLIMHighlighterColors.HEADER_VALUE)
            SLIMTokenTypes.COMMENT        -> pack(SLIMHighlighterColors.COMMENT)
            SLIMTokenTypes.BLOCK_START    -> pack(SLIMHighlighterColors.BLOCK_START)
            SLIMTokenTypes.BLOCK_END      -> pack(SLIMHighlighterColors.BLOCK_END)
            SLIMTokenTypes.DIRECTIVE      -> pack(SLIMHighlighterColors.DIRECTIVE)
            SLIMTokenTypes.SCHEMA_DEF     -> pack(SLIMHighlighterColors.SCHEMA_DEF)
            SLIMTokenTypes.HEADING        -> pack(SLIMHighlighterColors.HEADING)
            SLIMTokenTypes.VARIABLE       -> pack(SLIMHighlighterColors.VARIABLE)
            SLIMTokenTypes.BAD_CHARACTER  -> pack(SLIMHighlighterColors.BAD_CHAR)
            else                          -> emptyArray()
        }
}
