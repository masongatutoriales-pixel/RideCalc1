package com.ridecalc.app

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CalculatorOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private val repository by lazy { RideCalcRepository(this) }
    private var initialX = 0f
    private var initialY = 0f
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createOverlayView()
        lifecycleScope.launch(Dispatchers.IO) {
            repository.loadSettings()
        }
    }

    private fun createOverlayView() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 50
        params.y = 200

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_calculator, null)
        overlayView?.let { view ->
            setupOverlayView(view)
            windowManager.addView(view, params)
        }
    }

    private fun setupOverlayView(view: View) {
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x.toFloat()
                    initialY = params.y.toFloat()
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (initialX + event.rawX - initialTouchX).toInt()
                    params.y = (initialY + event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }

        view.findViewById<View>(R.id.btnClose).setOnClickListener {
            stopSelf()
        }
        view.findViewById<View>(R.id.btnCalculate).setOnClickListener {
            calculateAndShow(view)
        }
        view.findViewById<View>(R.id.btnClear).setOnClickListener {
            view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAmount).text?.clear()
            view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etKm).text?.clear()
            view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMinutes).text?.clear()
            view.findViewById<View>(R.id.tvResult).visibility = View.GONE
        }
    }

    private fun calculateAndShow(view: View) {
        val amount = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAmount).text.toString().toFloatOrNull()
        val km = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etKm).text.toString().toFloatOrNull()
        val minutes = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMinutes).text.toString().toFloatOrNull()

        if (amount == null || km == null || minutes == null) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val result = repository.calculate(amount, km, minutes)
        val resultView = view.findViewById<View>(R.id.tvResult)
        val color = if (result.isProfitable) 0xFF4CAF50 else 0xFFF44336
        val icon = if (result.isProfitable) "✅ " else "❌ "
        resultView.setBackgroundColor(if (result.isProfitable) 0x224CAF50 else 0x22F44336)
        (resultView as android.widget.TextView).text = "${icon}TÓMALO\nRD\$${result.netEarnings.toInt()} netos\nRD\$${result.earningsPerHour.toInt()}/hr · RD\$${result.earningsPerKm.toInt()}/km"
        (resultView as android.widget.TextView).setTextColor(color)
        resultView.visibility = View.VISIBLE
    }

    private val params: WindowManager.LayoutParams
        get() = overlayView?.layoutParams as WindowManager.LayoutParams

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let { windowManager.removeView(it) }
    }

    override fun onBindIntent(intent: Intent): IBinder? = null
}