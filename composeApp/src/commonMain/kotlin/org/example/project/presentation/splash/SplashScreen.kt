package org.example.project.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kmpproject.composeapp.generated.resources.Res
import kmpproject.composeapp.generated.resources.ic_kotlin
import kotlinx.coroutines.delay
import org.example.project.presentation.user_list.UserListScreen
import org.jetbrains.compose.resources.painterResource

@Composable
fun App() {
    MaterialTheme {
        Navigator(SplashScreen())
    }
}

class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        LaunchedEffect(Unit) {
            delay(1500)
            navigator.replace(UserListScreen())
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(Res.drawable.ic_kotlin),
                contentDescription = "App Logo",
                modifier = Modifier.size(144.dp)
            )
        }
    }
}