
# ZBank Mobile (Android Prototype)

Native Android prototype of the Z-Bank web app using **Kotlin + Jetpack Compose + Material 3 + Navigation**,
with **Supabase** backend via `supabase-kt`.

## Quick start

1. Open this folder in **Android Studio (Hedgehog+ recommended)**.
2. Add your Supabase credentials in either **`local.properties`** (root of project) or **`app/src/main/assets/secrets.properties`).
   ```properties
   SUPABASE_URL=https://YOUR_PROJECT.supabase.co
   SUPABASE_ANON_KEY=ey...
   ```
3. Ensure your Supabase DB has the following tables (or adjust `ZBankRepository`):
   - `accounts(id uuid pk default uuid_generate_v4(), user_id uuid, number text, type text, balance numeric)`
   - `transactions(id uuid pk default uuid_generate_v4(), account_id uuid, description text, amount numeric, date date)`
4. Run on an emulator or device.

### Screens
- **AuthGate**: Sign-in / Sign-up using Supabase Auth.
- **Setup**: Choose Chequing / Savings / TFSA to initialize accounts (default $1000 balance).
- **Dashboard**: Lists accounts & balances.
- **Account**: Shows transactions and balance.

> Note: For production, secure keys with Remote Config / backend proxy; this prototype uses BuildConfig/asset placeholders for development only.
