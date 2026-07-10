package com.ridecalc.app

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.ridecalc.app.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var repository: RideCalcRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        repository = RideCalcRepository(applicationContext)
        viewModel.observeRepository(repository)

        setupViews()
        observeData()
    }

    private fun setupViews() {
        binding.btnCalculate.setOnClickListener { calculateTrip() }
        binding.btnOpenSettings.setOnClickListener {
            startActivity(android.content.Intent(this, SettingsActivity::class.java))
        }
        binding.btnToggleOverlay.setOnClickListener { toggleOverlay() }
    }

    private fun observeData() {
        viewModel.minPerKm.observe(this) { binding.tvMinPerKm.text = "RD\$$it/km" }
        viewModel.costPerKm.observe(this) { binding.tvCostPerKm.text = "RD\$$it/km" }
        viewModel.costPerMin.observe(this) { binding.tvCostPerMin.text = "RD\$$it/min" }
        viewModel.fixedCost.observe(this) { binding.tvFixedCost.text = "RD\$$it" }
        viewModel.overlayEnabled.observe(this) { enabled ->
            binding.btnToggleOverlay.text = if (enabled) "Desactivar Overlay" else "Activar Overlay"
            binding.tvOverlayStatus.text = if (enabled) "Overlay ACTIVO" else "Overlay INACTIVO"
            binding.tvOverlayStatus.setTextColor(if (enabled) 0xFF4CAF50.toInt() else 0xFFF44336.toInt())
        }
    }

    private fun calculateTrip() {
        val amount = binding.etAmount.text.toString().toFloatOrNull()
        val km = binding.etKm.text.toString().toFloatOrNull()
        val minutes = binding.etMinutes.text.toString().toFloatOrNull()

        if (amount == null || km == null || minutes == null) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val result = repository.calculate(amount, km, minutes)
        showResult(result)
    }

    private fun showResult(result: RideCalcRepository.CalculationResult) {
        val color = if (result.isProfitable) 0xFF4CAF50 else 0xFFF44336
        val icon = if (result.isProfitable) "✅ " else "❌ "
        val text = "${icon}${if (result.isProfitable) "TÓMALO" else "RECHÁZALO"}\nRD\$${result.netEarnings.toInt()} netos\nRD\$${result.earningsPerHour.toInt()}/hr · RD\$${result.earningsPerKm.toInt()}/km"

        binding.tvResult.text = text
        binding.tvResult.setBackgroundColor(if (result.isProfitable) 0x224CAF50 else 0x22F44336)
        binding.tvResult.setTextColor(color)
        binding.tvResult.visibility = android.view.View.VISIBLE
    }

    private fun toggleOverlay() {
        val enabled = !viewModel.overlayEnabled.value!!
        viewModel.overlayEnabled.value = enabled
        lifecycleScope.launch {
            repository.setOverlayEnabled(enabled)
        }
        if (enabled) {
            startOverlayService()
        } else {
            stopOverlayService()
        }
    }

    private fun startOverlayService() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(android.content.Intent(this, CalculatorOverlayService::class.java))
        } else {
            startService(android.content.Intent(this, CalculatorOverlayService::class.java))
        }
    }

    private fun stopOverlayService() {
        stopService(android.content.Intent(this, CalculatorOverlayService::class.java))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }
}