package com.example.tp_4___composant

data class BluetoothDeviceItem(
    val name: String,
    val address: String,
    val bondState: String,
    val isPaired: Boolean
)
