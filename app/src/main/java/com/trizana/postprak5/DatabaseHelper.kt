package com.trizana.postprak5

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SocialFeedDB"
        private const val DATABASE_VERSION = 1

        // Konstanta Tabel
        const val TABLE_POSTS = "posts"
        const val COL_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_CAPTION = "caption"
        const val COL_IMAGE_PATH = "image_path"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val CREATE_POSTS_TABLE = ("CREATE TABLE $TABLE_POSTS ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_USERNAME TEXT,"
                + "$COL_CAPTION TEXT,"
                + "$COL_IMAGE_PATH TEXT)")
        db.execSQL(CREATE_POSTS_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_POSTS")
        onCreate(db)
    }
}