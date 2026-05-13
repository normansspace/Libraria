package com.libraria.app.library

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.libraria.app.LibrariaApp
import com.libraria.app.R
import com.libraria.app.chat.ChatActivity
import com.libraria.app.data.db.BookEntity
import com.libraria.app.databinding.ActivityLibraryBinding
import com.libraria.app.detail.BookDetailActivity
import com.libraria.app.profile.ProfileActivity
import com.libraria.app.upload.UploadActivity
import kotlinx.coroutines.launch

class LibraryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLibraryBinding
    private lateinit var adapter: BookAdapter

    private val app get() = application as LibrariaApp

    private val viewModel: LibraryViewModel by viewModels {
        LibraryViewModelFactory(app.bookRepository, app.sessionManager)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLibraryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        setupTabs()
        setupFab()
        setupHeader()
        observeViewModel()
    }

    private fun setupHeader() {
        val firstName = app.sessionManager.getName()?.split(" ")?.firstOrNull() ?: "Reader"
        binding.tvGreeting.text = "Welcome back,"
        binding.tvUserName.text = firstName
        binding.btnProfile.text = firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.btnChat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter { book -> openBook(book) }
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(this@LibraryActivity, 2)
            adapter = this@LibraryActivity.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            val query = text.toString()
            viewModel.setSearchQuery(query)
            binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
        }
        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
        }
    }

    private fun setupTabs() {
        binding.chipAll.setOnClickListener  { viewModel.setFilter(LibraryFilter.ALL) }
        binding.chipMine.setOnClickListener { viewModel.setFilter(LibraryFilter.MINE) }
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            startActivity(Intent(this, UploadActivity::class.java))
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.books.collect { books ->
                adapter.submitList(books)
                updateEmptyState(books.isEmpty())
            }
        }
        lifecycleScope.launch {
            viewModel.activeFilter.collect { filter ->
                binding.chipAll.isSelected  = filter == LibraryFilter.ALL
                binding.chipMine.isSelected = filter == LibraryFilter.MINE
            }
        }
    }

    private fun updateEmptyState(empty: Boolean) {
        binding.emptyStateLayout.visibility = if (empty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility     = if (empty) View.GONE   else View.VISIBLE
        binding.tvEmpty.text = if (binding.etSearch.text.isNullOrBlank())
            "No books yet — tap + to upload the first one!"
        else
            "No books match your search"
    }

    private fun openBook(book: BookEntity) {
        val intent = Intent(this, BookDetailActivity::class.java)
        intent.putExtra(BookDetailActivity.EXTRA_BOOK_ID, book.id)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}
