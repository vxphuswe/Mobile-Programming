package com.example.smartcalculator

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartcalculator.ui.AppNavigation
import com.example.smartcalculator.ui.CalculatorViewModel
import com.example.smartcalculator.ui.CasioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Shared ViewModel ở cấp Activity: một nguồn dữ liệu lịch sử cho cả 3 màn hình
            val vm: CalculatorViewModel = viewModel()
            val dark = vm.darkMode ?: true   // mặc định: thân máy tối kiểu Casio

            // Đổi màu biểu tượng thanh trạng thái theo chế độ sáng/tối của app
            LaunchedEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    navigationBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                )
            }

            CasioTheme(dark = dark) {
                AppNavigation(vm)
            }
        }
    }
}
