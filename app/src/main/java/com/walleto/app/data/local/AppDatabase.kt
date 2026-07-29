package com.walleto.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.walleto.app.data.local.dao.GoalDao
import com.walleto.app.data.local.dao.TransactionDao
import com.walleto.app.data.local.dao.UserDao
import com.walleto.app.data.local.entity.SavingsGoal
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.local.entity.UserProfile

@Database(
    entities = [TransactionEntity::class, UserProfile::class, SavingsGoal::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun userDao(): UserDao
    abstract fun goalDao(): GoalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val masterKey = androidx.security.crypto.MasterKey.Builder(context)
                    .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
                    .build()

                val sharedPreferences = androidx.security.crypto.EncryptedSharedPreferences.create(
                    context,
                    "db_secure_prefs",
                    masterKey,
                    androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )

                var passphrase = sharedPreferences.getString("db_passphrase", null)
                if (passphrase == null) {
                    val secureRandom = java.security.SecureRandom()
                    val bytes = ByteArray(32)
                    secureRandom.nextBytes(bytes)
                    passphrase = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                    sharedPreferences.edit().putString("db_passphrase", passphrase).apply()
                }

                val supportFactory = net.sqlcipher.database.SupportFactory(passphrase!!.toByteArray())

                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "walleto_database"
                )
                    .openHelperFactory(supportFactory)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

