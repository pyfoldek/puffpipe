package org.schabi.newpipe.util

import android.content.Context
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import org.schabi.newpipe.R

/**
 * While incognito mode is on, nothing about what is searched or watched is written to the device:
 * no watch history, playback positions, search history, image cache or media cache.
 *
 * It does not hide the user's IP address from the service the videos are loaded from.
 */
object IncognitoMode {
    @JvmStatic
    fun isEnabled(context: Context): Boolean = PreferenceManager.getDefaultSharedPreferences(context)
        .getBoolean(context.getString(R.string.incognito_mode_key), false)

    @JvmStatic
    fun setEnabled(context: Context, enabled: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit {
            putBoolean(context.getString(R.string.incognito_mode_key), enabled)
        }
        onChanged()
    }

    /** Forgets the stream details held in memory, so neither mode can see what the other opened. */
    @JvmStatic
    fun onChanged() {
        InfoCache.getInstance().clearCache()
    }
}
