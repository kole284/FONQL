package com.kole.fonql

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kole.fonql.ui.SqlScreen
import com.kole.fonql.ui.theme.FONQLTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FONQLTheme {
                SqlScreen()
            }
        }
    }
}
