package com.gavin.dapurwawa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gavin.dapurwawa.ui.navigation.DapurWawaNavHost
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DapurWawaTheme {
                // Sementara start di Discover. Bottom bar + Home (Rafi) & Akun (Wawa)
                // ditambahkan di DapurWawaNavHost saat digabung.
                DapurWawaNavHost()
            }
        }
    }
}
