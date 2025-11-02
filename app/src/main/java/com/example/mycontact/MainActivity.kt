package com.example.mycontact

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycontact.data.Contact
import com.example.mycontact.data.ContactDao
import com.example.mycontact.data.AppDatabase
import com.example.mycontact.databinding.ActivityMainBinding
import com.example.mycontact.databinding.FormContactBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.getValue

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var contactViewAdapter: ContactViewAdapter
    private val contactDao: ContactDao by lazy { AppDatabase.get(this).contactDao() }

    private lateinit var prefManager: PrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = PrefManager.getInstance(this)
        checkLoginStatus()

        binding.txtUsername.text = prefManager.getUsername()

        contactViewAdapter = ContactViewAdapter(
            onEdit = { showEditDialog(it) },
            onDelete = { showConfirmDelete(it) }
        )

        with(binding) {
            rvContact.apply {
                adapter = contactViewAdapter
                layoutManager = LinearLayoutManager(this@MainActivity)
            }

            btnAdd.setOnClickListener {
                showAddDialog()
            }

            imgProfile.setOnClickListener {
                startActivity(Intent(this@MainActivity, ProfileActivity::class.java))
            }
        }
    }

    private fun checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            startActivity(Intent(this, loginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }
    private fun refreshList() {
        lifecycleScope.launch {
            val username = prefManager.getUsername()
            val items = withContext(Dispatchers.IO) {
                contactDao.getAll(username)
            }
            contactViewAdapter.setItems(items)
        }
    }
    private fun showAddDialog() {
        val formBinding = FormContactBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Tambah Kontak")
        builder.setView(formBinding.root)

        builder.setPositiveButton("Simpan") { dialog, _ ->
            val name = formBinding.edtName.text.toString().trim()
            val phone = formBinding.edtPhone.text.toString().trim()
            val email = formBinding.edtMail.text.toString().trim()

            if (name.isNotEmpty() && phone.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    contactDao.insert(
                        Contact(
                            name = name,
                            phone = phone,
                            email = email,
                            owner = prefManager.getUsername()
                        )
                    )

                    withContext(Dispatchers.Main) { refreshList() }
                }
            } else {
                Toast.makeText(
                    this,
                    "Nama, nomor telepon, dan email harus diisi",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        builder.setNeutralButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }
    private fun showEditDialog(contact: Contact) {
        val formBinding = FormContactBinding.inflate(layoutInflater)
        formBinding.edtName.setText(contact.name)
        formBinding.edtPhone.setText(contact.phone)
        formBinding.edtMail.setText(contact.email)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Edit Kontak")
        builder.setView(formBinding.root)

        builder.setPositiveButton("Simpan") { dialog, _ ->
            val name = formBinding.edtName.text.toString().trim()
            val phone = formBinding.edtPhone.text.toString().trim()
            val email = formBinding.edtMail.text.toString().trim()

            if (name.isNotEmpty() && phone.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    contactDao.update(contact.copy(name = name, phone = phone, email = email))
                    withContext(Dispatchers.Main) { refreshList() }
                }
            } else {
                Toast.makeText(
                    this,
                    "Nama, nomor telepon, dan email harus diisi",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        builder.setNeutralButton("Batal") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }

    private fun showConfirmDelete(contact: Contact) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Hapus ${contact.name}?")
        builder.setMessage("Kontak ini akan dihapus dari daftar.")

        builder.setPositiveButton("Hapus") { dialog, _ ->
            lifecycleScope.launch(Dispatchers.IO) {
                contactDao.delete(contact)
                withContext(Dispatchers.Main) { refreshList() }
            }
            dialog.dismiss()
        }
        builder.setNeutralButton("Batal") { dialog, _ -> dialog.dismiss() }

        builder.create().show()
    }
}
