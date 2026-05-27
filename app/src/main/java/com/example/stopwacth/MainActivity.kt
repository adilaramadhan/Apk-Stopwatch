package com.example.stopwacth

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var btnStart: ImageButton
    private lateinit var btnReset: ImageButton
    private lateinit var btnLap: ImageButton
    private lateinit var rvLap: RecyclerView
    private lateinit var circleTimer: CircleTimerView
    private var handler = Handler(Looper.getMainLooper())
    private var startTime = 0L
    private var elapsedTime = 0L
    private var isRunning = false

    private lateinit var lapAdapter: LapAdapter
    private var lapList = ArrayList<String>()

    private val updateTimer = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            val update = elapsedTime + (now - startTime)
            tvTimer.text = formatTime(update)
            circleTimer.progress = (update % 60000) * 360f / 60000f
            handler.postDelayed(this, 5)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        circleTimer = findViewById(R.id.circleTimer)
        tvTimer = findViewById(R.id.tvTimer)
        btnStart = findViewById(R.id.btnStart)
        btnReset = findViewById(R.id.btnReset)
        btnLap = findViewById(R.id.btnLap)
        rvLap = findViewById(R.id.rvLap)
        tvTimer.text = "00:00:00"

        lapAdapter = LapAdapter(lapList)
        rvLap.adapter = lapAdapter
        rvLap.layoutManager = LinearLayoutManager(this)

        // START / PAUSE — PAKAI ICON
        btnStart.setOnClickListener {
            animateButton(btnStart)

            if (isRunning) {
                pauseTimer()
                btnStart.setImageResource(R.drawable.ic_start)
                btnStart.setBackgroundResource(R.drawable.bg_circle_green)
            } else {
                startTimer()
                btnStart.setImageResource(R.drawable.ic_pause)
                btnStart.setBackgroundResource(R.drawable.bg_circle_red)
            }
        }

        // RESET
        btnReset.setOnClickListener {
            animateButton(btnReset)
            resetTimer()
        }

        // LAP
        btnLap.setOnClickListener {
            animateButton(btnLap)
            if (isRunning) {
                lapList.add(formatTime(elapsedTime + (System.currentTimeMillis() - startTime)))
                lapAdapter.notifyItemInserted(lapList.size - 1)
                rvLap.smoothScrollToPosition(lapList.size - 1)
            }
        }
    }

    private fun startTimer() {
        startTime = System.currentTimeMillis()
        handler.post(updateTimer)
        isRunning = true
    }

    private fun pauseTimer() {
        elapsedTime += System.currentTimeMillis() - startTime
        handler.removeCallbacks(updateTimer)
        isRunning = false
    }

    private fun resetTimer() {
        handler.removeCallbacks(updateTimer)
        elapsedTime = 0L

        // format 3 digit karena belum mencapai 1 jam saat reset
        tvTimer.text = "00:00:00"

        btnStart.setImageResource(R.drawable.ic_start)
        btnStart.setBackgroundResource(R.drawable.bg_circle_green)

        circleTimer.progress = 0f
        circleTimer.invalidate()

        lapList.clear()
        lapAdapter.notifyDataSetChanged()

        isRunning = false
    }


    private fun formatTime(ms: Long): String {
        val hours = ms / 3600000
        val minutes = (ms % 3600000) / 60000
        val seconds = (ms % 60000) / 1000
        val frame = ((ms % 1000) * 60) / 1000

        return if (hours == 0L) {
            // sebelum 1 jam → tampil MM:SS:FF
            String.format("%02d:%02d:%02d", minutes, seconds, frame)
        } else {
            // setelah 1 jam → tampil HH:MM:SS:FF
            String.format("%02d:%02d:%02d:%02d", hours, minutes, seconds, frame)
        }
    }

    private fun animateButton(btn: ImageButton) {
        btn.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(100)
            .withEndAction {
                btn.animate().scaleX(1f).scaleY(1f).duration = 100
            }
    }

}


