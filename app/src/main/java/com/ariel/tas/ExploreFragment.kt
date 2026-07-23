package com.ariel.tas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ExploreFragment : Fragment(), OnMapReadyCallback {
    private lateinit var mMap: GoogleMap

    private val requestPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            enableMyLocation()
        } else {
            Toast.makeText(requireContext(), "Izin lokasi ditolak. Peta tidak dapat menampilkan lokasi Anda.", Toast.LENGTH_SHORT).show()
        }
    }
    private val LOCATION_PERMISSION_REQUEST_CODE = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_explore, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        val salatiga = LatLng(-7.3305, 110.5084)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(salatiga, 12f))

        enableMyLocation()
        fetchGovernmentSpots()
        fetchCitizenSpots()

        mMap.setOnMarkerClickListener { marker ->
            val data = marker.tag as? Map<String, String>
            data?.let {
                showBottomSheet(it)
            }
            true
        }
    }

    private fun fetchGovernmentSpots() {
        RetrofitClient.instance.getGovernmentSpots().enqueue(object : Callback<GovernmentApiResponse> {
            override fun onResponse(call: Call<GovernmentApiResponse>, response: Response<GovernmentApiResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    // Mengambil list dari dalam properti dataWisata
                    val spots = response.body()!!.dataWisata ?: return

                    for (spot in spots) {
                        val latLng = LatLng(spot.latitude ?: 0.0, spot.longitude ?: 0.0)
                        val marker = mMap.addMarker(
                            MarkerOptions()
                                .position(latLng)
                                .title(spot.nama)
                                // Warna Biru untuk API Resmi (Pemerintah)
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                        )

                        val deskripsiGabungan = "Alamat: ${spot.alamat}\nRating: ${spot.rating}"

                        val tagData = mapOf(
                            "id" to (spot.idWisata ?: ""),
                            "name" to (spot.nama ?: ""),
                            "category" to (spot.kategori ?: ""),
                            "description" to deskripsiGabungan,
                            "source" to "API_RESMI"
                        )
                        marker?.tag = tagData
                    }
                }
            }

            override fun onFailure(call: Call<GovernmentApiResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "Gagal memuat API: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchCitizenSpots(){
        val databaseReference = FirebaseDatabase.getInstance("https://wisata-salatiga-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("wisata_warga")
        databaseReference.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                for(spotSnapshot in snapshot.children){
                    val spot = spotSnapshot.getValue(CitizenSpot::class.java)
                    if(spot != null){
                        val latLng = LatLng(spot.latitude, spot.longitude)
                        val marker = mMap.addMarker(
                                MarkerOptions().position(latLng).title(spot.namaSpot).icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                        )
                        val tagData = mapOf(
                            "id" to (spotSnapshot.key ?: ""),
                            "name" to spot.namaSpot,
                            "category" to spot.kategori,
                            "description" to spot.deskripsi,
                            "source" to "SPOT_WARGA"
                        )
                        marker?.tag = tagData
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Gagal memuat Firebase: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showBottomSheet(data: Map<String,String>){
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_detail,null)

        val tvBadge = view.findViewById<TextView>(R.id.tv_badge)
        val tvName = view.findViewById<TextView>(R.id.tv_spot_name)
        val tvDesc = view.findViewById<TextView>(R.id.tv_spot_description)
        val btnSave = view.findViewById<Button>(R.id.btn_save_favorite)

        val btnDetail = view.findViewById<Button>(R.id.btn_view_detail)

        tvBadge.text = if (data["source"] == "API_RESMI") "WISATA RESMI" else "SPOT WARGA"
        tvName.text = data["name"]
        tvDesc.text = data["description"]

        btnSave.setOnClickListener {
            saveToBookmark(data)
            dialog.dismiss()
        }

        btnDetail.setOnClickListener {
            dialog.dismiss()
            Toast.makeText(requireContext(), "Detail: ${data["name"]}", Toast.LENGTH_SHORT).show()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun saveToBookmark(data: Map<String, String>){
        val databaseRef = FirebaseDatabase.getInstance("https://wisata-salatiga-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("bookmarks")
        val bookmarkId = databaseRef.push().key ?: return

        val bookmark = BookmarkSpot(
            idTarget = data["id"] ?: "",
            namaSpot = data["name"] ?: "",
            kategori = data["category"] ?: "",
            deskripsi = data["description"] ?: "",
            sumberData = data["source"] ?: ""
        )

        databaseRef.child(bookmarkId).setValue(bookmark)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Berhasil disimpan ke Favorit!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal menyimpan", Toast.LENGTH_SHORT).show()
            }
    }

    private fun enableMyLocation() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            mMap.isMyLocationEnabled = true
            mMap.uiSettings.isMyLocationButtonEnabled = true
        } else {
            requestPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }






}