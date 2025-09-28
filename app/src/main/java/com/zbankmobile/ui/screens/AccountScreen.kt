package com.zbankmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zbankmobile.data.ZBankRepository
import com.zbankmobile.model.Transaction
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(accountId: String, onBack: () -> Unit) {
    val repo = remember { ZBankRepository.instance }
    var txns by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var balance by remember { mutableStateOf(0.0) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(accountId) {
        loading = true
        val detail = repo.fetchAccountDetail(accountId)
        balance = detail.balance
        txns = detail.transactions
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Account", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Balance: $${"%.2f".format(balance)}", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (loading) LinearProgressIndicator()
        txns.forEach {
            ListItem(
                headlineContent = { Text(it.description) },
                supportingContent = { Text(it.date) },
                trailingContent = { Text((if (it.amount >= 0) "+" else "") + "$" + "%.2f".format(it.amount)) }
            )
            Divider()
        }
    }
}