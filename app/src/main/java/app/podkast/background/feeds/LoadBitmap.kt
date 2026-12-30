package app.podkast.background.feeds

import android.content.Context
import coil3.Bitmap
import coil3.ImageLoader
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap

internal suspend fun loadBitmap(context: Context, imageUrl: String): Bitmap? {
    val request = ImageRequest.Builder(context)
        .data(imageUrl)
        .allowHardware(false)
        .build()

    return when(val result = ImageLoader(context).execute(request)) {
        is SuccessResult -> result.image.toBitmap()
        is ErrorResult -> {
            result.throwable.printStackTrace()
            null
        }
    }
}
