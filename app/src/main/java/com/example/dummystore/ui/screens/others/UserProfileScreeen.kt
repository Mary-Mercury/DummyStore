package com.example.dummystore.ui.screens.others

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.dummystore.R
import com.example.dummystore.data.AuthState
import com.example.dummystore.data.User

@Composable
fun UserProfileScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel
) {
    val authState by viewModel.authState.collectAsState()

    // Сессия пропала (логаут, протухший токен) — уходим с экрана.
    // Важно реагировать именно на Unauthorized, а не на null: пока идёт /auth/me,
    // данных ещё нет, и «прыгать» назад рано.
    LaunchedEffect(authState) {
        if (authState is AuthState.Unauthorized) {
            navController.popBackStack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding()
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (val state = authState) {
            is AuthState.Authorized -> ProfileContent(
                user = state.user,
                onLogout = { viewModel.logout() }
            )

            is AuthState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.padding(10.dp))
                Button(onClick = { viewModel.restoreSession() }) {
                    Text(text = "Повторить")
                }
            }

            AuthState.Loading, AuthState.Unauthorized -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ProfileContent(
    user: User,
    onLogout: () -> Unit
) {
    val data = listOf(
        Pair("username", user.username),
        Pair("first name", user.firstName),
        Pair("last name", user.lastName),
        Pair("gender", user.gender),
        Pair("email", user.email)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = user.image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.placeholder_400x300),
            error = painterResource(R.drawable.placeholder_400x300),
            fallback = painterResource(R.drawable.placeholder_400x300),
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.padding(20.dp))
        CardArea {
            data.forEachIndexed { index, string ->
                ItemCard(
                    text = string.second,
                    label = string.first
                )
                if (index < data.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 1.dp,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.padding(30.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onLogout
        ) {
            Text(
                text = "Logout"
            )
        }
    }
}
