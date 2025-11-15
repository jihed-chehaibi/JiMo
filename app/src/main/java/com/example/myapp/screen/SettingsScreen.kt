package com.example.myapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapp.datastore.LocaleDataStore
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(navController: NavController, localeDataStore: LocaleDataStore) {
    val scope = rememberCoroutineScope()
    var selectedLang by remember { mutableStateOf("fr") }


    LaunchedEffect(Unit) {
        localeDataStore.languageFlow.collect { lang ->
            selectedLang = lang
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text("Settings", fontSize = 24.sp, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Language preference ", fontSize = 18.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row {

                Button(
                    onClick = {
                        scope.launch { localeDataStore.setLanguage("fr") }
                    },
                    colors = if (selectedLang == "fr") ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ) else ButtonDefaults.buttonColors(),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("FR", color = if (selectedLang == "fr") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                }


                Button(
                    onClick = {
                        scope.launch { localeDataStore.setLanguage("en") }
                    },
                    colors = if (selectedLang == "en") ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ) else ButtonDefaults.buttonColors()
                ) {
                    Text("EN", color = if (selectedLang == "en") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
