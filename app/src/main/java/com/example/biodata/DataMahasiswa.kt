package com.example.biodata

data class DataMahasiswa(
    var id: String = "",
    var nim: String = "",
    var nama: String = "",
    var tempatLahir: String = "",
    var tanggalLahir: String = "",
    var fakultas: String = "",
    var jurusan: String = "",
    var ipk: String = "",
    var imageBase64: String = ""
)
