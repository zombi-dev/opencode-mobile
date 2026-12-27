package ai.opencode.core.audio

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executor

/**
 * [AudioManager.addOnModeChangedListener] arrived in Android 12 (API 31). On Android 11 and
 * older there is no mode-change callback to mirror, so the listener is not registered and null
 * is returned; callers still read [AudioManager.getMode] where they decide whether to play.
 */
fun AudioManager.addOnModeChangedListenerCompat(executor: Executor, listener: (Int) -> Unit): AutoCloseable? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val native = AudioManager.OnModeChangedListener { mode -> listener(mode) }
        addOnModeChangedListener(executor, native)
        return AutoCloseable { removeOnModeChangedListener(native) }
    }
    return null
}

/** Android 7 identifies requests by their listener; newer versions use a request object. */
class AudioFocusCompat(
    private val manager: AudioManager,
    private val gain: Int,
    attributes: AudioAttributes,
    pauseWhenDucked: Boolean = false,
    private val listener: AudioManager.OnAudioFocusChangeListener,
) {
    private val stream = if (attributes.usage == AudioAttributes.USAGE_VOICE_COMMUNICATION) {
        AudioManager.STREAM_VOICE_CALL
    } else AudioManager.STREAM_MUSIC
    private val request = if (Build.VERSION.SDK_INT >= 26) {
        AudioFocusRequest.Builder(gain)
            .setAudioAttributes(attributes)
            .setWillPauseWhenDucked(pauseWhenDucked)
            .setOnAudioFocusChangeListener(listener, Handler(Looper.getMainLooper()))
            .build()
    } else null

    @Suppress("DEPRECATION")
    fun acquire(): Int = if (Build.VERSION.SDK_INT >= 26 && request != null) {
        manager.requestAudioFocus(request)
    } else manager.requestAudioFocus(listener, stream, gain)

    @Suppress("DEPRECATION")
    fun abandon(): Int = if (Build.VERSION.SDK_INT >= 26 && request != null) {
        manager.abandonAudioFocusRequest(request)
    } else manager.abandonAudioFocus(listener)
}
