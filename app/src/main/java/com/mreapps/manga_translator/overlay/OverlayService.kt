package com.mreapps.manga_translator.overlay

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.material3.Button
import android.widget.Button
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.mreapps.manga_translator.ProjectionState
import com.mreapps.manga_translator.R
import com.mreapps.manga_translator.network.MangaApi
import com.mreapps.manga_translator.network.RetrofitClient
import com.mreapps.manga_translator.ocr.OcrController
import com.mreapps.manga_translator.ocr.OcrRepo
import com.mreapps.manga_translator.ocr.OcrUIState
import com.mreapps.manga_translator.screenshot.ScreenshotManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.compose
import kotlinx.coroutines.launch

fun Context.toast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

class OverlayService : Service(){
    private lateinit var windowMan: WindowManager

    private lateinit var controller: OcrController

    private var isDragging = false

    private var mediaProjection: MediaProjection? = null

    private var screenshotManager: ScreenshotManager? = null

    private var previewView: View? = null

    private val scope = CoroutineScope(SupervisorJob()+ Dispatchers.Main)

    private var latestImg: Bitmap? = null

    private fun createNotification(): Notification{
        val channelId = "media_projection_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Overlay",
                NotificationManager.IMPORTANCE_MIN
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_sync) // ícono del sistema, no necesitas uno propio
            .build()
    }

    fun screenshotPreview(bitmap: Bitmap){
        val imgView = ImageView(this).apply{
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val container = FrameLayout(this)

        val label = TextView(this).apply {
            text = "PREVIEW"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.RED)
            setPadding(16, 8, 16, 8)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )

        container.addView(imgView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        container.addView(label, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.START
        ))

        windowMan.addView(container, params)

        previewView = imgView
    }

    private fun closeImgView(){
        previewView?.let{
            windowMan.removeView(it)
            previewView=null
        }
    }


    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()

        //setting up OCR

        controller = OcrController(OcrRepo(RetrofitClient.create()), scope)

        scope.launch {
            controller.state.collect { st ->
                when(st){
                    OcrUIState.Inactive -> Unit
                    OcrUIState.Loading -> Unit
                    is OcrUIState.Success -> Unit
                    is OcrUIState.Error -> Unit
                }
            }
        }

        //setting the translation icon
        val button = View(this)

        //defining its shape
        val background = GradientDrawable()
        background.shape = GradientDrawable.OVAL

        //setting button image
        val buttonImg = ContextCompat.getDrawable(this, R.drawable.buttonicon)

        val layers = arrayOf(background, buttonImg)

        val finalBackground = LayerDrawable(layers)

        val translationView = TextView(this).apply {
            text = "Aquí aparecerá la traducción"
        }

        val translationParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )

        windowMan = getSystemService(WINDOW_SERVICE) as WindowManager


        //assigning shape to the translation icon
        button.background = finalBackground

        //giving the translation icon it's properties
        val params = WindowManager.LayoutParams(
            200,
            200,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, //Allows the icon to sit on top other apps
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, //Allow user to interact with background while the app is active
            PixelFormat.TRANSLUCENT //Makes the icon somewhat transparent (?)
        )



        //setting up the interactions

        button.setOnTouchListener(object:View.OnTouchListener{
            private var iniX = 0
            private var iniY = 0
            private var iniTouchX = 0f
            private var iniTouchY = 0f

            @SuppressLint("ClickableViewAccessibility")
            override fun onTouch(view: View?, event: MotionEvent): Boolean {
                    when(event.action){
                        MotionEvent.ACTION_DOWN -> {
                            //initial position of icon
                            iniX = params.x
                            iniY = params.y

                            //initial position of user touch
                            iniTouchX = event.rawX
                            iniTouchY = event.rawY

                            return true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            //calculating the displacement of the icon on X and Y
                            val dX = event.rawX - iniTouchX
                            val dY = event.rawY - iniTouchY

                            //calculating new position of the icon
                            params.x = iniX + dX.toInt()
                            params.y = iniY + dY.toInt()

                            //applying new position to the icon
                            windowMan.updateViewLayout(button, params)
                            isDragging = true

                            return true
                        }
                        MotionEvent.ACTION_UP -> {

                            if (!isDragging) {
                                captureScreen()
                                button.animate().rotationBy(360f).setDuration(600).start()
                            }
                            isDragging = false

                            return true
                        }
                    }
                return false
            }


        })
        //pretty self-explanatory if you ask me
        windowMan.addView(button, params)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        if (mediaProjection != null && screenshotManager != null) {
            Log.d("DEBUG", "Ya existe una sesión activa, ignorando nuevo intent")
            return START_NOT_STICKY
        }

        //receiving result code

        val resultCode = intent?.getIntExtra("resultCode", -1)

        //receiving data

        val data = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            intent?.getParcelableExtra("data", Intent::class.java)
        }else{
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra<Intent>("data")
        }

        if (resultCode != RESULT_OK || data == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = createNotification()
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)

        val mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)
        ProjectionState.isActive.value = true


        mediaProjection?.let{ projection ->
            screenshotManager = ScreenshotManager(applicationContext, projection)

            projection.registerCallback(object: MediaProjection.Callback(){
                override fun onStop() {
                    super.onStop()
                    stopSelf()
                }
            }, Handler(Looper.getMainLooper()))

        }

//        mediaProjection?.registerCallback(object: MediaProjection.Callback(){
//            override fun onStop() {
//                super.onStop()
//                stopSelf()
//            }
//        }, Handler(Looper.getMainLooper()))
        return START_NOT_STICKY
    }

    private fun captureScreen(){
        val manager = screenshotManager
        if (manager == null) {
            Log.d("DEBUG", "screenCaptureManager es null, no se puede capturar")
            return
        }
        manager.captureScreen { bitmap ->
            controller.recognize(bitmap)
        }
        return
    }
    override fun onDestroy() {
        super.onDestroy()
        screenshotManager?.release()
        mediaProjection?.stop()
    }
//    companion object {
//        const val NOTIFICATION_ID = 1
//    }

}
