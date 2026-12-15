package com.revenant.player.playback

import android.media.AudioDeviceInfo
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.lang.ref.WeakReference

@OptIn(UnstableApi::class)
object UsbDacRouter {
    @Volatile private var sink = WeakReference<DefaultAudioSink>(null)
    @Volatile private var preferredDevice: AudioDeviceInfo? = null
    fun attach(audioSink: DefaultAudioSink) { sink = WeakReference(audioSink); audioSink.setPreferredDevice(preferredDevice) }
    fun prefer(device: AudioDeviceInfo?) { preferredDevice = device; sink.get()?.setPreferredDevice(device) }
}
