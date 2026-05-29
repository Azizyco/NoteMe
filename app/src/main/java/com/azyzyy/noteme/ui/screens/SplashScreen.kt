package com.azyzyy.noteme.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azyzyy.noteme.R
import com.azyzyy.noteme.ui.theme.Primary
import com.azyzyy.noteme.ui.theme.PrimaryLight
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onReady: (isLoggedIn: Boolean) -> Unit, isLoggedIn: Boolean) {
    val scale = remember { Animatable(0.5f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        delay(1200)
        onReady(isLoggedIn)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(id = R.drawable.ic_noteme_logo),
                contentDescription = "NoteMe Logo",
                tint = Color.Unspecified,
                modifier = Modifier
                    .scale(scale.value)
                    .size(110.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "NoteMe",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Catat harimu, atur waktumu",
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryLight,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(48.dp))
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.7f),
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
