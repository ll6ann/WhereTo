
package com.example.whereto.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

private val Purple = Color(0xFF7138D8)
private val DarkText = Color(0xFF29213A)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isRegistration by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        disabledTextColor = Color.DarkGray,
        cursorColor = Purple,
        focusedBorderColor = Purple,
        unfocusedBorderColor = Color(0xFFBDB5C9),
        focusedLabelColor = Purple,
        unfocusedLabelColor = Color.DarkGray,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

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
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WhereTo",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = Purple
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isRegistration) {
                    "Создай аккаунт и найди своё место"
                } else {
                    "Рады снова тебя видеть!"
                },
                fontSize = 17.sp,
                color = Color.DarkGray
            )

            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 5.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRegistration) "Регистрация" else "Вход в аккаунт",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Электронная почта") },
                        singleLine = true,
                        enabled = !loading,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        )
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Пароль") },
                        singleLine = true,
                        enabled = !loading,
                        colors = fieldColors,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    passwordVisible = !passwordVisible
                                }
                            ) {
                                Text(
                                    if (passwordVisible) "Скрыть" else "Показать",
                                    color = Purple
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        )
                    )

                    if (isRegistration) {
                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                message = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Повтори пароль") },
                            singleLine = true,
                            enabled = !loading,
                            colors = fieldColors,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            )
                        )
                    } else {
                        TextButton(
                            onClick = {
                                message = ""

                                if (email.isBlank()) {
                                    isError = true
                                    message = "Сначала введи свой Email"
                                } else {
                                    loading = true

                                    auth.sendPasswordResetEmail(email.trim())
                                        .addOnCompleteListener { task ->
                                            loading = false

                                            if (task.isSuccessful) {
                                                isError = false
                                                message = "Письмо для сброса пароля отправлено"
                                            } else {
                                                isError = true
                                                message = "Не удалось отправить письмо. Проверь Email."
                                            }
                                        }
                                }
                            },
                            enabled = !loading
                        ) {
                            Text("Забыли пароль?", color = Purple)
                        }
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = if (isError) {
                                Color(0xFFB3261E)
                            } else {
                                Color(0xFF23834A)
                            },
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            message = ""

                            when {
                                email.isBlank() || password.isBlank() -> {
                                    isError = true
                                    message = "Заполни Email и пароль"
                                }

                                isRegistration && password.length < 6 -> {
                                    isError = true
                                    message = "Пароль должен содержать минимум 6 символов"
                                }

                                isRegistration && password != confirmPassword -> {
                                    isError = true
                                    message = "Пароли не совпадают"
                                }

                                else -> {
                                    loading = true

                                    val task = if (isRegistration) {
                                        auth.createUserWithEmailAndPassword(
                                            email.trim(),
                                            password
                                        )
                                    } else {
                                        auth.signInWithEmailAndPassword(
                                            email.trim(),
                                            password
                                        )
                                    }

                                    task.addOnCompleteListener { result ->
                                        loading = false

                                        if (result.isSuccessful) {
                                            isError = false
                                            onLoginSuccess()
                                        } else {
                                            isError = true
                                            message = if (isRegistration) {
                                                "Не удалось создать аккаунт. Проверь Email и попробуй другой пароль."
                                            } else {
                                                "Не удалось войти. Проверь Email и пароль."
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !loading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        )
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isRegistration) {
                                    "Зарегистрироваться"
                                } else {
                                    "Войти"
                                },
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    TextButton(
                        onClick = {
                            isRegistration = !isRegistration
                            message = ""
                            password = ""
                            confirmPassword = ""
                            passwordVisible = false
                        },
                        enabled = !loading
                    ) {
                        Text(
                            text = if (isRegistration) {
                                "Уже есть аккаунт? Войти"
                            } else {
                                "Нет аккаунта? Зарегистрироваться"
                            },
                            color = Purple
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Твой следующий план начинается здесь",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}
