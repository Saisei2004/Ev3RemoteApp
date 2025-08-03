package com.example.ev3remoteapp

import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val serverUrl = "http://172.18.28.64:5000"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 画面が暗くならないようにする
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)

        val beepButton = findViewById<Button>(R.id.beep_button)
        val motorButton = findViewById<Button>(R.id.motor_button)
        val forwardButton = findViewById<Button>(R.id.forward_button)
        val backwardButton = findViewById<Button>(R.id.backward_button)
        val leftButton = findViewById<Button>(R.id.left_button)
        val rightButton = findViewById<Button>(R.id.right_button)
        val hammerButton = findViewById<Button>(R.id.hammer_button)

        setupTouch(beepButton, "/beep/start", "/beep/stop")
        setupTouch(motorButton, "/motor/start", "/motor/stop")
        setupTouch(forwardButton, "/forward", "/stop")
        setupTouch(backwardButton, "/backward", "/stop")
        setupTouch(leftButton, "/left", "/stop")
        setupTouch(rightButton, "/right", "/stop")
        setupTouch(hammerButton, "/hammer/start", "/hammer/stop")
    }

    private fun setupTouch(button: Button, startEndpoint: String, stopEndpoint: String) {
        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    sendRequest(startEndpoint)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    sendRequest(stopEndpoint)
                    true
                }
                else -> false
            }
        }
    }

    private fun sendRequest(endpoint: String) {
        thread {
            try {
                val url = URL("$serverUrl$endpoint")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 1000
                conn.readTimeout = 1000
                conn.connect()
                conn.inputStream.close()
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
