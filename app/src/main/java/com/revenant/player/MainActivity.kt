package com.revenant.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.revenant.player.ui.RevenantApp
import com.revenant.player.ui.theme.RevenantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RevenantTheme { RevenantApp() } }
    }
}
