package com.a3.cobrosporvoz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Payment(val id: Long, val date: Long, val sender: String, val amount: String, val raw: String)

class PaymentStore(context: Context) : SQLiteOpenHelper(context, "a3_payments.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, date INTEGER, sender TEXT, amount TEXT, raw TEXT UNIQUE)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun add(sender: String, amount: String, raw: String): Boolean {
        val values = ContentValues().apply {
            put("date", System.currentTimeMillis())
            put("sender", sender)
            put("amount", amount)
            put("raw", raw)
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
            "SELECT id,date,sender,amount,raw FROM payments ORDER BY date DESC LIMIT 100",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out += Payment(c.getLong(0), c.getLong(1), c.getString(2), c.getString(3), c.getString(4))
            }
        }
        return out
    }
}
