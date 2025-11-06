package com.trizana.postprak5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment

class NewPostDialog : DialogFragment() {

    // Interface untuk komunikasi dengan Activity (FIX BARIS MERAH DI MAINACTIVITY)
    interface PostDialogListener {
        fun onPostSaved(post: PostModel, isEdit: Boolean)
    }

    private var postToEdit: PostModel? = null
    private var selectedImageUri: Uri? = null // Untuk menyimpan URI gambar yang dipilih

    // View components
    private lateinit var etUsername: EditText
    private lateinit var etCaption: EditText
    private lateinit var tvDialogTitle: TextView
    private lateinit var btnSave: Button
    private lateinit var btnAddImage: Button
    private lateinit var ivSelectedImagePreview: ImageView

    companion object {
        private const val ARG_POST = "post_model"
        private const val PICK_IMAGE_REQUEST_CODE = 1001

        fun newInstance(post: PostModel?): NewPostDialog {
            val fragment = NewPostDialog()
            val args = Bundle()
            args.putParcelable(ARG_POST, post)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Menggunakan layout dialog_new_post.xml
        return inflater.inflate(R.layout.dialog_new_post, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi View dari dialog_new_post.xml
        tvDialogTitle = view.findViewById(R.id.tv_dialog_title)
        etUsername = view.findViewById(R.id.et_username)
        etCaption = view.findViewById(R.id.et_caption)
        btnSave = view.findViewById(R.id.btn_save_post)
        btnAddImage = view.findViewById(R.id.btn_add_image)
        ivSelectedImagePreview = view.findViewById(R.id.iv_selected_image_preview)

        // Ambil data post jika ada (Mode Edit)
        postToEdit = arguments?.getParcelable(ARG_POST)
        val isEditMode = postToEdit != null

        if (isEditMode && postToEdit != null) {
            // Mode EDIT: Isi data lama
            tvDialogTitle.text = "Edit Post"
            etUsername.setText(postToEdit!!.username)
            etCaption.setText(postToEdit!!.caption)
            // Tampilkan gambar lama jika ada
            postToEdit!!.imagePath?.let { path ->
                selectedImageUri = Uri.parse(path)
                ivSelectedImagePreview.setImageURI(selectedImageUri)
                ivSelectedImagePreview.visibility = View.VISIBLE
            }
        } else {
            // Mode ADD
            tvDialogTitle.text = "Tambah Post Baru"
        }

        // Handle Pilih Gambar
        btnAddImage.setOnClickListener {
            openImageChooser()
        }

        btnSave.setOnClickListener {
            handleSave(isEditMode)
        }
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.let { window ->
            // Ngambil ukuran layar
            val displayMetrics = resources.displayMetrics

            // Set lebar jadi 90% (biar gak mentok)
            val width = (displayMetrics.widthPixels * 0.98).toInt()

            // Terapin
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun openImageChooser() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.data
            // Memberikan persistent permission untuk membaca URI
            selectedImageUri?.let { uri ->
                activity?.contentResolver?.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                ivSelectedImagePreview.setImageURI(uri)
                ivSelectedImagePreview.visibility = View.VISIBLE
            }
        }
    }

    private fun handleSave(isEditMode: Boolean) {
        val username = etUsername.text.toString().trim()
        val caption = etCaption.text.toString().trim()
        val imagePath = selectedImageUri?.toString()

        if (username.isBlank() || caption.isBlank()) {
            Toast.makeText(context, "Isi semua kolom dan pilih gambar dulu", Toast.LENGTH_SHORT).show()
            return
        }

        val postResult = if (isEditMode && postToEdit != null) {
            // Update objek yang ada (mempertahankan ID)
            postToEdit!!.copy(username = username, caption = caption, imagePath = imagePath)
        } else {
            // Buat objek baru (ID akan 0, autoIncrement oleh DB)
            PostModel(username = username, caption = caption, imagePath = imagePath)
        }

        // Kirim data ke MainActivity melalui Listener
        (activity as? PostDialogListener)?.onPostSaved(postResult, isEditMode)
        dismiss()
    }
}