package com.zbankmobile.data

import android.content.Context
import com.zbankmobile.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ZBankRepository {

    // Singleton instance accessor (for Composables without DI)
    val instance: ZBankRepository get() = this

    private lateinit var client: SupabaseClient

    fun init(context: Context, url: String, anonKey: String) {
        client = createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = anonKey
        ) {
            install(Auth)
            install(Postgrest)
        }
    }

    suspend fun signup(email: String, password: String) = withContext(Dispatchers.IO) {
        client.gotrue.signUpWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun login(email: String, password: String) = withContext(Dispatchers.IO) {
        client.gotrue.loginWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        client.gotrue.logout()
    }

    /**
     * requiresSetup() mirrors your web logic:
     * check a 'account_toggles' or user profile row; here we infer by checking if user has any accounts.
     */
    suspend fun requiresSetup(): Boolean = withContext(Dispatchers.IO) {
        val uid = client.gotrue.currentUserOrNull()?.id ?: return@withContext true
        val res = client.postgrest["accounts"].select {
            eq("user_id", uid)
            limit(1)
        }.decodeList<Account>()
        return@withContext res.isEmpty()
    }

    suspend fun setupAccounts(chequing: Boolean, savings: Boolean, tfsa: Boolean) = withContext(Dispatchers.IO) {
        val uid = client.gotrue.currentUserOrNull()?.id ?: throw IllegalStateException("Not authenticated")
        val inserts = mutableListOf<Map<String, Any?>>()
        fun newAcc(type: String) {
            inserts += mapOf(
                "user_id" to uid,
                "type" to type,
                "number" to (10000000..99999999).random().toString(),
                "balance" to 1000.0
            )
        }
        if (chequing) newAcc("Chequing")
        if (savings) newAcc("Savings")
        if (tfsa) newAcc("TFSA")
        if (inserts.isEmpty()) return@withContext
        client.postgrest["accounts"].insert(inserts)
    }

    suspend fun fetchAccounts(): List<Account> = withContext(Dispatchers.IO) {
        val uid = client.gotrue.currentUserOrNull()?.id ?: return@withContext emptyList()
        client.postgrest["accounts"].select {
            eq("user_id", uid)
        }.decodeList()
    }

    suspend fun fetchAccountDetail(accountId: String): AccountDetail = withContext(Dispatchers.IO) {
        val acc = client.postgrest["accounts"].select {
            eq("id", accountId)
            limit(1)
        }.decodeList<Account>().firstOrNull() ?: Account(accountId, "", "", 0.0)
        val tx = client.postgrest["transactions"].select {
            eq("account_id", accountId)
            order("date", ascending = false)
        }.decodeList<Transaction>()
        AccountDetail(balance = acc.balance, transactions = tx)
    }
}