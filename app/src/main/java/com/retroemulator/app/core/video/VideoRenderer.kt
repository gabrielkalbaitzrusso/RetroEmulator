package com.retroemulator.app.core.video

import android.util.Log
import android.view.Surface

/**
 * Video renderer using OpenGL ES 3.0
 * Handles video output for emulators
 */
class VideoRenderer : AutoCloseable {

    companion object {
        private const val TAG = "VideoRenderer"
        
        // Load native library
        init {
            System.loadLibrary("emulator-jni")
        }
    }

    private var nativePtr: Long = 0
    private var initialized = false
    private var width = 0
    private var height = 0

    /**
     * Create video renderer
     */
    fun create() {
        if (nativePtr != 0L) {
            destroy()
        }
        nativePtr = nativeCreate()
        Log.d(TAG, "Video renderer created: $nativePtr")
    }

    /**
     * Initialize with Surface and video dimensions
     */
    fun init(surface: Surface, videoWidth: Int, videoHeight: Int): Boolean {
        if (nativePtr == 0L) {
            create()
        }
        
        width = videoWidth
        height = videoHeight
        
        initialized = nativeInit(nativePtr, surface, videoWidth, videoHeight)
        Log.d(TAG, "Video renderer initialized: $initialized (${videoWidth}x${videoHeight})")
        return initialized
    }

    /**
     * Render a video frame
     */
    fun render(frame: IntArray) {
        if (!initialized || nativePtr == 0L) {
            return
        }
        nativeRender(nativePtr, frame)
    }

    /**
     * Set viewport size
     */
    fun setViewport(viewportWidth: Int, viewportHeight: Int) {
        if (!initialized || nativePtr == 0L) {
            return
        }
        nativeSetViewport(nativePtr, viewportWidth, viewportHeight)
    }

    /**
     * Get video width
     */
    fun getWidth(): Int = width

    /**
     * Get video height
     */
    fun getHeight(): Int = height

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
            Log.d(TAG, "Video renderer destroyed")
        }
    }

    // Native methods
    private external fun nativeCreate(): Long
    private external fun nativeDestroy(nativePtr: Long)
    private external fun nativeInit(nativePtr: Long, surface: Surface, width: Int, height: Int): Boolean
    private external fun nativeRender(nativePtr: Long, frame: IntArray)
    private external fun nativeSetViewport(nativePtr: Long, width: Int, height: Int)
}
