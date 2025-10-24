package edu.silviokta.utsandroid_if13_10122990_silvi.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class RegistrationModel(
    val jenisTes: String = "",
    val tglTerkonfirmasi: String = "",
    val nik: String = "",
    val nama: String = "",
    val tglLahir: String = "",
    val jenisKelamin: String = "",
    val hubungan: String = "",
    val agree: Boolean = false
) : Parcelable