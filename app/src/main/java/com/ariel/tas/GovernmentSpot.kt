package com.ariel.tas
import com.google.gson.annotations.SerializedName

data class GovernmentApiResponse(
    @SerializedName("status")
    val status: String? = null,

    @SerializedName("data_wisata")
    val dataWisata: List<GovernmentSpot>? = null
)
data class GovernmentSpot (
    @SerializedName("id_wisata")
    val idWisata: String? = null,

    @SerializedName("nama")
    val nama: String? = null,

    @SerializedName("kategori")
    val kategori: String? = null,

    @SerializedName("alamat")
    val alamat: String? = null,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("rating")
    val rating: Double? = null
)