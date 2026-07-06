package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.model.AppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentTheme: String,
    dailyLimit: Double,
    currentLanguage: String,
    onApplySettings: (String, Double, String) -> Unit,
    onOpenDrawer: () -> Unit
) {
    var limitInput by remember { mutableStateOf(dailyLimit.toString().removeSuffix(".0")) }
    
    val initialLanguage = if (currentLanguage.lowercase().startsWith("en")) AppLanguage.ENGLISH else AppLanguage.SPANISH
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }
    
    var expandedLanguage by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableStateOf(currentTheme) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalAppStrings.current.settings) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            
            Text(LocalAppStrings.current.language, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedLanguage,
                onExpandedChange = { expandedLanguage = !expandedLanguage },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = selectedLanguage.nativeName,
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
                    AppLanguage.entries.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang.nativeName) },
                            onClick = { selectedLanguage = lang; expandedLanguage = false }
                        )
                    }
                }
            }

            var expandedTheme by remember { mutableStateOf(false) }
            Text(LocalAppStrings.current.theme, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            ExposedDropdownMenuBox(
                expanded = expandedTheme,
                onExpandedChange = { expandedTheme = !expandedTheme },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                OutlinedTextField(
                    value = selectedTheme,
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
                    listOf(LocalAppStrings.current.sysTheme, LocalAppStrings.current.lightTheme, LocalAppStrings.current.darkTheme).forEach { theme ->
                        DropdownMenuItem(
                            text = { Text(theme) },
                            onClick = { selectedTheme = theme; expandedTheme = false }
                        )
                    }
                }
            }

            Text(LocalAppStrings.current.dailyLimit, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            OutlinedTextField(
                value = limitInput,
                onValueChange = { limitInput = it },
                label = { Text(LocalAppStrings.current.dailyLimitAmount) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            )

            Button(
                onClick = { 
                    val limit = limitInput.toDoubleOrNull()?.takeIf { it >= 0 } ?: dailyLimit
                    limitInput = limit.toString().removeSuffix(".0")
                    onApplySettings(selectedTheme, limit, selectedLanguage.code) 
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Text(LocalAppStrings.current.applyChanges)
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
