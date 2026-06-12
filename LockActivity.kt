package com.nimbus.link

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LockActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var pinInput1: EditText
    private lateinit var pinInput2: EditText
    private lateinit var lockTitle: TextView
    private lateinit var lockSubtitle: TextView
    private lateinit var lockError: TextView
    private lateinit var lockButton: Button

    private var setupMode = false
    private val resetHandler = Handler(Looper.getMainLooper())
    private val resetRunnable = Runnable { performReset() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        prefs = getSharedPreferences("nimbus_prefs", Context.MODE_PRIVATE)

        pinInput1 = findViewById(R.id.pinInput1)
        pinInput2 = findViewById(R.id.pinInput2)
        lockTitle = findViewById(R.id.lockTitle)
        lockSubtitle = findViewById(R.id.lockSubtitle)
        lockError = findViewById(R.id.lockError)
        lockButton = findViewById(R.id.lockButton)

        val resetHint: TextView = findViewById(R.id.lockResetHint)
        resetHint.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> resetHandler.postDelayed(resetRunnable, 5000)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> resetHandler.removeCallbacks(resetRunnable)
            }
            true
        }

        val storedPin = prefs.getString("pin", null)
        setupMode = storedPin == null
        applyMode()

        lockButton.setOnClickListener { onSubmit(storedPin) }
    }

    private fun applyMode() {
        if (setupMode) {
            lockTitle.text = getString(R.string.lock_set_title)
            lockSubtitle.text = getString(R.string.lock_set_subtitle)
            lockSubtitle.visibility = TextView.VISIBLE
            pinInput2.visibility = EditText.VISIBLE
            lockButton.text = getString(R.string.lock_save)
        } else {
            lockTitle.text = getString(R.string.lock_enter_title)
            lockSubtitle.visibility = TextView.GONE
            pinInput2.visibility = EditText.GONE
            lockButton.text = getString(R.string.lock_continue)
        }
        lockError.visibility = TextView.GONE
    }

    private fun onSubmit(storedPin: String?) {
        val pin1 = pinInput1.text.toString()

        if (setupMode) {
            val pin2 = pinInput2.text.toString()
            if (pin1.length != 4) {
                showError(getString(R.string.lock_mismatch))
                return
            }
            if (pin1 != pin2) {
                showError(getString(R.string.lock_mismatch))
                pinInput1.text.clear()
                pinInput2.text.clear()
                return
            }
            prefs.edit().putString("pin", pin1).apply()
            goToMain()
        } else {
            if (pin1 == storedPin) {
                goToMain()
            } else {
                showError(getString(R.string.lock_wrong))
                pinInput1.text.clear()
            }
        }
    }

    private fun showError(message: String) {
        lockError.text = message
        lockError.visibility = TextView.VISIBLE
    }

    private fun performReset() {
        prefs.edit().remove("pin").apply()
        pinInput1.text.clear()
        pinInput2.text.clear()
        setupMode = true
        applyMode()
        showError(getString(R.string.lock_reset_done))
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
