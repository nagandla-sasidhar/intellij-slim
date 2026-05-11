package dev.slim

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

class SLIMFoldingBuilder : FoldingBuilderEx(), DumbAware {

    private val OPEN_RE  = Regex("""^===\s+([A-Z][A-Z0-9_]*)""")
    private val CLOSE_RE = Regex("""^===\s+/([A-Z][A-Z0-9_]*)""")

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val text    = document.text
        val lines   = text.lines()
        val results = mutableListOf<FoldingDescriptor>()
        val stack   = mutableListOf<Pair<String, Int>>()  // (blockName, lineStart)
        var pos = 0

        for ((i, line) in lines.withIndex()) {
            val t = line.trim()
            val mOpen  = OPEN_RE.find(t)
            val mClose = CLOSE_RE.find(t)

            when {
                mClose != null -> {
                    val name = mClose.groupValues[1]
                    val idx  = stack.indexOfLast { it.first == name }
                    if (idx >= 0) {
                        val (_, startLine) = stack.removeAt(idx)
                        val startOff = document.getLineStartOffset(startLine)
                        val endOff   = document.getLineEndOffset(i)
                        if (endOff > startOff) {
                            val node = root.node
                            val range = TextRange(startOff, endOff)
                            results.add(FoldingDescriptor(node, range))
                        }
                    }
                }
                mOpen != null -> {
                    stack.add(Pair(mOpen.groupValues[1], i))
                }
            }
            pos += line.length + 1
        }

        return results.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String {
        val text = node.text
        val firstLine = text.lineSequence().firstOrNull()?.trim() ?: "==="
        return "$firstLine … ==="
    }

    override fun isCollapsedByDefault(node: ASTNode) = false
}
