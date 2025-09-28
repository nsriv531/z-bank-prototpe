package com.zbankmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zbankmobile.data.ZBankRepository
import kotlinx.coroutines.launch

@Composable
fun AuthGate(onAuthed: () -> Unit, onSetupRequired: () -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (isLogin) "Sign In" else "Create Account", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        AuthForm(isLogin = isLogin, onAuthed = onAuthed, onSetupRequired = onSetupRequired)
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { isLogin = !isLogin }) {
            Text(if (isLogin) "No account? Sign up" else "Have an account? Sign in")
        }
    }
}

@Composable
private fun AuthForm(isLogin: Boolean, onAuthed: () -> Unit, onSetupRequired: () -> Unit) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val repo = remember { ZBankRepository.instance }

    fun proceedAfterAuth() {
        scope.launch {
            val needsSetup = repo.requiresSetup()
            if (needsSetup) onSetupRequired() else onAuthed()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            scope.launch {
                try {
                    if (isLogin) repo.login(email, password) else repo.signup(email, password)
                    proceedAfterAuth()
                } catch (t: Throwable) {
                    error = t.message ?: "Unknown error"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isLogin) "Sign In" else "Sign Up")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}