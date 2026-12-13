package `in`.kaal.privateassistant

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val chatList = mutableListOf<ChatMsg>()
    private lateinit var adapter: ChatAdapter
    private val client = KaalOpenRouterClient()

    private fun getApiKey(): String {
        val prefs = getSharedPreferences("KAAL", MODE_PRIVATE)
        return prefs.getString("OPENROUTER_KEY", "") ?: ""
    }

    private fun saveApiKey(key: String) {
        val prefs = getSharedPreferences("KAAL", MODE_PRIVATE)
        prefs.edit().putString("OPENROUTER_KEY", key).apply()
    }

    private fun askForKey() {
        val input = EditText(this)
        input.hint = "यहाँ अपनी Key Paste करो भाई"
        AlertDialog.Builder(this)
            .setTitle("KAAL - Key डालो")
            .setMessage("OpenRouter से जो Key कॉपी की है, यहाँ Paste करो। एक बार डालनी है, फिर हमेशा याद रहेगी।")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("SAVE KARO") { _, _ ->
                val key = input.text.toString().trim()
                if (key.isNotEmpty()) {
                    saveApiKey(key)
                    Toast.makeText(this, "Key सेव हो गई भाई, अब काल चलेगा!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Key खाली है भाई, फिर से डालो", Toast.LENGTH_SHORT).show()
                    askForKey()
                }
            }
            .show()
    }

    private val voiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.getOrNull(0)
        if (!text.isNullOrEmpty()) {
            findViewById<EditText>(R.id.inputBox).setText(text)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.chatRecycler)
        val inputBox = findViewById<EditText>(R.id.inputBox)
        val sendBtn = findViewById<ImageButton>(R.id.sendBtn)
        val micBtn = findViewById<ImageButton>(R.id.micBtn)

        adapter = ChatAdapter(chatList)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // अगर Key नहीं है तो माँगो, अगर है तो मत माँगो
        if (getApiKey().isEmpty()) {
            askForKey()
        }

        addMsg("नमस्ते! मैं काल हूँ, बोलो भाई क्या मदद करूँ?", false)

        sendBtn.setOnClickListener {
            val text = inputBox.text.toString().trim()
            if (text.isNotEmpty()) {
                val key = getApiKey()
                if (key.isEmpty()) {
                    Toast.makeText(this, "पहले Key डालो भाई", Toast.LENGTH_SHORT).show()
                    askForKey()
                    return@setOnClickListener
                }
                addMsg(text, true)
                input
