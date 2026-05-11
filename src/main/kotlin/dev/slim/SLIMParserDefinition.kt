package dev.slim

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class SLIMParserDefinition : ParserDefinition {

    companion object {
        val FILE = IFileElementType(SLIMLanguage)
        val WHITESPACES = TokenSet.create(TokenType.WHITE_SPACE)
        val COMMENTS    = TokenSet.create(SLIMTokenTypes.COMMENT)
    }

    override fun createLexer(project: Project?): Lexer = SLIMLexer()

    // Minimal stub parser — SLIM uses lexer-only highlighting (no full PSI tree needed)
    override fun createParser(project: Project?): PsiParser =
        PsiParser { root, builder ->
            val mark = builder.mark()
            while (!builder.eof()) builder.advanceLexer()
            mark.done(root)
            builder.treeBuilt
        }

    override fun getFileNodeType() = FILE
    override fun getCommentTokens() = COMMENTS
    override fun getWhitespaceTokens() = WHITESPACES
    override fun getStringLiteralElements(): TokenSet = TokenSet.EMPTY

    override fun createElement(node: ASTNode): PsiElement =
        throw UnsupportedOperationException("SLIMParserDefinition.createElement not supported")

    override fun createFile(viewProvider: FileViewProvider): PsiFile =
        SLIMFile(viewProvider)
}
