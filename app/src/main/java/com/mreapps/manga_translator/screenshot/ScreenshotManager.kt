package com.mreapps.manga_translator.screenshot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.Looper
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.core.os.postDelayed
import android.os.Handler
import android.util.Log
import android.widget.ImageView
import androidx.core.graphics.createBitmap
import okio.IOException

class ScreenshotManager(
    private val context: Context,
    private val mediaProjection: MediaProjection
) {
    private var imageReader: ImageReader?=null
    private var virtualDisplay: VirtualDisplay?=null
    private var isInitialized = false
    private var width = 0
    private var height = 0


    private fun setup(){
        if(isInitialized) return
        val metrics = context.resources.displayMetrics //getting the dimensions of the screen
        width = metrics.widthPixels
        height = metrics.heightPixels
        val density = metrics.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)

        virtualDisplay = mediaProjection.createVirtualDisplay(
            "ScreenCapture",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface,
            null,
            null
        )
        isInitialized = true
    }
    fun captureScreen(onCaptured:(Bitmap) -> Unit){
        setup()
        Handler(Looper.getMainLooper()).postDelayed({
            val img = imageReader?.acquireLatestImage()

            if(img != null){
                try{
                    val bitmap = imageToBitmap(img, width, height)
                    onCaptured(bitmap)
                }catch(e: Exception){
                    Log.e("OCR", "No se pudo construir la captura", e)
                }finally {
                    img.close()
                }
            }
        },500)


    }

    private fun imageToBitmap (image: Image, width: Int, height: Int): Bitmap{
        val planes = image.planes //Obtaining the plain data of the image (bright and colors)
        val buffer = planes[0].buffer // this is the position in planes where you get the real bytes of the image used to get the pixel values
        val pixelStride = planes[0].pixelStride // distance in bytes between each pixel on the same row
        val rowStride = planes[0].rowStride //the size in bytes of a row
        val rowPadding = rowStride - pixelStride*width // padding or empty space at the end of a row

        //initializing bitmap
        val bitmap = createBitmap(width + rowPadding / pixelStride, height)

        bitmap.copyPixelsFromBuffer(buffer) // copying the bitmap's pixels into the buffer
        bitmap.setHasAlpha(false)
        return Bitmap.createBitmap(bitmap, 0, 0, width, height)

    }

    //destroying the process once the task is done
    fun release() {
        virtualDisplay?.release()
        imageReader?.close()
        virtualDisplay = null
        imageReader = null
    }
}