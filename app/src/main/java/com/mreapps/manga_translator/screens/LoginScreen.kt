package com.mreapps.manga_translator.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mreapps.manga_translator.ui.theme.Manga_translatorTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.mreapps.manga_translator.utils.ButtonComposable


@Composable
fun ShowLoginScreen(modifier: Modifier, onLogin: (String, String) -> Unit, onHomeClick: () -> Unit)
{
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
    ){
        ButtonComposable(
            modifier = Modifier
                .wrapContentSize(),
            onClick = onHomeClick,
            backgroundColor = Color.Transparent,
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            iconSize = 20.dp
        )
        Column (
            modifier = modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ){
            OutlinedTextField(
                value = email,
                onValueChange = {email = it},
                label = { Text("email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(40.dp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = {password = it},
                label = { Text("password") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {onLogin(email, password)}
                ),
                visualTransformation = if (showPass){
                    VisualTransformation.None
                }else{
                    PasswordVisualTransformation()
                },

                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Icon(
                            imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showPass) "show password" else "hide password"

                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

    }
}
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable

fun ShowLoginScreenPreview(){
    Manga_translatorTheme() {
        ShowLoginScreen(
            modifier = Modifier,
            onHomeClick = {},
            onLogin = {email, password ->}
        )
    }
}