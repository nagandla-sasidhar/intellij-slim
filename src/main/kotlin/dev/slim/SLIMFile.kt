package dev.slim

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.psi.FileViewProvider

class SLIMFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, SLIMLanguage) {
    override fun getFileType() = SLIMFileType
    override fun toString() = "SLIM File"
}
