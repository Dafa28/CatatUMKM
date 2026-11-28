package com.example.catatumkm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.catatumkm.screen.DaftarScreen
import com.example.catatumkm.ui.theme.CatatUMKMTheme
import com.example.catatumkm.viewmodel.TransaksiViewModel

class MainActivity : ComponentActivity() {
    private val vm: TransaksiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatatUMKMTheme {
                DaftarScreen(vm)
            }
        }
    }
}