package dev.slim

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

class SLIMFoldingBuilder : FoldingBuilderEx(), DumbAware {

    private fun isSectionOpen(t: String): Boolean =
        (t.startsWith(":::") && !t.startsWith("::::") && t.length > 3 && t[3].isLetter()) ||
        (t.startsWith("::") && !t.startsWith(":::") && t.length > 2 && t[2].isLetter())

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val lines   = document.text.lines()
        val results = mutableListOf<FoldingDescriptor>()
        var openLine: Int? = null

        for ((i, line) in lines.withIndex()) {
            if (isSectionOpen(line.trim())) {
                openLine?.let { startLine ->
                    // end fold at line before this section opener
                    val endLine = i - 1
                    if (endLine > startLine) {
                        val range = TextRange(
                            document.getLineStartOffset(startLine),
                            document.getLineEndOffset(endLine)
                        )
                        results.add(FoldingDescriptor(root.node, range))
                    }
                }
                openLine = i
            }
        }

        // Close the last open section at end of file
        openLine?.let { startLine ->
            val lastLine = lines.size - 1
            if (lastLine > startLine) {
                val range = TextRange(
                    document.getLineStartOffset(startLine),
                    document.getLineEndOffset(lastLine)
                )
                results.add(FoldingDescriptor(root.node, range))
            }
        }

        return results.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String {
        val firstLine = node.text.lineSequence().firstOrNull()?.trim() ?: "::"
        return "$firstLine …"
    }

    override fun isCollapsedByDefault(node: ASTNode) = false
}
