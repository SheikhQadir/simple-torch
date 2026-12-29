package com.example.simpletorch

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {

    private var isTorchOn = false
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList.firstOrNull()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val torchButton = Button(this).apply {
            text = "TORCH ON"
            textSize = 22f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setPadding(80, 50, 80, 50)
        }

        torchButton.setOnClickListener {
            val id = cameraId
            if (id == null) {
                Toast.makeText(this, "Torch nahi mili", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                isTorchOn = !isTorchOn
                cameraManager.setTorchMode(id, isTorchOn)

                if (isTorchOn) {
                    torchButton.text = "TORCH OFF"
                    torchButton.setBackgroundColor(Color.parseColor("#FFB300"))
                    torchButton.setTextColor(Color.BLACK)
                } else {
                    torchButton.text = "TORCH ON"
                    torchButton.setBackgroundColor(Color.parseColor("#333333"))
                    torchButton.setTextColor(Color.WHITE)
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(torchButton)
        setContentView(layout)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isTorchOn) {
            cameraId?.let {
                try {
                    cameraManager.setTorchMode(it, false)
                } catch (_: Exception) {}
            }
        }
    }
}
