package dev.slim

import com.intellij.lang.Commenter

class SLIMCommenter : Commenter {
    override fun getLineCommentPrefix()             = "~ "
    override fun getBlockCommentPrefix()            = null
    override fun getBlockCommentSuffix()            = null
    override fun getCommentedBlockCommentPrefix()   = null
    override fun getCommentedBlockCommentSuffix()   = null
}
