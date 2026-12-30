package com.example.gymlog

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class PhotosActivity : AppCompatActivity() {
    private lateinit var storage: Storage
    private var index = 0

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            // Keep permission so the photo still opens after restarting the app
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            storage.photos = storage.photos + uri.toString()
            index = storage.photos.lastIndex
            showPhoto()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_photos)
        storage = Storage(this)
        findViewById<Button>(R.id.btnAdd).setOnClickListener { picker.launch(arrayOf("image/*")) }
        findViewById<Button>(R.id.btnPrev).setOnClickListener { move(-1) }
        findViewById<Button>(R.id.btnNext).setOnClickListener { move(1) }
        findViewById<Button>(R.id.btnRemove).setOnClickListener { confirmRemove() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        showPhoto()
    }

    private fun move(step: Int) {
        val size = storage.photos.size
        if (size == 0) return
        index = (index + step + size) % size
        showPhoto()
    }

    private fun confirmRemove() {
        if (storage.photos.isEmpty()) return
        AlertDialog.Builder(this)
            .setMessage("Remove this photo from the app?")
            .setPositiveButton("Remove") { _, _ ->
                storage.photos = storage.photos.filterIndexed { i, _ -> i != index }
                index = 0
                showPhoto()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showPhoto() {
        val photos = storage.photos
        val image = findViewById<ImageView>(R.id.ivPhoto)
        val count = findViewById<TextView>(R.id.tvCount)
        if (photos.isEmpty()) {
            image.setImageResource(R.drawable.ic_app)
            count.text = "No photos yet"
            return
        }
        count.text = "${index + 1} / ${photos.size}"
        try {
            image.setImageURI(Uri.parse(photos[index]))
        } catch (e: SecurityException) {
            image.setImageResource(R.drawable.ic_app)
            showMessage("This photo can no longer be opened")
        }
    }
}
