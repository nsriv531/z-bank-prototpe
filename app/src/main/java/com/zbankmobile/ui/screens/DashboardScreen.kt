package com.zbankmobile.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zbankmobile.data.ZBankRepository
import com.zbankmobile.model.Account
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(onOpenAccount: (String) -> Unit, onLogout: () -> Unit) {
    val repo = remember { ZBankRepository.instance }
    var accounts by remember { mutableStateOf<List<Account>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loading = true
        accounts = repo.fetchAccounts()
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("ZBank Mobile", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        if (loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else {
            accounts.forEach { acc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { onOpenAccount(acc.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${acc.type} • ${acc.number}")
                        Text("Balance: $${"%.2f".format(acc.balance)}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = {
            scope.launch { repo.logout(); onLogout() }
        }, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
    }
}