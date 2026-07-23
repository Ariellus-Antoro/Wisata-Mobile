package com.ariel.tas

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import android.widget.Button
import android.widget.FrameLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddSpotFragment : Fragment(), OnMapReadyCallback{
    private lateinit var mMap: GoogleMap
    private var selectedLat: Double = -7.3305
    private var selectedLng: Double = 110.5084

    private lateinit var tvCoordinates: TextView
    private lateinit var etSpotName: TextInputEditText
    private lateinit var rgCategory: RadioGroup
    private lateinit var etDescription: TextInputEditText
    private lateinit var btnSubmit: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_spot, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCoordinates = view.findViewById(R.id.tv_coordinates)
        etSpotName = view.findViewById(R.id.et_spot_name)
        rgCategory = view.findViewById(R.id.rg_category)
        etDescription = view.findViewById(R.id.et_description)
        btnSubmit = view.findViewById(R.id.btn_submit_spot)

        val mapContainer = view.findViewById<FrameLayout>(R.id.frame_map_container)
        mapContainer.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN,
                android.view.MotionEvent.ACTION_MOVE -> {
                    v.parent.requestDisallowInterceptTouchEvent(true)
                }
                android.view.MotionEvent.ACTION_UP -> {
                    v.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        }

        val mapFragment = childFragmentManager.findFragmentById(R.id.mini_map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        btnSubmit.setOnClickListener {
            submitSpotToFirebase()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        mMap.uiSettings.isZoomControlsEnabled = true
        mMap.uiSettings.isScrollGesturesEnabled = true

        val salatiga = LatLng(-7.3305, 110.5084)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(salatiga, 12f))

        mMap.setOnCameraIdleListener {
            val center = mMap.cameraPosition.target
            selectedLat = center.latitude
            selectedLng = center.longitude
            tvCoordinates.text = "Koordinat terpilih: $selectedLat, $selectedLng"
        }

        mMap.setOnMapLongClickListener { latLng ->
            mMap.animateCamera(CameraUpdateFactory.newLatLng(latLng))

            Toast.makeText(requireContext(), "Aim dipusatkan ke lokasi pilihan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun submitSpotToFirebase() {
        val name = etSpotName.text.toString().trim()
        val description = etDescription.text.toString().trim()

        val selectedCategoryId = rgCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rb_kuliner -> "KULINER"
            R.id.rb_fotografi -> "FOTOGRAFI"
            R.id.rb_taman -> "ALAM"
            else -> "UMUM"
        }

        if (name.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(), "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val databaseRef = FirebaseDatabase.getInstance("https://wisata-salatiga-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("wisata_warga")
        val spotId = databaseRef.push().key ?: "spot_${System.currentTimeMillis()}"

        val citizenSpot = CitizenSpot(
            namaSpot = name,
            kategori = category,
            deskripsi = description,
            latitude = selectedLat,
            longitude = selectedLng,
            ditambahkanPada = currentDate
        )

        databaseRef.child(spotId).setValue(citizenSpot)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Spot baru berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                etSpotName.text?.clear()
                etDescription.text?.clear()
                rgCategory.clearCheck()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Gagal menyimpan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

}