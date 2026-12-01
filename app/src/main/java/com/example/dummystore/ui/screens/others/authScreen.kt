package com.example.dummystore.ui.screens.others

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dummystore.data.AuthState

@Composable
fun AuthScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel
) {
    val userLogin by viewModel.username.collectAsState()
    val userPassword by viewModel.password.collectAsState()
    val authState by viewModel.authState.collectAsState()

    val loginError = authState is AuthState.Error

    Column(
        modifier = modifier.fillMaxSize().padding().padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                modifier = Modifier.weight(1f).padding(5.dp),
                onClick = {
                    //Просто заглушка
                },
                enabled = false
            ) {
                Text(
                    text = "login by ID"
                )
            }

            Button(
                modifier = Modifier.weight(1f).padding(5.dp),
                onClick = {
                    //Просто заглушка
                }
            ) {
                Text(
                    text = "login by password"
                )
            }
        }

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = userLogin,
            onValueChange = {
                viewModel.updateUsername(it)
            },
            label = { Text(text = "input your login") },
            placeholder = { Text(text = "emilys") },
            singleLine = true,
            supportingText = {
                if (loginError) {
                    Text(text = "проверь логин и пароль (например, emilys / emilyspass)")
                }
            },
            isError = loginError
        )

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = userPassword,
            onValueChange = {
                viewModel.updatePassword(it)
            },
            label = { Text(text = "input your password") },
            placeholder = { Text(text = "emilyspass") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = loginError
        )

        TextButton(
            onClick = {}
        ) {
            Text(
                modifier = Modifier,
                text = "Forgot password?",
                fontSize = 12.sp
            )
        }

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp),
            onClick = {
                viewModel.login()
                navController.navigate("userProfile") {
                    popUpTo("auth") {
                        inclusive = true
                    }
                }
            },
            enabled = authState !is AuthState.Loading
        ) {
            Text(text = "Login")
        }

        when (val state = authState) {
            is AuthState.Authorized -> Text(
                text = "Авторизация прошла успешно. Привет, ${state.user.username}!",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )

            is AuthState.Error -> Text(
                text = state.message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )

            AuthState.Loading, AuthState.Unauthorized -> Unit
        }
    }
}
