package rgx.yuki.utils

import android.util.Log

object YukiLog {
    private const val TAG = "Yuki"

    fun i(
        tag: String,
        string: String,
    ) = Log.i(tag, string)

    fun e(t: Throwable) = Log.e(TAG, t.stackTraceToString())
}
