package com.calc580.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.calc580.app.ui.calculator.CalculatorScreen
import com.calc580.app.ui.calculator.CalculatorViewModel
import com.calc580.app.ui.theme.Calc580Theme

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0E1014.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF0E1014.toInt()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            Calc580Theme {
                CalculatorScreen(viewModel = viewModel)
            }
        }
    }
}
