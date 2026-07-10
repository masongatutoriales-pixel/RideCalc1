package com.ridecalc.app.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.ridecalc.app.R
import com.ridecalc.app.RideCalcApplication
import com.ridecalc.app.RideCalcRepository
import kotlinx.coroutines.launch

class CalculatorOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private val repository by lazy { RideCalcRepository(RideCalcApplication.instance) }

    override fun onCreate() {
        super.onCreate()
        createOverlay()
    }

    private fun createOverlay() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.overlay_calculator, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.END
        params.x = 16
        params.y = 100

        windowManager?.addView(overlayView, params)

        setupOverlayViews()
        setupTouchListener()
    }

    private fun setupOverlayViews() {
        overlayView?.findViewById<TextView>(R.id.tvMinPerKm)?.text = "Mín/km: RD\$${repository.minPerKm.value.toInt()}"
        overlayView?.findViewById<TextView>(R.id.tvCostPerKm)?.text = "Costo: RD\$${repository.costPerKm.value.toInt()}/km"

        val btnCalculate = overlayView?.findViewById<Button>(R.id.btnCalculate)
        val btnClear = overlayView?.findViewById<Button>(R.id.btnClear)
        val tvResult = overlayView?.findViewById<TextView>(R.id.tvOverlayResult)
        val etAmount = overlayView?.findViewById<EditText>(R.id.etOverlayAmount)
        val etKm = overlayView?.findViewById<EditText>(R.id.etOverlayKm)
        val etMinutes = overlayView?.findViewById<EditText>(R.id.etOverlayMinutes)

        btnCalculate?.setOnClickListener {
            val amount = etAmount?.text.toString().toFloatOrNull()
            val km = etKm?.text.toString().toFloatOrNull()
            val minutes = etMinutes?.text.toString().toFloatOrNull()

            if (amount == null || km == null || minutes == null) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = repository.calculate(amount, km, minutes)
            val color = if (result.isProfitable) 0xFF4CAF50 else 0xFFF44336
            val icon = if (result.isProfitable) "✅ " else "❌ "
            tvResult?.text = "${icon}${if (result.isProfitable) "TÓMALO" else "RECHÁZALO"}\nRD\$${result.netEarnings.toInt()} netos\nRD\$${result.earningsPerHour.toInt()}/hr · RD\$${result.earningsPerKm.toInt()}/km"
            tvResult?.setTextColor(color)
            tvResult?.setBackgroundColor(if (result.isProfitable) 0x224CAF50 else 0x22F44336)
            tvResult?.visibility = View.VISIBLE
        }

        btnClear?.setOnClickListener {
            etAmount?.text?.clear()
            etKm?.text?.clear()
            etMinutes?.text?.clear()
            tvResult?.visibility = View.GONE
        }
    }

    private fun setupTouchListener() {
        overlayView?.findViewById<View>(R.id.overlayHeader)?.setOnTouchListener { _, event ->
            val params = overlayView?.layoutParams as? WindowManager.LayoutParams
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    params?.x = (event.rawX - event.x).toInt()
                    params?.y = (event.rawY - event.y).toInt()
                }
                MotionEvent.ACTION_MOVE -> {
                    params?.x = (event.rawX - event.x).toInt()
                    params?.y = (event.rawY - event.y).toInt()
                    windowManager?.updateViewLayout(overlayView!!, params!!)
                }
            }
            true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let { windowManager?.removeView(it) }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}