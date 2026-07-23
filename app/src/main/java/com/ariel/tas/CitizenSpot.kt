package com.ariel.tas
import com.google.firebase.database.PropertyName

class CitizenSpot (
    @get:PropertyName("nama spot")
    @set:PropertyName("nama spot")
    var namaSpot: String = "",

    @get:PropertyName("kategori")
    @set:PropertyName("kategori")
    var kategori: String = "",

    @get:PropertyName("deskripsi")
    @set:PropertyName("deskripsi")
    var deskripsi: String = "",

    @get:PropertyName("latitude")
    @set:PropertyName("latitude")
    var latitude: Double = 0.0,

    @get:PropertyName("longitude")
    @set:PropertyName("longitude")
    var longitude: Double = 0.0,

    @get:PropertyName("ditambahkan_pada")
    @set:PropertyName("ditambahkan_pada")
    var ditambahkanPada: String = ""
)