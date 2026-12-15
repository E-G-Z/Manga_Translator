package com.mreapps.manga_translator

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.mreapps.manga_translator.ui.theme.Manga_translatorTheme
import com.mreapps.manga_translator.overlay.OverlayService
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mreapps.manga_translator.application.TranslatorApp
import com.mreapps.manga_translator.auth.AuthViewModel
import com.mreapps.manga_translator.navigation.AppNavigation
import kotlinx.coroutines.flow.MutableStateFlow

object ProjectionState {
    val isActive = MutableStateFlow(false)
}

class MainActivity : ComponentActivity() {
    private val app by lazy { application as TranslatorApp } //creating an instance of the app

    private val authViewModel : AuthViewModel by viewModels { //building the viewModel used by the ui to manage user inputs
        viewModelFactory {
            initializer { AuthViewModel(app.authRepo) }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Manga_translatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding),
                        startScreenshotFlow = ::startScreenshotFlow,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
//    private fun startOverlayService() {
//        val intent = Intent(this, OverlayService :: class.java)
//        startService(intent)
//        moveTaskToBack(true)
//    }

    private fun requestOverlayService(){
        if(!Settings.canDrawOverlays(this)){
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION ,
                "package:$packageName".toUri()
            )
            startActivity(intent)
        }
    }
    private val screenshotLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult() //launches a personalized activity
        ){
            result ->
                if(result.resultCode == RESULT_OK && result.data != null){
                    val intent = Intent(this, OverlayService :: class.java) //setting up intent for service
                    intent.putExtra("data", result.data) //attaching the additional data for service request
                    intent.putExtra("resultCode", result.resultCode)

                    startService(intent)
                }else{
                    Toast.makeText(this, "DENIED", Toast.LENGTH_SHORT)
                }
    }

    //Requesting for screenshot permission function

    private fun requestScreenshotPerm(){

        //declaring media projection manager
        val mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        //declaring intent

        val capture = mediaProjectionManager.createScreenCaptureIntent()

        screenshotLauncher.launch(capture)

    }
    private fun startScreenshotFlow(){
        if (!Settings.canDrawOverlays(this)){
            requestOverlayService()
            return
        }
        if (!ProjectionState.isActive.value){
            requestScreenshotPerm()
            return
        }
    }


}




