package com.libraria.app.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.libraria.app.data.db.BookEntity
import com.libraria.app.databinding.ItemBookBinding

class BookAdapter(
    private val onClick: (BookEntity) -> Unit
) : ListAdapter<BookEntity, BookAdapter.BookViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: BookEntity) {
            binding.tvTitle.text  = book.title
            binding.tvAuthor.text = book.author.ifBlank { "Unknown author" }
            binding.tvUploader.text = book.uploaderName
            binding.tvFormat.text = book.fileName.substringAfterLast('.', "").uppercase()
            binding.bookCoverView.setBook(book.title, book.author)
            binding.root.setOnClickListener { onClick(book) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<BookEntity>() {
            override fun areItemsTheSame(old: BookEntity, new: BookEntity) = old.id == new.id
            override fun areContentsTheSame(old: BookEntity, new: BookEntity) = old == new
        }
    }
}
