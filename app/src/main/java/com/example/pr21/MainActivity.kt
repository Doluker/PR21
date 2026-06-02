package com.example.pr21

import android.content.Intent
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ListView
import android.widget.SimpleCursorAdapter
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var userList: ListView
    private lateinit var sqlHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase
    private var userCursor: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        userList = findViewById(R.id.userList)
        sqlHelper = DatabaseHelper(this)

        userList.onItemClickListener = AdapterView.OnItemClickListener { _, _, _, id ->
            val intent = Intent(applicationContext, UserActivity::class.java)
            intent.putExtra("id", id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        db = sqlHelper.readableDatabase
        userCursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE}", null)

        val headers = arrayOf(DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_YEAR)
        val userAdapter = SimpleCursorAdapter(this, android.R.layout.two_line_list_item,
            userCursor, headers, intArrayOf(android.R.id.text1, android.R.id.text2), 0)
        userList.adapter = userAdapter
    }

    fun addUser(view: View) {
        val intent = Intent(this, UserActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        db.close()
        userCursor?.close()
    }
}