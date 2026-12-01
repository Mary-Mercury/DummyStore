package com.example.dummystore.ui.screens.others

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.dummystore.R
import com.example.dummystore.data.User
import com.example.dummystore.ui.theme.DummyStoreTheme

@Composable
fun UserProfileScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    user: User
) {
    val data = listOf(
        Pair("username", user.username),
        Pair("first name", user.firstName),
        Pair("last name", user.lastName),
        Pair("gender", user.gender),
        Pair("email", user.email)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding()
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.placeholder_400x300),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.padding(20.dp))
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            CardArea {
                data.forEachIndexed { index, string ->
                    ItemCard(
                        text = string.second,
                        label = string.first
                    )
                    if (index < data.size-1) {
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            thickness = 1.dp,
                        )
                    }
                }
            }
        }
    }
}
