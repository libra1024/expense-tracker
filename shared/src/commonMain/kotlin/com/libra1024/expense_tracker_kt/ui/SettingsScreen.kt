package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appTheme: String,
    onThemeChange: (String) -> Unit,
    onOpenDrawer: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("es") }
    var expandedLanguage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            
            Text("Idioma", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedLanguage,
                onExpandedChange = { expandedLanguage = !expandedLanguage },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = if (selectedLanguage == "es") "Español" else "English",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguage) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedLanguage,
                    onDismissRequest = { expandedLanguage = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Español") },
                        onClick = { selectedLanguage = "es"; expandedLanguage = false }
                    )
                    DropdownMenuItem(
                        text = { Text("English") },
                        onClick = { selectedLanguage = "en"; expandedLanguage = false }
                    )
                }
            }

            var expandedTheme by remember { mutableStateOf(false) }
            Text("Tema", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedTheme,
                onExpandedChange = { expandedTheme = !expandedTheme },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = appTheme,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTheme) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedTheme,
                    onDismissRequest = { expandedTheme = false }
                ) {
                    listOf("System", "Light", "Dark").forEach { theme ->
                        DropdownMenuItem(
                            text = { Text(theme) },
                            onClick = { onThemeChange(theme); expandedTheme = false }
                        )
                    }
                }
            }

            Button(
                onClick = { /* Placeholder for Google Login */ },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text("Iniciar sesión con Google")
            }

            Button(
                onClick = { /* Placeholder for Google Sheets Sync */ },
                modifier = Modifier.fillMaxWidth(),
                enabled = false // Disabled until login is implemented
            ) {
                Text("Sincronizar con Google Sheets")
            }
        }
    }
}
