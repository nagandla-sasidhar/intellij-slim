package dev.slim

import com.intellij.psi.tree.IElementType
import com.intellij.psi.TokenType

/** SLIM-specific token element type */
class SLIMElementType(name: String) : IElementType(name, SLIMLanguage)

object SLIMTokenTypes {
    // Header zone
    @JvmField val AT_SIGN        = SLIMElementType("AT_SIGN")
    @JvmField val HEADER_KEY     = SLIMElementType("HEADER_KEY")       // @key (orchestrator-only)
    @JvmField val HEADER_KEY_LLM = SLIMElementType("HEADER_KEY_LLM")   // @+key (LLM-visible)
    @JvmField val HEADER_VALUE   = SLIMElementType("HEADER_VALUE")

    // Body primitives
    @JvmField val COMMENT        = SLIMElementType("COMMENT")          // ~ text
    @JvmField val BLOCK_START    = SLIMElementType("BLOCK_START")      // ::NAME type (or :::NAME for nested)
    @JvmField val BLOCK_END      = SLIMElementType("BLOCK_END")        // unused in v2 (no close tag)
    @JvmField val DIRECTIVE      = SLIMElementType("DIRECTIVE")        // > KEYWORD args
    @JvmField val SCHEMA_DEF     = SLIMElementType("SCHEMA_DEF")       // :tool_name
    @JvmField val HEADING        = SLIMElementType("HEADING")          // # text
    @JvmField val VARIABLE       = SLIMElementType("VARIABLE")         // $var

    // Generic
    @JvmField val PLAIN_TEXT     = SLIMElementType("PLAIN_TEXT")
    @JvmField val WHITE_SPACE    = TokenType.WHITE_SPACE
    @JvmField val BAD_CHARACTER  = TokenType.BAD_CHARACTER
}
