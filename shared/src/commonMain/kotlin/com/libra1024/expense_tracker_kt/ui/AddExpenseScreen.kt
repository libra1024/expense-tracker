package com.libra1024.expense_tracker_kt.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    var category by remember { mutableStateOf("Comida") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nuevo Gasto") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            
            Text("Categoría", modifier = Modifier.padding(bottom = 4.dp))
            Row(modifier = Modifier.padding(bottom = 16.dp)) {
                Button(
                    onClick = { category = "Comida" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (category == "Comida") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                ) { Text("Comida") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { category = "Transporte" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (category == "Transporte") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                ) { Text("Transporte") }
            }

            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    if (amountDouble > 0) {
                        val newExpense = Expense(
                            id = Random.nextInt().toString(),
                            amount = amountDouble,
                            category = category,
                            description = description,
                            date = "2026-07-04" // Hardcoded for this prototype
                        )
                        expenseService.addExpense(newExpense)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Gasto")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}
