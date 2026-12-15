package com.mreapps.manga_translator.utils

import android.graphics.drawable.Icon
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

@Composable
fun ButtonComposable (onClick: () -> Unit, modifier: Modifier = Modifier,
                      message: String = "",
                      shape: Shape = RoundedCornerShape(0.dp),
                      backgroundColor: Color = Color(0xFF007bff),
                      pressedColor: Color = Color(0xFF007bff),
                      textColor: Color = Color.White,
                      textSize: TextUnit = 10.sp,
                      icon: ImageVector ?= null,
                      iconSize: Dp = 10.dp,
                      iconColor: Color = Color.Black,
                      iconAlignment: Alignment = Alignment.CenterStart,
)
{
    val interactionSrc = remember { MutableInteractionSource() }
    val pressed by interactionSrc.collectIsPressedAsState()

    val backgroundChange by animateColorAsState(
        targetValue = if(pressed) pressedColor else backgroundColor,
        animationSpec = tween(
            300,
            easing = FastOutSlowInEasing
        ),
        label = "backgroundChange"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSrc,
        color = backgroundChange,
        modifier = modifier,
        shape = shape,
    ){
        Box(
            modifier = Modifier.wrapContentSize()
        ){
            if(message.isNotEmpty()){
                Text( text = message, color=textColor, fontSize = textSize)
            }

            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .align(iconAlignment)
                        .size(iconSize)
                )
            }
        }

    }
}

