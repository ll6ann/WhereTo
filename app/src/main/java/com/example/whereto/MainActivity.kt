
package com.example.whereto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whereto.auth.LoginScreen
import com.example.whereto.uii.WhereToApp
import com.example.whereto.ui.theme.WheretoTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WheretoTheme {

                var authChecked by remember {
                    mutableStateOf(false)
                }

                var isLoggedIn by remember {
                    mutableStateOf(false)
                }

                LaunchedEffect(Unit) {
                    delay(900)

                    isLoggedIn =
                        FirebaseAuth.getInstance().currentUser != null

                    authChecked = true
                }

                when {
                    !authChecked -> {
                        SplashScreen()
                    }

                    isLoggedIn -> {
                        WhereToApp(
                            onLogout = {
                                FirebaseAuth.getInstance().signOut()
                                isLoggedIn = false
                            }
                        )
                    }

                    else -> {
                        LoginScreen(
                            onLoginSuccess = {
                                isLoggedIn = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF3ECFF),
                        Color.White
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .background(
                        color = Color(0xFF7138D8),
                        shape = RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "W",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "WhereTo",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7138D8)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Твой следующий план начинается здесь",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(Modifier.height(32.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Color(0xFF7138D8),
                strokeWidth = 3.dp
            )
        }
    }
}
