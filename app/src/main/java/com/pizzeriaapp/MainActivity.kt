package com.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.pizzeriaapp.ui.viewmodel.MainViewModel
import com.pizzeriaapp.ui.viewmodel.RegistroViewModel
import com.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.pizzeriaapp.ui.view.PizzeriaAppScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                val mainViewModel: MainViewModel = viewModel()
                val registroViewModel: RegistroViewModel = viewModel()
                val consultaViewModel: ConsultaViewModel = viewModel()
                PizzeriaAppScreen(
                    mainViewModel = mainViewModel,
                    registroViewModel = registroViewModel,
                    consultaViewModel = consultaViewModel
                )
            }
        }
    }
}