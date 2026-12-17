
package br.com.motoboy.entregas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DeliveryDb(context: Context) :
    SQLiteOpenHelper(context, "motoboy_entregas.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE deliveries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_number TEXT NOT NULL,
                source TEXT NOT NULL,
                tracker TEXT NOT NULL,
                address TEXT NOT NULL,
                amount REAL NOT NULL,
                has_drink INTEGER NOT NULL,
                done INTEGER NOT NULL DEFAULT 0,
                position INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Sem alterações de estrutura nesta versão.
    }

    fun add(
        orderNumber: String,
        source: String,
        tracker: String,
        address: String,
        amount: Double,
        hasDrink: Boolean
    ): Long {
        val values = ContentValues().apply {
            put("order_number", orderNumber)
            put("source", source)
            put("tracker", tracker)
            put("address", address)
            put("amount", amount)
            put("has_drink", if (hasDrink) 1 else 0)
            put("done", 0)
            put(
                "position",
                readableDatabase.rawQuery(
                    "SELECT COUNT(*) FROM deliveries WHERE done = 0",
                    null
                ).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
            )
        }

        return writableDatabase.insert("deliveries", null, values)
    }

    fun all(finished: Boolean): List<Delivery> {
        val result = mutableListOf<Delivery>()

        readableDatabase.query(
            "deliveries",
            arrayOf(
                "id", "order_number", "source", "tracker",
                "address", "amount", "has_drink", "done"
            ),
            "done = ?",
            arrayOf(if (finished) "1" else "0"),
            null,
            null,
            "position ASC, id DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Delivery(
                        id = cursor.getLong(0),
                        orderNumber = cursor.getString(1),
                        source = cursor.getString(2),
                        tracker = cursor.getString(3),
                        address = cursor.getString(4),
                        amount = cursor.getDouble(5),
                        hasDrink = cursor.getInt(6) == 1,
                        done = cursor.getInt(7) == 1
                    )
                )
            }
        }

        return result
    }

    fun finish(id: Long) {
        val values = ContentValues().apply {
            put("done", 1)
        }
        writableDatabase.update(
            "deliveries",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }
    fun update(
    id: Long,
    orderNumber: String,
    source: String,
    tracker: String,
    address: String,
    amount: Double,
    hasDrink: Boolean
): Boolean {
    val values = ContentValues().apply {
        put("order_number", orderNumber)
        put("source", source)
        put("tracker", tracker)
        put("address", address)
        put("amount", amount)
        put("has_drink", if (hasDrink) 1 else 0)
    }

    return writableDatabase.update(
        "deliveries",
        values,
        "id = ?",
        arrayOf(id.toString())
    ) > 0
}
}
