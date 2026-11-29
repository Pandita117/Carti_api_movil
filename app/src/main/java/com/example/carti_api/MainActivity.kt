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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Carti_apiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                  MyApp()
                }
            }
        }
    }
}
fun MyApp() {

    val navController = rememberNavController()
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }

    GamesRetrofitTheme(darkTheme = isDarkTheme) {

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
                startDestination = "games",
                modifier = Modifier.padding(padding)
            ) {
                composable("games") {
                    GamesScreen()
                }

                composable("developers") {
                    DevelopersScreen()
                }
            }
        }
    }
}
