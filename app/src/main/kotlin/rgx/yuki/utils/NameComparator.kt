package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiAppInfo
import java.text.Collator

object NameComparator : Comparator<Any> {
    private val c = Collator.getInstance()

    override fun compare(
        a: Any,
        b: Any,
    ): Int =
        when {
            a is ApplicationInfo && b is ApplicationInfo -> {
                c.compare(
                    a.loadLabel(app.packageManager),
                    b.loadLabel(app.packageManager),
                )
            }

            a is YukiAppInfo && b is YukiAppInfo -> {
                when {
                    a.pinned && !b.pinned -> -1
                    b.pinned && !a.pinned -> 1
                    else -> c.compare(a.name, b.name)
                }
            }

            else -> {
                0
            }
        }
}
