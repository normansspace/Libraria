package com.libraria.app.profile

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.libraria.app.LibrariaApp
import com.libraria.app.R
import com.libraria.app.auth.AuthActivity
import com.libraria.app.data.UserAccount
import com.libraria.app.databinding.ActivityProfileBinding
import com.libraria.app.databinding.DialogAccountSwitcherBinding
import com.libraria.app.databinding.DialogAvatarPickerBinding
import com.libraria.app.databinding.ItemAccountBinding
import com.libraria.app.library.LibraryActivity
import kotlinx.coroutines.launch
import java.io.File

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val app get() = application as LibrariaApp

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { uploadProfilePhoto(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSignOut.setOnClickListener { signOut() }
        binding.btnSwitchAccount.setOnClickListener { showAccountSwitcherDialog() }
        binding.btnProfilePhoto.setOnClickListener { showAvatarPickerDialog() }

        loadProfile()
    }

    private fun showAccountSwitcherDialog() {
        val dialogBinding = DialogAccountSwitcherBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        val accounts = app.sessionManager.getSavedAccounts()
        val currentEmail = app.sessionManager.getEmail()

        dialogBinding.rvAccounts.layoutManager = LinearLayoutManager(this)
        dialogBinding.rvAccounts.adapter = AccountAdapter(accounts, currentEmail) { selectedAccount ->
            if (selectedAccount.email != currentEmail) {
                app.sessionManager.switchAccount(selectedAccount.email)
                restartApp()
            }
            dialog.dismiss()
        }

        dialogBinding.btnAddAccount.setOnClickListener {
            app.sessionManager.clearSession() // Clear current but keep others in list
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun restartApp() {
        val intent = Intent(this, LibraryActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private class AccountAdapter(
        private val accounts: List<UserAccount>,
        private val currentEmail: String?,
        private val onAccountSelected: (UserAccount) -> Unit
    ) : RecyclerView.Adapter<AccountAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemAccountBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemAccountBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val account = accounts[position]
            holder.binding.tvAccountName.text = account.name
            holder.binding.tvAccountEmail.text = account.email
            holder.binding.tvAccountAvatar.text = account.name.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
            holder.binding.tvCurrentIndicator.visibility = if (account.email == currentEmail) View.VISIBLE else View.GONE
            
            holder.binding.root.setOnClickListener { onAccountSelected(account) }
        }

        override fun getItemCount() = accounts.size
    }

    private fun showAvatarPickerDialog() {
        val dialogBinding = DialogAvatarPickerBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        val avatarMap = mapOf(
            dialogBinding.av1 to "av_1",
            dialogBinding.av2 to "av_2",
            dialogBinding.av3 to "av_3",
            dialogBinding.av4 to "av_4"
        )

        avatarMap.forEach { (view, resName) ->
            view.setOnClickListener {
                selectAvatar(resName)
                dialog.dismiss()
            }
        }

        dialogBinding.btnUploadCustom.setOnClickListener {
            pickImageLauncher.launch("image/*")
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun selectAvatar(resName: String) {
        val email = app.sessionManager.getEmail() ?: return
        lifecycleScope.launch {
            try {
                val path = app.userRepository.saveAvatarResource(email, resName)
                displayPhoto(path)
                Toast.makeText(this@ProfileActivity, "Avatar updated", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadProfilePhoto(uri: android.net.Uri) {
        val email = app.sessionManager.getEmail() ?: return
        lifecycleScope.launch {
            try {
                val path = app.userRepository.saveProfilePhoto(email, uri)
                displayPhoto(path)
                Toast.makeText(this@ProfileActivity, "Photo updated", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Failed to upload: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadProfile() {
        val email = app.sessionManager.getEmail() ?: return
        val name  = app.sessionManager.getName()  ?: "User"

        binding.tvName.text  = name
        binding.tvEmail.text = email
        binding.tvAvatar.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "U"

        lifecycleScope.launch {
            val photoPath = app.userRepository.getProfilePhotoPath(email)
            if (photoPath != null) {
                displayPhoto(photoPath)
            }

            val myUploads   = app.bookRepository.countByUploader(email)
            val totalBooks  = app.bookRepository.countAll()
            binding.tvMyUploads.text  = myUploads.toString()
            binding.tvTotalBooks.text = totalBooks.toString()
        }
    }

    private fun displayPhoto(path: String) {
        if (path.startsWith("res:")) {
            val resName = path.substringAfter("res:")
            val resId = resources.getIdentifier(resName, "drawable", packageName)
            if (resId != 0) {
                binding.ivProfilePhoto.setImageResource(resId)
                binding.ivProfilePhoto.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                binding.ivProfilePhoto.setPadding(32, 32, 32, 32) // More padding for icons in portrait
                binding.tvAvatar.visibility = android.view.View.GONE
                // If it was a file before, delete it to stay consistent
                val email = app.sessionManager.getEmail() ?: return
                File(filesDir, "avatars/${email.replace(".", ",").replace("@", "-")}_avatar.jpg").delete()
            }
        } else {
            val bitmap = BitmapFactory.decodeFile(path)
            if (bitmap != null) {
                binding.ivProfilePhoto.setImageBitmap(bitmap)
                binding.ivProfilePhoto.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                binding.ivProfilePhoto.setPadding(0, 0, 0, 0)
                binding.tvAvatar.visibility = android.view.View.GONE
            }
        }
    }

    private fun signOut() {
        val email = app.sessionManager.getEmail()
        if (email != null) {
            app.sessionManager.removeAccount(email)
        }
        val intent = Intent(this, AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun switchAccount() {
        // This is handled by showAccountSwitcherDialog now
    }
}

