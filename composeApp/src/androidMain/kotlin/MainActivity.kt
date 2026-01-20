package com.muss_coding.practice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import game.GameSettings
import ui.MazeScreen
import ui.RobotGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = GameSettings(this)
        setContent { RobotGameTheme { MazeScreen(settings) } }
    }
}
