package dev.slim

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import javax.swing.Icon

class SLIMColorSettingsPage : ColorSettingsPage {

    private val ATTRS = arrayOf(
        AttributesDescriptor("Header//Orchestrator key (@key)",    SLIMHighlighterColors.HEADER_KEY),
        AttributesDescriptor("Header//LLM-visible key (@+key)",    SLIMHighlighterColors.HEADER_KEY_LLM),
        AttributesDescriptor("Header//Header value",               SLIMHighlighterColors.HEADER_VALUE),
        AttributesDescriptor("Header//At-sign (@)",                SLIMHighlighterColors.AT_SIGN),
        AttributesDescriptor("Body//Comment (~)",                  SLIMHighlighterColors.COMMENT),
        AttributesDescriptor("Body//Block start (=== NAME)",       SLIMHighlighterColors.BLOCK_START),
        AttributesDescriptor("Body//Block end (=== /NAME)",        SLIMHighlighterColors.BLOCK_END),
        AttributesDescriptor("Body//Directive (> CALL…)",          SLIMHighlighterColors.DIRECTIVE),
        AttributesDescriptor("Body//Schema definition (:tool)",    SLIMHighlighterColors.SCHEMA_DEF),
        AttributesDescriptor("Body//Heading (# text)",             SLIMHighlighterColors.HEADING),
        AttributesDescriptor("Body//Variable reference (\$var)",   SLIMHighlighterColors.VARIABLE),
    )

    private val DEMO = """
~ SLIM colour settings demo
@slim: 1.0
@model: claude-opus-4-7
@retry: 3
@+agent: SecurityBot
@+task: PR-942

# Role
You are ${'$'}agent, reviewing ${'$'}task.

=== CONTEXT [markdown]
PR title: Fix auth flow
=== /CONTEXT

> CALL analyze(id: ${'$'}task, depth: full)
> ASSERT ${'$'}result.passed == true
> YIELD ${'$'}result.summary

:search_web
  desc: Search the web
  query!: str
  limit?: int = 10
  -> results: json
""".trimIndent()

    override fun getAttributeDescriptors() = ATTRS
    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY
    override fun getDisplayName() = "SLIM"
    override fun getIcon(): Icon? = null
    override fun getHighlighter(): SyntaxHighlighter = SLIMSyntaxHighlighter()
    override fun getDemoText() = DEMO
    override fun getAdditionalHighlightingTagToDescriptorMap() = null
}
