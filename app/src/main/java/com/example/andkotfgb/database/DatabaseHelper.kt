package com.example.andkotfgb.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.andkotfgb.model.Deposit
import com.example.andkotfgb.model.User

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "deposit.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                username TEXT,
                password TEXT,
                role TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE deposits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                month INTEGER,
                year INTEGER,
                amount REAL,
                status TEXT
            )
        """)

        // 🔹 Default Users (FGB)
        db.execSQL("""
INSERT INTO users (name, username, password, role) VALUES
('Md. Sakhaoat Hossain', 'sakhaoat', '1234', 'member'),
('S.M. Zakir Hossain Selim', 'zakir', '1234', 'member'),
('Kazi Abu Sayeed', 'abu', '1234', 'member'),
('Dr. Md. Abdul Ahad', 'ahad', '1234', 'member'),
('Adv Alauddin Sohel', 'sohel', '1234', 'member'),
('Md. Tajnur Islam', 'tajnur', '1234', 'member'),
('Md. Ashraful Islam', 'ashraful1', '1234', 'member'),
('Md. Aminul Islam', 'aminul', '1234', 'member'),
('AKM Nazmul Hossain Nazim', 'nazim', '1234', 'member'),
('Md. Abdul Mannaf', 'mannaf', '1234', 'member'),
('Md. Sultan Mahmud', 'sultan', '1234', 'member'),
('Md. Sayed Rumman', 'rumman', '1234', 'member'),
('Md. Ashraful Islam Ripon', 'ripon', '1234', 'member'),
('Md. Masum Billah', 'masum', '1234', 'member'),
('Md. Younus', 'younus', '1234', 'member'),

-- 🔹 ADMIN
('Masbahul Islam Kabir', 'admin', 'admin123', 'admin')
""")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS users")
        db?.execSQL("DROP TABLE IF EXISTS deposits")
        onCreate(db!!)
    }

    fun login(username: String, password: String): Pair<String?, Int?> {
        val cursor = readableDatabase.rawQuery(
            "SELECT role, id FROM users WHERE username=? AND password=?",
            arrayOf(username, password)
        )
        return if (cursor.moveToFirst()) {
            Pair(cursor.getString(0), cursor.getInt(1))
        } else {
            Pair(null, null)
        }
    }

    // 🔹 Admin: get ALL deposits
    fun getAllDeposits(): List<Deposit> {

        val list = mutableListOf<Deposit>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, user_id, month, year, amount, status FROM deposits",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Deposit(
                        id = cursor.getInt(0),
                        userId = cursor.getInt(1),
                        month = cursor.getInt(2),
                        year = cursor.getInt(3),
                        amount = cursor.getDouble(4),
                        status = cursor.getString(5)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    // 🔹 Member: get own deposits
    fun getDeposits(userId: Int): List<Deposit> {

        val list = mutableListOf<Deposit>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT id, user_id, month, year, amount, status
            FROM deposits
            WHERE user_id = ?
            ORDER BY year DESC, month DESC
            """,
            arrayOf(userId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Deposit(
                        id = cursor.getInt(0),
                        userId = cursor.getInt(1),
                        month = cursor.getInt(2),
                        year = cursor.getInt(3),
                        amount = cursor.getDouble(4),
                        status = cursor.getString(5)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    // Get all members including admin (for Admin Dashboard)
    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, name, username, role FROM users ORDER BY role DESC, name ASC",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    User(
                        id = cursor.getInt(0),
                        name = cursor.getString(1),
                        username = cursor.getString(2),
                        role = cursor.getString(3)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }


    // Insert a deposit
    fun insertDeposit(userId: Int, month: Int, year: Int, amount: Double, status: String) {
        val cv = ContentValues()
        cv.put("user_id", userId)
        cv.put("month", month)
        cv.put("year", year)
        cv.put("amount", amount)
        cv.put("status", status)
        writableDatabase.insert("deposits", null, cv)
    }

    // Get deposits for PDF by month & year
    fun getDepositsByMonthYear(month: Int, year: Int): List<Deposit> {
        val list = mutableListOf<Deposit>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, user_id, month, year, amount, status FROM deposits WHERE month=? AND year=?",
            arrayOf(month.toString(), year.toString())
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Deposit(
                        id = cursor.getInt(0),
                        userId = cursor.getInt(1),
                        month = cursor.getInt(2),
                        year = cursor.getInt(3),
                        amount = cursor.getDouble(4),
                        status = cursor.getString(5)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Get user by ID
    fun getUserById(id: Int): User? {
        val cursor = readableDatabase.rawQuery(
            "SELECT id, name, username, role FROM users WHERE id=?",
            arrayOf(id.toString())
        )
        val user = if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(0),
                name = cursor.getString(1),
                username = cursor.getString(2),
                role = cursor.getString(3)
            )
        } else null
        cursor.close()
        return user
    }
}
