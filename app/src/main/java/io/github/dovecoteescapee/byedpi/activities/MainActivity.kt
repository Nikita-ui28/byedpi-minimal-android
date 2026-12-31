package io.github.dovecoteescapee.byedpi.activities

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import io.github.dovecoteescapee.byedpi.R
import io.github.dovecoteescapee.byedpi.data.AppStatus
import io.github.dovecoteescapee.byedpi.data.FAILED_BROADCAST
import io.github.dovecoteescapee.byedpi.data.Mode
import io.github.dovecoteescapee.byedpi.data.SENDER
import io.github.dovecoteescapee.byedpi.data.Sender
import io.github.dovecoteescapee.byedpi.data.STARTED_BROADCAST
import io.github.dovecoteescapee.byedpi.data.STOPPED_BROADCAST
import io.github.dovecoteescapee.byedpi.databinding.ActivityMainBinding
import io.github.dovecoteescapee.byedpi.services.ServiceManager
import io.github.dovecoteescapee.byedpi.services.appStatus
import io.github.dovecoteescapee.byedpi.utility.getPreferences

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    companion object {
        private val TAG: String = MainActivity::class.java.simpleName
        private const val STRATEGY_KEY = "connection_strategy"
    }

    private val vpnRegister =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                ServiceManager.start(this, Mode.VPN)
            } else {
                Toast.makeText(this, R.string.vpn_permission_denied, Toast.LENGTH_SHORT).show()
                updateStatus()
            }
        }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) {
                Log.w(TAG, "Received null intent")
                return
            }

            val senderOrd = intent.getIntExtra(SENDER, -1)
            if (Sender.entries.getOrNull(senderOrd) == null) {
                Log.w(TAG, "Received intent with unknown sender: $senderOrd")
                return
            }

            when (val action = intent.action) {
                STARTED_BROADCAST,
                STOPPED_BROADCAST -> updateStatus()

                FAILED_BROADCAST -> {
                    Toast.makeText(this@MainActivity, R.string.failed_to_start, Toast.LENGTH_SHORT)
                        .show()
                    updateStatus()
                }

                else -> Log.w(TAG, "Unknown action: $action")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val preferences = getPreferences()
        preferences.edit().putString("byedpi_mode", "vpn").apply()

        val strategyValues = resources.getStringArray(R.array.connection_strategy_values)
        val savedStrategy = preferences.getString(STRATEGY_KEY, "auto") ?: "auto"
        val selectedIndex = strategyValues.indexOf(savedStrategy)
        if (selectedIndex < 0) {
            Log.e(TAG, "Unknown saved strategy: $savedStrategy")
            Toast.makeText(this, R.string.strategy_invalid, Toast.LENGTH_LONG).show()
            preferences.edit().putString(STRATEGY_KEY, "auto").apply()
        }

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.connection_strategy_names,
            android.R.layout.simple_spinner_item,
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.strategySelector.adapter = adapter
        binding.strategySelector.setSelection(selectedIndex.coerceAtLeast(0))
        binding.strategySelector.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long,
                ) {
                    val strategy = strategyValues.getOrNull(position)
                    if (strategy == null) {
                        Log.e(TAG, "No strategy for spinner position $position")
                        return
                    }
                    preferences.edit().putString(STRATEGY_KEY, strategy).apply()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }

        binding.statusButton.setOnClickListener {
            when (appStatus.first) {
                AppStatus.Halted -> start()
                AppStatus.Running -> stop()
            }
        }

        val intentFilter = IntentFilter().apply {
            addAction(STARTED_BROADCAST)
            addAction(STOPPED_BROADCAST)
            addAction(FAILED_BROADCAST)
        }
        @SuppressLint("UnspecifiedRegisterReceiverFlag")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, intentFilter)
        }

    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
    }

    private fun start() {
        val intentPrepare = VpnService.prepare(this)
        if (intentPrepare != null) {
            vpnRegister.launch(intentPrepare)
        } else {
            ServiceManager.start(this, Mode.VPN)
        }
    }

    private fun stop() {
        ServiceManager.stop(this)
    }

    private fun updateStatus() {
        val (status, _) = appStatus
        when (status) {
            AppStatus.Halted -> {
                binding.statusText.setText(R.string.vpn_disconnected)
                binding.statusButton.setText(R.string.vpn_connect)
                binding.strategySelector.isEnabled = true
            }

            AppStatus.Running -> {
                binding.statusText.setText(R.string.vpn_connected)
                binding.statusButton.setText(R.string.vpn_disconnect)
                binding.strategySelector.isEnabled = false
            }
        }
        binding.statusButton.isEnabled = true
    }
}
