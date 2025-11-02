package com.example.mycontact
import com.example.mycontact.data.AppDatabase
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mycontact.data.User
import com.example.mycontact.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class loginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: AppDatabase
    private lateinit var prefManager: PrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = PrefManager.getInstance(this)
        db = AppDatabase.get(this)
        if (prefManager.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        with(binding) {
            btnLogin.setOnClickListener {
                val username = editUsername.text.toString().trim()
                val password = editPass.text.toString().trim()

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this@loginActivity, "Mohon isi semua data", Toast.LENGTH_SHORT).show()
                }
                lifecycleScope.launch {
                    var user: User? = null
                    withContext(Dispatchers.IO) {
                        user = db.userDao().loginUser(username, password)
                    }
                    if (user != null) {
                        prefManager.setLoggedIn(true)
                        prefManager.saveUsername(username)
                        Toast.makeText(this@loginActivity, "Login berhasil", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@loginActivity, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@loginActivity, "Username atau password salah", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            txtRegist.setOnClickListener {
                startActivity(Intent(this@loginActivity, RegisterActivity::class.java))
            }
        }
    }
}
