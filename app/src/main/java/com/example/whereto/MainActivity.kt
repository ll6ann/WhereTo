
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

    val pink = Color(0xFFE58AAF)
    val darkText = Color(0xFF593D50)
    val secondaryText = Color(0xFF9B7C91)
    val lightPink = Color(0xFFFCE4EC)
    val background = Color(0xFFFFF3F7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        background,
                        lightPink,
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
                        color = pink,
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
                color = pink
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Твой следующий план начинается здесь",
                fontSize = 14.sp,
                color = darkText
            )

            Spacer(Modifier.height(32.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = pink,
                strokeWidth = 3.dp
            )
        }
    }
}
