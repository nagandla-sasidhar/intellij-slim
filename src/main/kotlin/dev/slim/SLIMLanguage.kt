package dev.slim

import com.intellij.lang.Language

object SLIMLanguage : Language("SLIM", "text/x-slm") {
    private fun readResolve(): Any = SLIMLanguage
    override fun getDisplayName() = "SLIM"
}
