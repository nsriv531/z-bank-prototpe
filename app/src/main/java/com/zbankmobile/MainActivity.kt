package com.zbankmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zbankmobile.ui.screens.*
import com.zbankmobile.ui.theme.ZBankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZBankTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ZBankNav()
                }
            }
        }
    }
}

@Composable
fun ZBankNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "auth") {
        composable("auth") { AuthGate(onAuthed = { nav.navigate("dashboard") { popUpTo("auth") { inclusive = true } } },
            onSetupRequired = { nav.navigate("setup") { popUpTo("auth") { inclusive = true } } }
        ) }
        composable("setup") { SetupScreen(onFinished = { nav.navigate("dashboard") { popUpTo("setup") { inclusive = true } } }) }
        composable("dashboard") { DashboardScreen(
            onOpenAccount = { id -> nav.navigate("account/$id") },
            onLogout = { nav.navigate("auth") { popUpTo(0) } }
        ) }
        composable("account/{accountId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("accountId") ?: ""
            AccountScreen(accountId = id, onBack = { nav.popBackStack() })
        }
    }
}