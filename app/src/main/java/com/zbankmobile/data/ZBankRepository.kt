package com.zbankmobile.data

import android.content.Context
import com.zbankmobile.model.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object ZBankRepository {

    // Singleton instance accessor (for Composables without DI)
    val instance: ZBankRepository get() = this

    private lateinit var client: SupabaseClient

    @Serializable
    private data class NewAccount(
        @SerialName("user_id") val userId: String,
        val type: String,
        val number: String,
        val balance: Double
    )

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
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun login(email: String, password: String) = withContext(Dispatchers.IO) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        client.auth.signOut()
    }

    /**
     * requiresSetup() mirrors your web logic:
     * check a 'account_toggles' or user profile row; here we infer by checking if user has any accounts.
     */
    suspend fun requiresSetup(): Boolean = withContext(Dispatchers.IO) {
        val uid = client.auth.currentUserOrNull()?.id ?: return@withContext true
        val res = client.from("accounts").select {
            filter { eq("user_id", uid) }
            limit(1)
        }.decodeList<Account>()
        return@withContext res.isEmpty()
    }

    suspend fun setupAccounts(chequing: Boolean, savings: Boolean, tfsa: Boolean) = withContext(Dispatchers.IO) {
        val uid = client.auth.currentUserOrNull()?.id ?: throw IllegalStateException("Not authenticated")
        val inserts = mutableListOf<NewAccount>()
        fun newAcc(type: String) {
            inserts += NewAccount(
                userId = uid,
                type = type,
                number = (10000000..99999999).random().toString(),
                balance = 1000.0
            )
        }
        if (chequing) newAcc("Chequing")
        if (savings) newAcc("Savings")
        if (tfsa) newAcc("TFSA")
        if (inserts.isEmpty()) return@withContext
        client.from("accounts").insert(inserts)
    }

    suspend fun fetchAccounts(): List<Account> = withContext(Dispatchers.IO) {
        val uid = client.auth.currentUserOrNull()?.id ?: return@withContext emptyList()
        client.from("accounts").select {
            filter { eq("user_id", uid) }
        }.decodeList()
    }

    suspend fun fetchAccountDetail(accountId: String): AccountDetail = withContext(Dispatchers.IO) {
        val acc = client.from("accounts").select {
            filter { eq("id", accountId) }
            limit(1)
        }.decodeList<Account>().firstOrNull() ?: Account(accountId, "", "", 0.0)
        val tx = client.from("transactions").select {
            filter { eq("account_id", accountId) }
            order("date", Order.DESCENDING)
        }.decodeList<Transaction>()
        AccountDetail(balance = acc.balance, transactions = tx)
    }
}
