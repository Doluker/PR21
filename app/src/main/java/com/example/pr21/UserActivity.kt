package com.example.pr21

import android.content.ContentValues
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class UserActivity : AppCompatActivity() {
    private lateinit var nameBox: EditText
    private lateinit var yearBox: EditText
    private lateinit var delButton: Button
    private lateinit var sqlHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase
    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        nameBox = findViewById(R.id.name)
        yearBox = findViewById(R.id.year)
        delButton = findViewById(R.id.deleteButton)

        sqlHelper = DatabaseHelper(this)
        db = sqlHelper.writableDatabase

        userId = intent.getLongExtra("id", 0)

        if (userId > 0) {
            val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE} WHERE ${DatabaseHelper.COLUMN_ID}=?", arrayOf(userId.toString()))
            if (cursor.moveToFirst()) {
                nameBox.setText(cursor.getString(1))
                yearBox.setText(cursor.getInt(2).toString())
            }
            cursor.close()
        } else {
            delButton.visibility = View.GONE
        }
    }

    fun save(view: View) {
        val cv = ContentValues().apply {
            put(DatabaseHelper.COLUMN_NAME, nameBox.text.toString())
            put(DatabaseHelper.COLUMN_YEAR, yearBox.text.toString().toInt())
        }

        if (userId > 0) {
            db.update(DatabaseHelper.TABLE, cv, "${DatabaseHelper.COLUMN_ID}=$userId", null)
        } else {
            db.insert(DatabaseHelper.TABLE, null, cv)
        }
        goHome()
    }

    fun delete(view: View) {
        db.delete(DatabaseHelper.TABLE, "_id = ?", arrayOf(userId.toString()))
        goHome()
    }

    private fun goHome() {
        db.close()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
    }
}