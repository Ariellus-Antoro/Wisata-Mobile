package com.ariel.tas
import com.google.firebase.database.Exclude

class BookmarkSpot (
    @get:Exclude
    @set:Exclude
    var keyId: String = "",

    var idTarget: String = "",
    var namaSpot: String = "",
    var kategori: String = "",
    var deskripsi: String = "",
    var sumberData: String = "", // Contoh isi: "API_RESMI" atau "SPOT_WARGA"
    var latitude: Double = 0.0,
    var longitude: Double = 0.0

)