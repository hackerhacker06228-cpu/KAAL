package `in`.kaal.privateassistant

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailBox = findViewById<EditText>(R.id.emailBox)
        val passBox = findViewById<EditText>(R.id.passBox)
        val loginBtn = findViewById<Button>(R.id.loginBtn)

        loginBtn.setOnClickListener {
            val email = emailBox.text.toString().trim()
            val pass = passBox.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "पहले ईमेल और पासवर्ड डालो भाई", Toast.LENGTH_SHORT).show()
            } else {
                val prefs = getSharedPreferences("KAAL", MODE_PRIVATE)
                prefs.edit().putString("email", email).apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }
}
