package dev.slim

import com.intellij.lang.BracketPair
import com.intellij.lang.PairedBracketMatcher
import com.intellij.psi.tree.IElementType

class SLIMBracketMatcher : PairedBracketMatcher {

    private val PAIRS = arrayOf(
        BracketPair(SLIMTokenTypes.PLAIN_TEXT, SLIMTokenTypes.PLAIN_TEXT, false)
    )

    override fun getPairs(): Array<BracketPair> = PAIRS
    override fun isPairedBracesAllowedBeforeType(lBraceType: IElementType, contextType: IElementType?) = true
    override fun getCodeConstructStart(file: com.intellij.psi.PsiFile, openingBraceOffset: Int) = openingBraceOffset
}
