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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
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
        input.hint = "Yaha apni Key Paste karo bhai"
        AlertDialog.Builder(this)
            .setTitle("KAAL - Key Daalo")
            .setMessage("OpenRouter se jo Key copy ki hai, yaha Paste karo.")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("SAVE KARO") { _, _ ->
                val key = input.text.toString().trim()
                if (key.isNotEmpty()) {
                    saveApiKey(key)
                    Toast.makeText(this, "Key save ho gayi bhai!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Key khali hai bhai", Toast.LENGTH_SHORT).show()
                    askForKey()
                }
            }
            .show()
    }

    private fun addMsg(text: String, isUser: Boolean) {
        chatList.add(ChatMsg(text, isUser))
        adapter.notifyItemInserted(chatList.size - 1)
        findViewById<RecyclerView>(R.id.chatRecycler).scrollToPosition(chatList.size - 1)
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

        if (getApiKey().isEmpty()) {
            askForKey()
        }

        addMsg("Namaste! Main KAAL hoon, bolo bhai kya madad karu?", false)

        sendBtn.setOnClickListener {
            val text = inputBox.text.toString().trim()
            if (text.isNotEmpty()) {
                val key = getApiKey()
                if (key.isEmpty()) {
                    Toast.makeText(this, "Pehle Key daalo bhai", Toast.LENGTH_SHORT).show()
                    askForKey()
                    return@setOnClickListener
                }
                addMsg(text, true)
                inputBox.setText("")
                lifecycleScope.launch {
                    val reply = client.ask(key, text)
                    addMsg(reply, false)
                }
            }
        }

        micBtn.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo bhai...")
            try {
                voiceLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Voice nahi chala bhai", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
