package com.lttbdt.homnayangi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lttbdt.homnayangi.core.navigation.AppNavGraph
import com.lttbdt.homnayangi.core.theme.HomNayAnGiTheme
import com.lttbdt.homnayangi.data.repository.FoodRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FoodRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            HomNayAnGiTheme {
                AppNavGraph()
            }
        }
    }
}
