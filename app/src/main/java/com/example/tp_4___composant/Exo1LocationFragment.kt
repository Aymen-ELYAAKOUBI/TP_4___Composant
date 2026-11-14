package com.example.tp_4___composant

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class Exo1LocationFragment : Fragment() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var btnGetLocation: Button
    private lateinit var tvLocationResult: TextView
    private lateinit var tvPermissionStatus: TextView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineGranted || coarseGranted) {
            tvPermissionStatus.text = "Statut : Permission de géolocalisation accordée."
            tvPermissionStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark))
            fetchUserLocation()
        } else {
            tvPermissionStatus.text = "Statut : Permission de géolocalisation refusée."
            tvPermissionStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
            tvLocationResult.text = "Erreur : Permission refusée par l\'utilisateur. Impossible d\'accéder aux coordonnées de localisation."
            Toast.makeText(requireContext(), "Permission de localisation refusée.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exo1_location, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        btnGetLocation = view.findViewById(R.id.btnGetLocation)
        tvLocationResult = view.findViewById(R.id.tvLocationResult)
        tvPermissionStatus = view.findViewById(R.id.tvPermissionStatus)

        btnGetLocation.setOnClickListener {
            checkAndRequestLocationPermission()
        }

        updatePermissionStatusText()
    }

    private fun updatePermissionStatusText() {
        val finePermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (finePermission == PackageManager.PERMISSION_GRANTED) {
            tvPermissionStatus.text = "Statut : Permission de géolocalisation déjà accordée."
            tvPermissionStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark))
        } else {
            tvPermissionStatus.text = "Statut : Permission de géolocalisation non accordée."
            tvPermissionStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_orange_dark))
        }
    }

    private fun checkAndRequestLocationPermission() {
        val finePermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarsePermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (finePermission == PackageManager.PERMISSION_GRANTED || coarsePermission == PackageManager.PERMISSION_GRANTED) {
            fetchUserLocation()
        } else {
            // Request permissions using standard API
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchUserLocation() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        tvLocationResult.text = "Obtention de la localisation en cours..."

        // Try getting last known location, fallback to current location request
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                displayLocation(location)
            } else {
                // If last location is null, request current location
                val cancellationTokenSource = CancellationTokenSource()
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { currentLocation: Location? ->
                    if (currentLocation != null) {
                        displayLocation(currentLocation)
                    } else {
                        tvLocationResult.text = "Localisation actuelle introuvable (GPS désactivé ou pas de signal en intérieur)."
                    }
                }.addOnFailureListener { e ->
                    tvLocationResult.text = "Erreur lors de la récupération de la localisation : ${e.localizedMessage}"
                }
            }
        }.addOnFailureListener { e ->
            tvLocationResult.text = "Erreur lors de l\'accès à la localisation : ${e.localizedMessage}"
        }
    }

    private fun displayLocation(location: Location) {
        val lat = location.latitude
        val lng = location.longitude
        val accuracy = location.accuracy
        val provider = location.provider ?: "GPS"

        tvLocationResult.text = """
            📍 Coordonnées de Géolocalisation :
            • Latitude : $lat
            • Longitude : $lng
            • Précision : $accuracy mètres
            • Fournisseur : $provider
        """.trimIndent()
    }
}
