package com.tclx.hasagi.progressbar.ui

import com.intellij.openapi.diagnostic.Logger
import java.awt.Component
import java.awt.Container
import java.awt.Window
import javax.swing.JProgressBar
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.plaf.ProgressBarUI
import javax.swing.plaf.basic.BasicProgressBarUI

internal object ProgressBarUiInstaller {
    private const val PROGRESS_BAR_UI_KEY = "ProgressBarUI"
    private val customUiClassName = HasagiProgressBarUI::class.java.name
    private val logger = Logger.getInstance(ProgressBarUiInstaller::class.java)
    private val lock = Any()

    @Volatile
    private var nativeUiValue: Any? = null

    fun install(refreshExisting: Boolean = false) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater { install(refreshExisting) }
            return
        }

        val changed = synchronized(lock) {
            val defaults = UIManager.getDefaults()
            val lookAndFeelUiValue = UIManager.getLookAndFeelDefaults()[PROGRESS_BAR_UI_KEY]
            val nativeChanged = lookAndFeelUiValue != null &&
                lookAndFeelUiValue != customUiClassName &&
                lookAndFeelUiValue != nativeUiValue
            if (nativeChanged) {
                nativeUiValue = lookAndFeelUiValue
            }
            val hookChanged = defaults[PROGRESS_BAR_UI_KEY] != customUiClassName
            defaults[customUiClassName] = HasagiProgressBarUI::class.java
            defaults[PROGRESS_BAR_UI_KEY] = customUiClassName
            refreshExisting || nativeChanged || hookChanged
        }

        if (changed) {
            Window.getWindows().forEach(::refreshProgressBars)
        }
    }

    fun createNativeUi(progressBar: JProgressBar): ProgressBarUI {
        synchronized(lock) {
            val nativeValue = nativeUiValue
            if (nativeValue == null || nativeValue == customUiClassName) {
                return BasicProgressBarUI()
            }

            val defaults = UIManager.getDefaults()
            val customValue = defaults[PROGRESS_BAR_UI_KEY]
            return try {
                defaults[PROGRESS_BAR_UI_KEY] = nativeValue
                UIManager.getUI(progressBar) as? ProgressBarUI ?: BasicProgressBarUI()
            } catch (exception: Exception) {
                logger.warn("Unable to create the native progress bar UI delegate", exception)
                BasicProgressBarUI()
            } catch (error: LinkageError) {
                logger.warn("Unable to link the native progress bar UI delegate", error)
                BasicProgressBarUI()
            } finally {
                defaults[PROGRESS_BAR_UI_KEY] = customValue
            }
        }
    }

    private fun refreshProgressBars(component: Component) {
        if (component is JProgressBar) {
            component.updateUI()
        }
        if (component is Container) {
            component.components.forEach(::refreshProgressBars)
        }
    }
}
