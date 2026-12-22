package org.schabi.newpipe.player.helper

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import org.schabi.newpipe.R
import org.schabi.newpipe.player.Player

/**
 * Pauses playback after some minutes, or when the current video ends. Main thread only.
 */
object SleepTimer {
    private const val MILLIS_PER_MINUTE = 60_000L
    private val MINUTE_CHOICES = intArrayOf(15, 30, 45, 60, 90)

    private val handler = Handler(Looper.getMainLooper())
    private val expire = Runnable {
        val target = player
        cancel()
        target?.pause()
    }

    private var player: Player? = null
    private var endsAt = 0L

    @JvmStatic
    var isWaitingForVideoEnd = false
        private set

    private val isActive: Boolean
        get() = endsAt > 0 || isWaitingForVideoEnd

    @JvmStatic
    fun attach(newPlayer: Player) {
        player = newPlayer
    }

    /** The timer dies together with the player it was set for. */
    @JvmStatic
    fun detach(oldPlayer: Player) {
        if (player === oldPlayer) {
            cancel()
            player = null
        }
    }

    @JvmStatic
    fun cancel() {
        handler.removeCallbacks(expire)
        endsAt = 0
        isWaitingForVideoEnd = false
        player?.updatePauseAtEndOfVideo()
    }

    private fun startMinutes(minutes: Int) {
        cancel()
        val delay = minutes * MILLIS_PER_MINUTE
        endsAt = SystemClock.elapsedRealtime() + delay
        handler.postDelayed(expire, delay)
    }

    private fun startEndOfVideo() {
        cancel()
        isWaitingForVideoEnd = true
        player?.updatePauseAtEndOfVideo()
    }

    @JvmStatic
    fun showDialog(context: Context) {
        if (player == null) {
            Toast.makeText(context, R.string.sleep_timer_no_player, Toast.LENGTH_SHORT).show()
            return
        }

        val res = context.resources
        val labels = MINUTE_CHOICES.map { res.getQuantityString(R.plurals.minutes, it, it) } +
            context.getString(R.string.sleep_timer_end_of_video)

        val builder = AlertDialog.Builder(context)
            .setTitle(title(context))
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < MINUTE_CHOICES.size) startMinutes(MINUTE_CHOICES[which]) else startEndOfVideo()
                val message = context.getString(R.string.sleep_timer_set, labels[which])
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
        if (isActive) {
            builder.setPositiveButton(R.string.sleep_timer_turn_off) { _, _ -> cancel() }
        }
        builder.show()
    }

    private fun title(context: Context): String {
        if (endsAt <= 0) {
            return context.getString(R.string.sleep_timer_title)
        }
        val left = endsAt - SystemClock.elapsedRealtime()
        val minutes = ((left + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE).toInt().coerceAtLeast(1)
        return context.getString(
            R.string.sleep_timer_remaining,
            context.resources.getQuantityString(R.plurals.minutes, minutes, minutes)
        )
    }
}
