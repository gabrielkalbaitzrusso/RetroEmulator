package com.retroemulator.app.core.audio

import android.util.Log

/**
 * Audio renderer using OpenSL ES
 * Handles audio playback for emulators
 */
class AudioRenderer : AutoCloseable {

    companion object {
        private const val TAG = "AudioRenderer"
        
        // Load native library
        init {
            System.loadLibrary("emulator-jni")
        }
    }

    private var nativePtr: Long = 0
    private var initialized = false

    /**
     * Create audio renderer
     */
    fun create() {
        if (nativePtr != 0L) {
            destroy()
        }
        nativePtr = nativeCreate()
        Log.d(TAG, "Audio renderer created: $nativePtr")
    }

    /**
     * Initialize with sample rate and channels
     */
    fun init(sampleRate: Int = 44100, channels: Int = 2): Boolean {
        if (nativePtr == 0L) {
            create()
        }
        
        initialized = nativeInit(nativePtr, sampleRate, channels)
        Log.d(TAG, "Audio renderer initialized: $initialized")
        return initialized
    }

    /**
     * Play audio samples
     */
    fun play(samples: ShortArray) {
        if (!initialized || nativePtr == 0L) {
            return
        }
        nativePlay(nativePtr, samples, samples.size)
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    fun setVolume(volume: Float) {
        if (!initialized || nativePtr == 0L) {
            return
        }
        val clampedVolume = volume.coerceIn(0.0f, 1.0f)
        nativeSetVolume(nativePtr, clampedVolume)
    }

    /**
     * Mute audio
     */
    fun setMute(mute: Boolean) {
        if (!initialized || nativePtr == 0L) {
            return
        }
        setVolume(if (mute) 0.0f else 1.0f)
    }

    /**
     * Check if initialized
     */
    fun isInitialized(): Boolean = initialized

    override fun close() {
        destroy()
    }

    fun destroy() {
        if (nativePtr != 0L) {
            nativeDestroy(nativePtr)
            nativePtr = 0
            initialized = false
            Log.d(TAG, "Audio renderer destroyed")
        }
    }

    // Native methods
    private external fun nativeCreate(): Long
    private external fun nativeDestroy(nativePtr: Long)
    private external fun nativeInit(nativePtr: Long, sampleRate: Int, channels: Int): Boolean
    private external fun nativePlay(nativePtr: Long, samples: ShortArray, numSamples: Int)
    private external fun nativeSetVolume(nativePtr: Long, volume: Float)
}
