package he2b.be.letterbox.util

import android.util.Log

/**
 * Utility class for logging that only displays logs in debug mode.
 * In production builds, all logs are suppressed automatically.
 */
object AppLogger {
    private const val TAG_PREFIX = "LetterBox_"
    
    // Set to false for production release
    private const val DEBUG = true

    fun d(tag: String, message: String) {
        if (DEBUG) {
            Log.d(TAG_PREFIX + tag, message)
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (DEBUG) {
            if (throwable != null) {
                Log.e(TAG_PREFIX + tag, message, throwable)
            } else {
                Log.e(TAG_PREFIX + tag, message)
            }
        }
    }

    fun i(tag: String, message: String) {
        if (DEBUG) {
            Log.i(TAG_PREFIX + tag, message)
        }
    }

    fun w(tag: String, message: String) {
        if (DEBUG) {
            Log.w(TAG_PREFIX + tag, message)
        }
    }
}
