package com.example.tp_4___composant

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Exo4BluetoothFragment : Fragment() {

    private var bluetoothAdapter: BluetoothAdapter? = null
    private lateinit var btnEnableBluetooth: Button
    private lateinit var btnScanBluetooth: Button
    private lateinit var pbBtScan: ProgressBar
    private lateinit var tvBtStatus: TextView
    private lateinit var rvBluetoothDevices: RecyclerView
    private lateinit var adapter: BluetoothDeviceAdapter

    private val deviceList = mutableListOf<BluetoothDeviceItem>()

    private val enableBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        checkBluetoothStatus()
    }

    private val bluetoothPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            startDiscoveryProcess()
        } else {
            tvBtStatus.text = "Erreur : Permissions Bluetooth / Localisation refusées."
            Toast.makeText(requireContext(), "Permissions nécessaires pour la recherche Bluetooth.", Toast.LENGTH_SHORT).show()
        }
    }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }

                    device?.let {
                        val name = try {
                            it.name ?: "Appareil Inconnu"
                        } catch (_: SecurityException) {
                            "Appareil Inconnu"
                        }
                        val address = it.address ?: "00:00:00:00:00:00"
                        val isPaired = it.bondState == BluetoothDevice.BOND_BONDED
                        val bondStateStr = when (it.bondState) {
                            BluetoothDevice.BOND_BONDED -> "Appairé (Paired)"
                            BluetoothDevice.BOND_BONDING -> "Appairage en cours..."
                            else -> "Découvert"
                        }

                        val item = BluetoothDeviceItem(name, address, bondStateStr, isPaired)
                        if (deviceList.none { d -> d.address == address }) {
                            deviceList.add(item)
                            adapter.updateDevices(deviceList.toList())
                        }
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    pbBtScan.visibility = View.VISIBLE
                    tvBtStatus.text = "Recherche d\'appareils Bluetooth en cours..."
                    btnScanBluetooth.isEnabled = false
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    pbBtScan.visibility = View.GONE
                    btnScanBluetooth.isEnabled = true
                    tvBtStatus.text = "Recherche terminée. Appareils trouvés : ${deviceList.size}"
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exo4_bluetooth, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        btnEnableBluetooth = view.findViewById(R.id.btnEnableBluetooth)
        btnScanBluetooth = view.findViewById(R.id.btnScanBluetooth)
        pbBtScan = view.findViewById(R.id.pbBtScan)
        tvBtStatus = view.findViewById(R.id.tvBtStatus)
        rvBluetoothDevices = view.findViewById(R.id.rvBluetoothDevices)

        adapter = BluetoothDeviceAdapter(emptyList()) { selectedDevice ->
            Toast.makeText(
                requireContext(),
                "Appareil sélectionné : ${selectedDevice.name} (${selectedDevice.address})",
                Toast.LENGTH_LONG
            ).show()
        }

        rvBluetoothDevices.layoutManager = LinearLayoutManager(requireContext())
        rvBluetoothDevices.adapter = adapter

        btnEnableBluetooth.setOnClickListener {
            enableBluetooth()
        }

        btnScanBluetooth.setOnClickListener {
            checkPermissionsAndScan()
        }

        checkBluetoothStatus()
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        requireContext().registerReceiver(bluetoothReceiver, filter)
    }

    override fun onStop() {
        super.onStop()
        try {
            requireContext().unregisterReceiver(bluetoothReceiver)
        } catch (_: Exception) {}
    }

    private fun checkBluetoothStatus() {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            tvBtStatus.text = "Erreur : Cet appareil ne supporte pas le Bluetooth."
            btnEnableBluetooth.isEnabled = false
            btnScanBluetooth.isEnabled = false
            return
        }

        if (adapter.isEnabled) {
            tvBtStatus.text = "Statut : Bluetooth est ACTIVÉ."
            btnEnableBluetooth.text = "Bluetooth Activé"
            btnEnableBluetooth.isEnabled = false
            loadPairedDevices()
        } else {
            tvBtStatus.text = "Statut : Bluetooth est DÉSACTIVÉ."
            btnEnableBluetooth.text = "Activer Bluetooth"
            btnEnableBluetooth.isEnabled = true
        }
    }

    @SuppressLint("MissingPermission")
    private fun enableBluetooth() {
        val adapter = bluetoothAdapter ?: return
        if (!adapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableBtIntent)
        }
    }

    @SuppressLint("MissingPermission")
    private fun loadPairedDevices() {
        val btAdapter = bluetoothAdapter ?: return
        if (!hasBluetoothPermissions()) return

        try {
            val pairedDevices: Set<BluetoothDevice>? = btAdapter.bondedDevices
            pairedDevices?.forEach { device ->
                val name = device.name ?: "Appareil Inconnu"
                val address = device.address ?: "00:00:00:00:00:00"
                val item = BluetoothDeviceItem(name, address, "Appairé (Paired)", true)
                if (deviceList.none { d -> d.address == address }) {
                    deviceList.add(item)
                }
            }
            adapter.updateDevices(deviceList.toList())
        } catch (_: SecurityException) {}
    }

    private fun checkPermissionsAndScan() {
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            Toast.makeText(requireContext(), "Veuillez d'abord activer le Bluetooth.", Toast.LENGTH_SHORT).show()
            return
        }

        if (hasBluetoothPermissions()) {
            startDiscoveryProcess()
        } else {
            requestBluetoothPermissions()
        }
    }

    private fun hasBluetoothPermissions(): Boolean {
        val context = requireContext()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bluetoothPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        } else {
            bluetoothPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun startDiscoveryProcess() {
        val adapter = bluetoothAdapter ?: return

        loadPairedDevices()

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }

        val success = adapter.startDiscovery()
        if (!success) {
            tvBtStatus.text = "Impossible de démarrer la recherche Bluetooth."
        }
    }
}
