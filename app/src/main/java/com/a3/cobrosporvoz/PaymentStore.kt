package com.a3.cobrosporvoz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest

data class Payment(val id: Long, val date: Long, val sender: String, val amount: String)

class PaymentStore(context: Context) : SQLiteOpenHelper(context, "a3_payments.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, date INTEGER, sender TEXT, amount TEXT, notification_key TEXT UNIQUE)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE payments ADD COLUMN notification_key TEXT")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_payments_notification_key ON payments(notification_key)")
        }
    }

    // Conserva solo los datos mínimos del cobro y una huella para evitar duplicados.
    // No guarda el texto completo de la notificación.
    fun add(sender: String, amount: String, notificationText: String): Boolean {
        val key = MessageDigest.getInstance("SHA-256")
            .digest(notificationText.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        val values = ContentValues().apply {
            put("date", System.currentTimeMillis())
            put("sender", sender)
            put("amount", amount)
            put("notification_key", key)
        }
        return writableDatabase.insertWithOnConflict(
            "payments",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun all(): List<Payment> {
        val out = mutableListOf<Payment>()
        readableDatabase.rawQuery(
            "SELECT id,date,sender,amount FROM payments ORDER BY date DESC LIMIT 100",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out += Payment(c.getLong(0), c.getLong(1), c.getString(2), c.getString(3))
            }
        }
        return out
    }
}
