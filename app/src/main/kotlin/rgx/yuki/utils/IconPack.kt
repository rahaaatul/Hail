package rgx.yuki.utils

import android.annotation.SuppressLint
import android.content.res.Resources
import android.content.res.XmlResourceParser
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiSettings

object IconPack {
    @SuppressLint("DiscouragedApi")
    suspend fun loadIcon(packageName: String): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resources = app.packageManager.getResourcesForApplication(YukiSettings.iconPack)
                getResourceName(resources, YukiSettings.iconPack, packageName)?.let {
                    BitmapFactory.decodeResource(
                        resources,
                        resources.getIdentifier(it, "drawable", YukiSettings.iconPack),
                    )
                }
            }.getOrNull()
        }

    @SuppressLint("DiscouragedApi")
    private fun getResourceName(
        resources: Resources,
        resPackage: String,
        componentName: String,
    ): String? {
        val parser = resources.getXml(resources.getIdentifier("appfilter", "xml", resPackage))
        while (parser.eventType != XmlResourceParser.END_DOCUMENT) {
            runCatching {
                if (parser.eventType == XmlResourceParser.START_TAG &&
                    parser
                        .getAttributeValue(0)
                        .contains(componentName)
                ) {
                    return parser.getAttributeValue(1)
                }
            }.onFailure { }
            parser.next()
        }
        return null
    }
}
