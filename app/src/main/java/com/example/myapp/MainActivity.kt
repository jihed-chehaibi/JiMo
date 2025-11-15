package com.example.myapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.navigation.compose.*
import com.example.myapp.ui.screens.*
import com.example.myapp.ui.components.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.example.myapp.datastore.LocaleDataStore
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.material3.Scaffold
import com.example.app.HomeScreen
import com.example.myapp.screen.LoginScreen
import com.example.myapp.screen.RegisterScreen

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            println("Permission notifications acceptée ? $isGranted")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askNotificationPermission()
        setContent {
            val navController = rememberNavController()
            val auth = FirebaseAuth.getInstance()
            var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }


            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val loggedIn = firebaseAuth.currentUser != null
                    if (loggedIn != isLoggedIn) {
                        isLoggedIn = loggedIn
                        navController.navigate(if (loggedIn) "home" else "login") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }


            val localeDataStore = LocaleDataStore(this)
            var currentLang by remember { mutableStateOf("fr") }

            LaunchedEffect(Unit) {
                localeDataStore.languageFlow.collectLatest { lang ->
                    currentLang = lang
                    updateLocale(lang)
                }
            }


            Scaffold(
                bottomBar = {
                    if (isLoggedIn) {
                        BottomNavBar(navController)
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = if (isLoggedIn) "home" else "login",
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding)
                ) {
                    composable("login") { LoginScreen(navController) }
                    composable("register") { RegisterScreen(navController) }
                    composable("home") { HomeScreen(navController) }
                    composable("products") { ProductScreen(navController) }
                    composable("users") { UsersScreen(navController) }
                    composable("profile") { ProfileScreen(navController) }
                    composable("settings") { SettingsScreen(navController, localeDataStore) }
                }
            }
        }
    }
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun updateLocale(lang: String) {
        val locale = java.util.Locale(lang)
        java.util.Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        baseContext.createConfigurationContext(config)
    }
}
