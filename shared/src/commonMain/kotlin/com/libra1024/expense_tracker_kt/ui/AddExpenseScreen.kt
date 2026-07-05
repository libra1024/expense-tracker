package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.libra1024.expense_tracker_kt.getTodayDate
import com.libra1024.expense_tracker_kt.model.Expense
import com.libra1024.expense_tracker_kt.service.ExpenseService
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    expenseService: ExpenseService,
    onNavigateBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    val categories by expenseService.categories.collectAsState(initial = emptyList())
    val paymentMethods by expenseService.paymentMethods.collectAsState(initial = emptyList())

    var category by remember(categories) { mutableStateOf(categories.firstOrNull() ?: "Comida") }
    var expandedCategory by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    var paymentMethod by remember(paymentMethods) { mutableStateOf(paymentMethods.firstOrNull() ?: "Efectivo") }
    var expandedPayment by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var newPaymentName by remember { mutableStateOf("") }

    val minimalistColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text(LocalAppStrings.current.addExpense) }) }
    ) { padding ->
        if (showCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showCategoryDialog = false },
                title = { Text("Nueva Categoría") },
                text = {
                    TextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Nombre de categoría") },
                        colors = minimalistColors
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            expenseService.addCategory(newCategoryName)
                            category = newCategoryName
                        }
                        showCategoryDialog = false
                        newCategoryName = ""
                    }) { Text("Agregar") }
                },
                dismissButton = {
                    TextButton(onClick = { showCategoryDialog = false }) { Text("Cancelar") }
                }
            )
        }

        if (showPaymentDialog) {
            AlertDialog(
                onDismissRequest = { showPaymentDialog = false },
                title = { Text("Nuevo Método de Pago") },
                text = {
                    TextField(
                        value = newPaymentName,
                        onValueChange = { newPaymentName = it },
                        label = { Text("Nombre del método") },
                        colors = minimalistColors
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newPaymentName.isNotBlank()) {
                            expenseService.addPaymentMethod(newPaymentName)
                            paymentMethod = newPaymentName
                        }
                        showPaymentDialog = false
                        newPaymentName = ""
                    }) { Text("Agregar") }
                },
                dismissButton = {
                    TextButton(onClick = { showPaymentDialog = false }) { Text("Cancelar") }
                }
            )
        }

        Column(modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            TextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(LocalAppStrings.current.amount) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                colors = minimalistColors
            )
            TextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(LocalAppStrings.current.description) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                minLines = 3,
                maxLines = 3,
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                colors = minimalistColors
            )
            
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                TextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(LocalAppStrings.current.category) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    colors = minimalistColors,
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    categories.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                category = selectionOption
                                expandedCategory = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Agregar Nueva...", color = MaterialTheme.colorScheme.primary) },
                        onClick = {
                            expandedCategory = false
                            showCategoryDialog = true
                        }
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = expandedPayment,
                onExpandedChange = { expandedPayment = !expandedPayment },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                TextField(
                    value = paymentMethod,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Método de Pago") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPayment) },
                    colors = minimalistColors,
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedPayment,
                    onDismissRequest = { expandedPayment = false }
                ) {
                    paymentMethods.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                paymentMethod = selectionOption
                                expandedPayment = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Agregar Nueva...", color = MaterialTheme.colorScheme.primary) },
                        onClick = {
                            expandedPayment = false
                            showPaymentDialog = true
                        }
                    )
                }
            }

            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    if (amountDouble > 0) {
                        val currentDate = getTodayDate().toString()
                        
                        val newExpense = Expense(
                            id = Random.nextInt().toString(),
                            amount = amountDouble,
                            category = category,
                            description = description,
                            date = currentDate,
                            paymentMethod = paymentMethod
                        )
                        expenseService.addExpense(newExpense)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(LocalAppStrings.current.save)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(LocalAppStrings.current.cancel)
            }
        }
    }
}
