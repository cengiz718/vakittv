package com.vakittv.app

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

class VakitTvApp : Application(), ImageLoaderFactory {

    val isLowRamDevice: Boolean by lazy {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        am.isLowRamDevice || am.memoryClass <= 128
    }

    override fun newImageLoader(): ImageLoader {
        val memoryPercent = if (isLowRamDevice) 0.10 else 0.18
        return ImageLoader.Builder(this)
            .bitmapConfig(if (isLowRamDevice) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888)
            .allowHardware(!isLowRamDevice)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(memoryPercent)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(40L * 1024 * 1024) // 40 MB max
                    .build()
            }
            .crossfade(!isLowRamDevice)
            .build()
    }
}
