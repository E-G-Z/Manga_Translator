package com.mreapps.manga_translator.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mreapps.manga_translator.utils.ButtonComposable
import com.mreapps.manga_translator.ui.theme.Manga_translatorTheme
import kotlin.Unit

@Composable
fun ShowMainScreen(
    modifier: Modifier = Modifier,
    startScreenshotFlow: () -> Unit,
    onLoginClick: () -> Unit, ){
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
    ) {
        ButtonComposable(
            onClick = {
                onLoginClick()
            },
            message = "Login",
            modifier = Modifier
                .wrapContentSize()
                .height(50.dp)
                .width(75.dp)
                .align(Alignment.TopEnd),
            shape = RoundedCornerShape(100.dp),
            backgroundColor = Color(0x26007bff),
            textColor = Color(0xFF0067ff),
            textSize = 17.sp

        )
        Spacer(modifier = Modifier.height(20.dp))



        ButtonComposable(
            onClick = {
                startScreenshotFlow()
            },
            message = "Start Translation",
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(vertical = 5.dp)
                .align ( Alignment.BottomEnd )
                .height(70.dp),
            shape = RoundedCornerShape(10.dp),
            backgroundColor = Color(0xFF007bff),
            pressedColor = Color(0xFF1c4e87),
            textSize = 20.sp
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)

@Composable

fun ShowMainScreenPreview(){
    Manga_translatorTheme {
        ShowMainScreen(
            startScreenshotFlow = {},
            onLoginClick = {}
        )
    }
}
