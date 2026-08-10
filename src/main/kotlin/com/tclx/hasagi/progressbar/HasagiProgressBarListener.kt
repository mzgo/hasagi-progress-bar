package com.tclx.hasagi.progressbar

import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.application.ApplicationActivationListener
import com.intellij.openapi.wm.IdeFrame
import com.tclx.hasagi.progressbar.ui.ProgressBarUiInstaller

class HasagiProgressBarListener : LafManagerListener, ApplicationActivationListener {
    override fun lookAndFeelChanged(source: LafManager) {
        ProgressBarUiInstaller.install(refreshExisting = true)
    }

    override fun applicationActivated(ideFrame: IdeFrame) {
        ProgressBarUiInstaller.install()
    }
}
