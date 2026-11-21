package com.pauline24.LockIn

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.pauline24.LockIn.databinding.ActivityTimerBinding
import java.util.concurrent.TimeUnit

class TimerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimerBinding
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startCountdown()

        binding.btnEmergencyUnlock.setOnClickListener {
            showEmergencyUnlockDialog()
        }
    }

    private fun startCountdown() {
        val prefs = getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE)
        val duration = prefs.getLong("duration", 0L)
        val startTime = prefs.getLong("startTime", System.currentTimeMillis())
        val endTime = startTime + duration
        val remaining = (endTime - System.currentTimeMillis()).coerceAtLeast(0L)

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remaining, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                binding.tvCountdown.text = formatTime(millisUntilFinished)
            }

            override fun onFinish() {
                binding.tvCountdown.text = formatTime(0L)
                finish()
            }
        }.start()
    }

    private fun formatTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun showEmergencyUnlockDialog() {
        AlertDialog.Builder(this)
            .setTitle("Request Temporary Bypass")
            .setMessage(
                "This grants a strict 15-30 minute grace period. Blocks will resume automatically " +
                        "once it ends. Continue?"
            )
            .setPositiveButton("Request Bypass") { dialog, _ ->
                // TODO: implement real bypass/grace-period logic
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}