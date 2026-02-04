package com.example.datamahasiswa.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Student(
    val id: Int? = null,
    val nim: String,
    val name: String,
    @SerialName("tempat_lahir")
    val tempatLahir: String? = null,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val fakultas: String? = null,
    val jurusan: String? = null,
    val ipk: Double? = null
)
