package dev.feuscel.lifeisshort

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Keep the guide open across trips to Settings, including configuration changes. */
class AccessibilityGuide : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = MaterialAlertDialogBuilder(requireContext())
        val content = View.inflate(builder.context, R.layout.accessibility_guide, null)
        for (id in listOf(R.id.accessStep, R.id.restrictedStep, R.id.missingStep)) {
            ViewCompat.setAccessibilityHeading(content.findViewById(id), true)
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            content.findViewById<View>(R.id.restrictedSteps).visibility = View.GONE
        }
        content.findViewById<View>(R.id.guideAccessibility).setOnClickListener {
            requireActivity().openSetupPage(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        content.findViewById<View>(R.id.guideAppInfo).setOnClickListener {
            val uri = Uri.fromParts("package", requireContext().packageName, null)
            requireActivity().openSetupPage(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
        }
        content.findViewById<View>(R.id.guideHelp).setOnClickListener {
            val help = "https://support.google.com/android/answer/12623953".toUri()
            requireActivity().openSetupPage(Intent(Intent.ACTION_VIEW, help))
        }
        return builder.setTitle(R.string.guide_title)
            .setView(content)
            .setPositiveButton(R.string.guide_close, null)
            .create()
    }

    companion object {
        const val TAG = "accessibility-guide"
    }
}

internal fun Activity.openSetupPage(intent: Intent) {
    val message = if (intent.action == Intent.ACTION_VIEW) R.string.guide_browser_unavailable
        else R.string.guide_settings_unavailable
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    } catch (_: SecurityException) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
