package com.ista.safijogging

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.Manifest
import android.widget.Toast
import android.annotation.SuppressLint
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import pub.devrel.easypermissions.EasyPermissions
import pub.devrel.easypermissions.AppSettingsDialog
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import android.content.Intent
import android.net.Uri
import android.provider.Settings

class MainActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var tvSuivi: TextView
    private lateinit var tvPosition: TextView
    private lateinit var btnStartTracking: Button
    private var isBlocked = false

    companion object {
        const val RC_LOCATION = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvSuivi = findViewById(R.id.tvSuivi)
        tvPosition = findViewById(R.id.tvPosition)
        btnStartTracking = findViewById(R.id.btnStartTracking)

        btnStartTracking.setOnClickListener {
            if (isBlocked) openSettings() else checkLocationPermission()
        }
    }


    private fun checkLocationPermission() {
        if (EasyPermissions.hasPermissions(this,
                Manifest.permission.ACCESS_FINE_LOCATION)) {
            startTracking()
        } else {
            EasyPermissions.requestPermissions(
                this,
                "SafiJogging a besoin de votre position pour suivre votre course.",
                RC_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    private fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        startActivity(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        EasyPermissions.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults,
            this
        )
    }

    override fun onPermissionsGranted(requestCode: Int, perms: List<String>) {
        if (EasyPermissions.hasPermissions(this,
                Manifest.permission.ACCESS_FINE_LOCATION)) {
            startTracking()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: List<String>) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
            isBlocked = true
            tvSuivi.text = "Position bloquée"
            btnStartTracking.text = "Ouvrir les paramètres"
        } else {
            tvSuivi.text = "Position refusée"
            btnStartTracking.text = "Réessayer"
        }
    }

    private fun startTracking() {
        tvSuivi.text = "Suivi activé"
        showLocation()
    }

    @SuppressLint("MissingPermission")
    private fun showLocation() {
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                tvPosition.text = if (location == null) {
                    "Position introuvable"
                } else {
                    "%.4f, %.4f".format(
                        location.latitude,
                        location.longitude
                    )
                }
            }
    }
}
