package com.trizana.postprak5

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.trizana.postprak5.databinding.ActivityMainBinding // Pastiin ini bener

class MainActivity : AppCompatActivity(), NewPostDialog.PostDialogListener {

    // --- Variabel (Cukup sekali) ---
    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var postRepository: PostRepository
    private lateinit var storyAdapter: StoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inisialisasi Binding & Repository (CUKUP SEKALI)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        postRepository = PostRepository(context = this)

        // 2. Setup Story List (Pake Binding)
        setupStoryList()

        // 3. Setup Postingan (CUKUP SEKALI)
        setupRecyclerView()
        loadPosts()

        // 4. Fab Listener (Pake Binding)
        binding.fabAddPost.setOnClickListener {
            NewPostDialog.newInstance(null).show(supportFragmentManager, "NEW_POST_DIALOG")
        }
    }

    // --- Fungsi buat nangkep data dari Dialog ---
    // (CUMA SATU BIJI, YANG PAKE TOAST)
    override fun onPostSaved(post: PostModel, isEdit: Boolean) {
        if (isEdit) {
            val rowsAffected = postRepository.updatePost(post)
            if (rowsAffected > 0) {
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Gagal memperbarui post", Toast.LENGTH_SHORT).show()
            }
        } else {
            val id = postRepository.addPost(post)
            if (id > 0) {
                Toast.makeText(this, "Post baru ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Gagal menambahkan post baru", Toast.LENGTH_SHORT).show()
            }
        }
        // INI KUNCINYA
        loadPosts()
    }

    // --- Fungsi buat nyiapin Story ---
    private fun setupStoryList() {
        val storyList = listOf(
            Story("intan_dwi", R.drawable.profile1),
            Story("minda_04", R.drawable.profile2),
            Story("rubi_community", R.drawable.profile3),
            Story("rizka", R.drawable.profile4),
            Story("am", R.drawable.profile5),
            Story("anakmanusia", R.drawable.profile6)
        )
        val storyLayoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.layoutManager = storyLayoutManager
        storyAdapter = StoryAdapter(storyList)
        binding.rvStories.adapter = storyAdapter
    }

    // --- Fungsi buat nyiapin Postingan ---
    private fun setupRecyclerView() {
        postAdapter = PostAdapter(mutableListOf()) { post, _, action ->
            when (action) {
                "EDIT" -> {
                    NewPostDialog.newInstance(post).show(supportFragmentManager, "EDIT_POST_DIALOG")
                }
                "DELETE" -> {
                    deletePost(post)
                }
            }
        }
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = postAdapter
    }

    // --- Fungsi buat muat Postingan ---
    private fun loadPosts() {
        val postsFromDb = postRepository.getAllPosts()
        postAdapter.updatePosts(postsFromDb)
    }

    // --- Fungsi buat hapus Postingan ---
    private fun deletePost(post: PostModel) {
        val rowsAffected = postRepository.deletePost(post.id)
        if (rowsAffected > 0) {
            Toast.makeText(this, "Post ${post.username} dihapus", Toast.LENGTH_SHORT).show()
            loadPosts() // Refresh lagi abis dihapus
        } else {
            Toast.makeText(this, "Gagal menghapus post", Toast.LENGTH_SHORT).show()
        }
    }
}