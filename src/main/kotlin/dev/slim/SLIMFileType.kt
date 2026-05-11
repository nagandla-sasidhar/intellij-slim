package dev.slim

import com.intellij.openapi.fileTypes.LanguageFileType
import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

object SLIMFileType : LanguageFileType(SLIMLanguage) {
    private val ICON: Icon by lazy {
        IconLoader.getIcon("/icons/slim.svg", SLIMFileType::class.java)
    }

    override fun getName()             = "SLIM"
    override fun getDescription()      = "Structured LLM Instruction Markup"
    override fun getDefaultExtension() = "slm"
    override fun getIcon(): Icon       = ICON
}
