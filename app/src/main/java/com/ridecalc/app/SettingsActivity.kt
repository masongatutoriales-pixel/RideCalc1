package com.ridecalc.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.ridecalc.app.databinding.ActivitySettingsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var repository: RideCalcRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ajustes"

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        repository = RideCalcRepository(applicationContext)
        viewModel.observeRepository(repository)

        setupViews()
        observeData()
    }

    private fun setupViews() {
        binding.btnSave.setOnClickListener { saveSettings() }
        binding.swOverlay.setOnCheckedChangeListener { _, checked ->
            viewModel.overlayEnabled.value = checked
        }
        binding.swOverDidi.setOnCheckedChangeListener { _, checked ->
            viewModel.showOverDiDi.value = checked
        }
    }

    private fun observeData() {
        viewModel.minPerKm.observe(this) { binding.etMinPerKm.setText(it.toString()) }
        viewModel.costPerKm.observe(this) { binding.etCostPerKm.setText(it.toString()) }
        viewModel.costPerMin.observe(this) { binding.etCostPerMin.setText(it.toString()) }
        viewModel.fixedCost.observe(this) { binding.etFixedCost.setText(it.toString()) }
        viewModel.overlayEnabled.observe(this) { binding.swOverlay.isChecked = it }
        viewModel.showOverDiDi.observe(this) { binding.swOverDidi.isChecked = it }
    }

    private fun saveSettings() {
        val minPerKm = binding.etMinPerKm.text.toString().toFloatOrNull()
        val costPerKm = binding.etCostPerKm.text.toString().toFloatOrNull()
        val costPerMin = binding.etCostPerMin.text.toString().toFloatOrNull()
        val fixedCost = binding.etFixedCost.text.toString().toFloatOrNull()

        if (minPerKm == null || costPerKm == null || costPerMin == null || fixedCost == null) {
            Toast.makeText(this, "Completa todos los campos numéricos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            repository.setMinPerKm(minPerKm)
            repository.setCostPerKm(costPerKm)
            repository.setCostPerMin(costPerMin)
            repository.setFixedCost(fixedCost)
            repository.setOverlayEnabled(binding.swOverlay.isChecked)
            repository.setShowOverDiDi(binding.swOverDidi.isChecked)
        }

        Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressed()
            true
        } else super.onOptionsItemSelected(item)
    }
}