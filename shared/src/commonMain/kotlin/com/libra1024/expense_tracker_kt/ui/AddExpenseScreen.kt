package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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

    Scaffold(
        topBar = { TopAppBar(title = { Text(LocalAppStrings.current.addExpense) }) }
    ) { padding ->
        if (showCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showCategoryDialog = false },
                title = { Text("Nueva Categoría") },
                text = {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Nombre de categoría") }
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
                    OutlinedTextField(
                        value = newPaymentName,
                        onValueChange = { newPaymentName = it },
                        label = { Text("Nombre del método") }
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

        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text(LocalAppStrings.current.amount) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) }
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(LocalAppStrings.current.description) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).height(100.dp),
                        maxLines = 3,
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                    )
            
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(LocalAppStrings.current.category) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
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
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Método de Pago") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPayment) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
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
                        val currentDate = "2026-07-04"
                        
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
    }
}
