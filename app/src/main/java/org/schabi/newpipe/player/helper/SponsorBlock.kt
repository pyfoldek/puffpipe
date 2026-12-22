package org.schabi.newpipe.player.helper

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
import com.grack.nanojson.JsonArray
import com.grack.nanojson.JsonObject
import com.grack.nanojson.JsonParser
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.security.MessageDigest
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.R
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.util.StreamTypeUtil

/**
 * Finds the sponsored parts of a YouTube video in the community database of
 * [SponsorBlock](https://sponsor.ajay.app). Off unless the user turns it on.
 *
 * Only the first characters of the hash of the video id are sent, so the server can't tell which
 * video is being watched. Main thread only.
 */
class SponsorBlock(private val context: Context) {
    data class Segment(val startMillis: Long, val endMillis: Long)

    private var segments = emptyList<Segment>()
    private var videoId: String? = null
    private var request: Disposable? = null

    fun onStreamChanged(info: StreamInfo) {
        val isEnabled = PreferenceManager.getDefaultSharedPreferences(context)
            .getBoolean(context.getString(R.string.sponsorblock_key), false)
        val isSupported = info.serviceId == ServiceList.YouTube.serviceId &&
            !StreamTypeUtil.isLiveStream(info.streamType)
        if (!isEnabled || !isSupported) {
            clear()
            return
        }
        if (info.id == videoId) {
            return
        }

        clear()
        videoId = info.id
        request = Single.fromCallable { fetch(info.id) }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { segments = it },
                { Log.w(TAG, "Could not load segments", it) }
            )
    }

    fun clear() {
        request?.dispose()
        request = null
        videoId = null
        segments = emptyList()
    }

    /**
     * Each segment is skipped once, so the user can still rewind into it.
     *
     * @return the position to jump to, or -1 if nothing has to be skipped at [positionMillis]
     */
    fun consumeSkip(positionMillis: Long): Long {
        val segment = segments
            .firstOrNull { positionMillis >= it.startMillis && positionMillis < it.endMillis - MIN_SKIP_MILLIS }
            ?: return -1
        segments = segments - segment
        return segment.endMillis
    }

    companion object {
        private const val TAG = "SponsorBlock"
        private const val API_URL = "https://sponsor.ajay.app/api/skipSegments/"
        private const val HASH_PREFIX_LENGTH = 4
        private const val MIN_SKIP_MILLIS = 500L

        // Doesn't go through DownloaderImpl.get(), which would attach the user's YouTube cookies
        private fun fetch(videoId: String): List<Segment> {
            val url = (API_URL + hash(videoId).take(HASH_PREFIX_LENGTH)).toHttpUrl().newBuilder()
                .addQueryParameter("categories", "[\"sponsor\",\"selfpromo\",\"interaction\"]")
                .addQueryParameter("actionType", "skip")
                .build()
            val call = DownloaderImpl.getInstance().client.newCall(Request.Builder().url(url).build())
            return call.execute().use { response ->
                // 404 means that there are no segments for any video with this prefix
                if (response.isSuccessful) parse(response.body.string(), videoId) else emptyList()
            }
        }

        private fun hash(videoId: String): String = MessageDigest.getInstance("SHA-256")
            .digest(videoId.toByteArray())
            .joinToString("") { "%02x".format(it) }

        /** The answer covers every video with the same hash prefix: keep only [videoId]. */
        @JvmStatic
        fun parse(json: String, videoId: String): List<Segment> = JsonParser.array().from(json)
            .filterIsInstance<JsonObject>()
            .filter { it.getString("videoID") == videoId }
            .flatMap { it.getArray("segments") }
            .filterIsInstance<JsonObject>()
            .map { it.getArray("segment") }
            .filter { it.size == 2 }
            .map { Segment(it.millis(0), it.millis(1)) }
            .sortedBy { it.startMillis }

        private fun JsonArray.millis(index: Int): Long = (getDouble(index) * 1000).toLong()
    }
}
