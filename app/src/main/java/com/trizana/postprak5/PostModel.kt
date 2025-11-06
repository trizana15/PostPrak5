package com.trizana.postprak5

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// @Parcelize wajib jika Anda menambahkan plugin 'kotlin-parcelize' di Gradle
@Parcelize
data class PostModel(
    // ID untuk Database. autoGenerate = true akan dihandle oleh PostRepository.
    val id: Int = 0,
    val username: String,
    val caption: String,
    val imagePath: String? // Path/URI gambar
) : Parcelable