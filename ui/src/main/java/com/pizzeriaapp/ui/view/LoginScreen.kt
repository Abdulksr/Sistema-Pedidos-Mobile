package com.pizzeriaapp.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pizzeriaapp.data.model.CuentaUsuario
import com.pizzeriaapp.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    logoResId: Int? = null,
    onLoginExitoso: (CuentaUsuario) -> Unit
) {
    val mensaje by authViewModel.mensaje.observeAsState("")
    var modoRecuperar by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (logoResId != null) {
                    Image(
                        painter = painterResource(id = logoResId),
                        contentDescription = "Logo PizzeriaApp",
                        modifier = Modifier.size(72.dp)
                    )
                }

                Text(
                    text = if (modoRecuperar) "Recuperar Contraseña" else "Iniciar Sesión — PizzeriaApp",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                AnimatedVisibility(
                    visible = !modoRecuperar, enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(200))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                authViewModel.iniciarSesion(
                                    email, password,
                                    onLoginExitoso
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Ingresar")
                        }
                    }
                }

                AnimatedVisibility(
                    visible = modoRecuperar, enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(200))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nuevaPassword,
                            onValueChange = { nuevaPassword = it },
                            label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                authViewModel.recuperarPassword(email, nuevaPassword) {
                                    nuevaPassword = ""
                                    password = ""
                                    modoRecuperar = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Actualizar Contraseña")
                        }
                    }
                }

                if (mensaje.isNotBlank()) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (mensaje.startsWith("Error"))
                            MaterialTheme.colorScheme.error else
                            MaterialTheme.colorScheme.primary
                    )
                }

                TextButton(
                    onClick = {
                        modoRecuperar = !modoRecuperar
                        authViewModel.limpiarMensaje()
                    }
                ) {
                    Text(if (modoRecuperar) "Volver a Iniciar Sesión" else "¿Olvidaste tu contraseña?")
                }
            }
        }
    }
}