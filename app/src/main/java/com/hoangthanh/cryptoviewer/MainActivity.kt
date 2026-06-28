package com.hoangthanh.cryptoviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hoangthanh.cryptoviewer.navigation.AppNavGraph
import com.hoangthanh.cryptoviewer.ui.theme.CryptoViewerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CryptoViewerTheme {
                AppNavGraph()
            }
        }
    }
}
