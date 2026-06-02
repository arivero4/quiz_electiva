package com.example.myapplication.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.model.TransactionType
import com.example.myapplication.ui.theme.ExpenseRed
import com.example.myapplication.ui.theme.IncomeGreen
import com.example.myapplication.viewmodel.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onNavigateBack: () -> Unit,
    viewModel: ExpenseViewModel = viewModel()
) {
    val context = LocalContext.current
    val transactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val income by viewModel.totalIncome.collectAsState(initial = 0.0)
    val expense by viewModel.totalExpense.collectAsState(initial = 0.0)
    val balance by viewModel.balance.collectAsState(initial = 0.0)

    val reportText = """
        REPORTE MENSUAL DE GASTOS
        -------------------------
        Ingresos Totales: $${String.format("%.2f", income ?: 0.0)}
        Gastos Totales: $${String.format("%.2f", expense ?: 0.0)}
        Balance Final: $${String.format("%.2f", balance)}
        -------------------------
        Transacciones:
        ${transactions.joinToString("\n") { t -> 
            "${if (t.type == TransactionType.INCOME) "[+]" else "[-]"} ${t.description}: $${t.amount}"
        }}
    """.trimIndent()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte Mensual") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Reporte de Gastos")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Imprimir/Compartir Reporte"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = "Resumen Financiero", style = MaterialTheme.typography.headlineSmall)
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ReportRow("Ingresos", "$${String.format("%.2f", income ?: 0.0)}", IncomeGreen)
                        ReportRow("Egresos", "$${String.format("%.2f", expense ?: 0.0)}", ExpenseRed)
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        ReportRow("Balance Neto", "$${String.format("%.2f", balance)}", if (balance >= 0) IncomeGreen else ExpenseRed, true)
                    }
                }
            }

            item {
                Text(text = "Desglose por Categoría", style = MaterialTheme.typography.titleMedium)
            }

            val categoryTotals = transactions.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { if (it.type == TransactionType.EXPENSE) it.amount else 0.0 } }
                .filter { it.value > 0 }

            items(categoryTotals.toList()) { (category, total) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = category)
                    Text(text = "$${String.format("%.2f", total)}", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ReportRow(label: String, value: String, color: androidx.compose.ui.graphics.Color, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(text = value, color = color, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
    }
}
