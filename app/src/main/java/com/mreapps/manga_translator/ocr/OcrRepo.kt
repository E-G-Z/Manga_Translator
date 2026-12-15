package com.mreapps.manga_translator.ocr

import android.graphics.Bitmap
import android.util.Log
import com.mreapps.manga_translator.network.MangaApi
import com.mreapps.manga_translator.network.models.OcrResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.IOException
import retrofit2.HttpException
import java.io.ByteArrayOutputStream

class OcrRepo (private val api: MangaApi) {
    suspend fun recognize(imagen: Bitmap): Result<OcrResponse>{
        return try {
            Log.d("OCR", "3. enviando petición")
            val res = api.getOcr(imagen.aParte())
            Log.d("OCR", "4. respuesta: $res")

            Result.success(api.getOcr(imagen.aParte()))
        }catch(e: IOException) {
            Log.e("OCR", "5. falló: ${e::class.java.simpleName}: ${e.message}", e)
            Result.failure(e)
        }catch (e: HttpException){
            Log.e("OCR", "5. falló: ${e::class.java.simpleName}: ${e.message}", e)
            Result.failure(e)
        }
    }

    fun Bitmap.aParte(): MultipartBody.Part{
        Log.d("OCR", "config=$config alpha=${hasAlpha()} recycled=$isRecycled size=${width}x$height")
        val px = getPixel(width / 2, height / 2)
        Log.d("OCR", "pixel centro = ${Integer.toHexString(px)}")
        val stream = ByteArrayOutputStream() //creating an instance of the class that receives the bytes of the image and stores them in RAM
        val ok = compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val bytes = stream.toByteArray()
        Log.d("OCR", "compress ok=$ok bytes=${bytes.size}")
        val streamBody = stream.toByteArray().toRequestBody("image/jpeg".toMediaType()) // creating a copy of the byte stream to be able to read it and the make it the request body
        return MultipartBody.Part.createFormData("file", "captura.jpg", streamBody)
    }
}