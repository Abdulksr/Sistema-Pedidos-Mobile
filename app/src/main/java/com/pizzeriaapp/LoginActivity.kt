package com.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeriaapp.data.repository.AuthRepositoryImpl
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl
import com.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.pizzeriaapp.ui.view.LoginScreen
import com.pizzeriaapp.ui.viewmodel.AuthViewModel
import com.pizzeriaapp.ui.viewmodel.PizzeriaViewModelFactory

/**
 * Activity de entrada (LAUNCHER) de la app.
 * Si el inicio de sesión sale bien, abre MainActivity y cierra esta pantalla con finish()
 * para que el usuario no vuelva al login al presionar Atrás.
 */
class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = PizzeriaViewModelFactory(PizzeriaRepositoryImpl, AuthRepositoryImpl)

        setContent {
            PizzeriaAppTheme {
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                LoginScreen(
                    authViewModel = authViewModel,
                    logoResId = R.drawable.ic_pizza_logo,
                    onLoginExitoso = { cuenta ->
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra("EXTRA_USER_NOMBRE", cuenta.nombre)
                            putExtra("EXTRA_USER_EMAIL", cuenta.email)
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}