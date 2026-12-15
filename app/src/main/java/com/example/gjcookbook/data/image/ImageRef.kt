package com.example.gjcookbook.data.image

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.annotation.DrawableRes

object ImageRef {
    const val RES_PREFIX = "res:"

    fun fromDrawableName(name: String): String = "$RES_PREFIX$name"

    fun isRes(ref: String): Boolean = ref.startsWith(RES_PREFIX)

    fun drawableName(ref: String): String? =
        if (isRes(ref)) ref.removePrefix(RES_PREFIX) else null

    @DrawableRes
    fun drawableResId(context: Context, ref: String): Int? {
        val name = drawableName(ref) ?: return null
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return id.takeIf { it != 0 }
    }

    fun toCoilModel(context: Context, ref: String): Any {
        val resId = drawableResId(context, ref)
        if (resId != null) return resId
        return if (ref.startsWith("content:") || ref.startsWith("file:") || ref.startsWith("/")) {
            if (ref.startsWith("/")) Uri.fromFile(java.io.File(ref)) else Uri.parse(ref)
        } else {
            ref
        }
    }

    fun resourceUri(context: Context, @DrawableRes resId: Int): Uri {
        return Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath(resId.toString())
            .build()
    }
}
