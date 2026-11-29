package com.example.carti_api

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.carti_api.ui.theme.Carti_apiTheme
import com.example.carti_api.components.AppTopBar
import com.example.carti_api.ui.screens.AlbumScreen
import com.example.carti_api.ui.screens.SongScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
                  MyApp()
                }
            }
        }


@Composable
fun MyApp() {

    val navController = rememberNavController()
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }

    Carti_apiTheme (darkTheme = isDarkTheme) {

        Scaffold(
            topBar = {
                AppTopBar(
                    navController = navController,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "songs",
                modifier = Modifier.padding(padding)
            ) {
                composable("songs") {
                    SongScreen()
                }

                composable("albums") {
                    AlbumScreen()
                }
            }
        }
    }
}
