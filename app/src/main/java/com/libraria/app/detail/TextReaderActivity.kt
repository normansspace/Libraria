package com.libraria.app.detail

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.libraria.app.databinding.ActivityTextReaderBinding
import java.io.File

class TextReaderActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
        const val EXTRA_TITLE     = "extra_title"
    }

    private lateinit var binding: ActivityTextReaderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTextReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val filePath = intent.getStringExtra(EXTRA_FILE_PATH)
        val title    = intent.getStringExtra(EXTRA_TITLE) ?: "Book"

        binding.tvTitle.text = title
        binding.btnBack.setOnClickListener { finish() }

        if (filePath != null) {
            try {
                val text = File(filePath).readText(Charsets.UTF_8)
                binding.tvContent.text = text
                binding.progressBar.visibility = View.GONE
            } catch (e: Exception) {
                binding.tvContent.text = "Could not load file: ${e.localizedMessage}"
                binding.progressBar.visibility = View.GONE
            }
        } else {
            binding.tvContent.text = "File not found."
            binding.progressBar.visibility = View.GONE
        }
    }
}
