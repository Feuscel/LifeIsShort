package dev.feuscel.lifeisshort

import android.content.Context
import androidx.core.content.edit

/** Separate from backed-up feed choices. A new disclosure can require a new key. */
internal object ScreenConsent {
    private const val KEY = "screen_access_v1"

    private fun preferences(context: Context) =
        context.getSharedPreferences("access_consent", Context.MODE_PRIVATE)

    fun granted(context: Context) = preferences(context).getBoolean(KEY, false)

    fun set(context: Context, granted: Boolean) {
        preferences(context).edit { putBoolean(KEY, granted) }
    }
}
