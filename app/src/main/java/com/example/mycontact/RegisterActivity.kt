package com.example.mycontact
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mycontact.data.AppDatabase
import com.example.mycontact.databinding.ActivityRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.mycontact.data.User

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: AppDatabase
    private lateinit var prefManager: PrefManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefManager = PrefManager.getInstance(this)
        db = AppDatabase.get(this)
        with(binding) {
            btnRegist.setOnClickListener {
                val username = inputUsername.text.toString()
                val password = inputPassword.text.toString()
                val confirmPassword = inputPasswordCnfrm.text.toString()
                if (username.isEmpty() || password.isEmpty() ||

                    confirmPassword.isEmpty()) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Mohon isi semua data",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (password != confirmPassword) {
                    Toast.makeText(
                        this@RegisterActivity, "Password tidak sama",

                        Toast.LENGTH_SHORT
                    )

                        .show()
                }
                else {

                    val newUser = User(username = username, password = password)

                    lifecycleScope.launch(Dispatchers.Main) {
                        var userExists = 0 // Siapkan variabel

                        withContext(Dispatchers.IO) {
                            userExists = db.userDao().checkUserExists(username)
                        }

                        if (userExists > 0) {
                            Toast.makeText(this@RegisterActivity, "Username sudah terdaftar", Toast.LENGTH_SHORT).show()

                        } else {

                            withContext(Dispatchers.IO) {
                                db.userDao().registerUser(newUser)
                            }
                            prefManager.setLoggedIn(true)
                            prefManager.saveUsername(username)

                            Toast.makeText(this@RegisterActivity, "Registrasi berhasil", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                            finish()
                        }
                    }
                }
            }

            txtLogin.setOnClickListener {
                startActivity(
                    Intent(
                        this@RegisterActivity,

                        loginActivity::class.java
                    )
                )

            }
        }
    }
    private fun checkLoginStatus() {
        val isLoggedIn = prefManager.isLoggedIn()
        if (isLoggedIn) {
            Toast.makeText(this@RegisterActivity, "Registrasi berhasil",

                Toast.LENGTH_SHORT).show()

            startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this@RegisterActivity, "Registrasi gagal",

                Toast.LENGTH_SHORT).show()
        }
    }
}