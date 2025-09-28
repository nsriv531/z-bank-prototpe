package com.zbankmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zbankmobile.data.ZBankRepository
import kotlinx.coroutines.launch

@Composable
fun SetupScreen(onFinished: () -> Unit) {
    val repo = remember { ZBankRepository.instance }
    var chequing by remember { mutableStateOf(false) }
    var savings by remember { mutableStateOf(false) }
    var tfsa by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Select account types to open", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(chequing, onCheckedChange = { chequing = it }); Text("Chequing", Modifier.padding(start = 4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(savings, onCheckedChange = { savings = it }); Text("Savings", Modifier.padding(start = 4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(tfsa, onCheckedChange = { tfsa = it }); Text("TFSA", Modifier.padding(start = 4.dp))
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            scope.launch {
                try {
                    repo.setupAccounts(chequing, savings, tfsa)
                    onFinished()
                } catch (t: Throwable) {
                    error = t.message
                }
            }
        }) { Text("Continue") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}