package com.trizana.postprak5

// PostRepository.kt
import android.content.ContentValues
import android.content.Context

class PostRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // CREATE
    fun addPost(post: PostModel): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_USERNAME, post.username)
            put(DatabaseHelper.COL_CAPTION, post.caption)
            put(DatabaseHelper.COL_IMAGE_PATH, post.imagePath)
        }
        val result = db.insert(DatabaseHelper.TABLE_POSTS, null, values)
        db.close()
        return result
    }

    // READ ALL
    fun getAllPosts(): List<PostModel> {
        val postList = mutableListOf<PostModel>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_POSTS} ORDER BY ${DatabaseHelper.COL_ID} DESC", null)

        with(cursor) {
            while (moveToNext()) {
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.COL_ID))
                val username = getString(getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME))
                val caption = getString(getColumnIndexOrThrow(DatabaseHelper.COL_CAPTION))
                val imagePath = getString(getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE_PATH))
                postList.add(PostModel(id, username, caption, imagePath))
            }
        }
        cursor.close()
        db.close()
        return postList
    }

    // UPDATE
    fun updatePost(post: PostModel): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_USERNAME, post.username)
            put(DatabaseHelper.COL_CAPTION, post.caption)
            put(DatabaseHelper.COL_IMAGE_PATH, post.imagePath)
        }
        val rowsAffected = db.update(
            DatabaseHelper.TABLE_POSTS,
            values,
            "${DatabaseHelper.COL_ID} = ?",
            arrayOf(post.id.toString())
        )
        db.close()
        return rowsAffected
    }

    // DELETE
    fun deletePost(postId: Int): Int {
        val db = dbHelper.writableDatabase
        val rowsAffected = db.delete(
            DatabaseHelper.TABLE_POSTS,
            "${DatabaseHelper.COL_ID} = ?",
            arrayOf(postId.toString())
        )
        db.close()
        return rowsAffected
    }
}