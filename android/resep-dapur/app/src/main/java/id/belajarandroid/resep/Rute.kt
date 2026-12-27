package id.belajarandroid.resep

import kotlinx.serialization.Serializable

@Serializable
data object Beranda

@Serializable
data object Favorit

@Serializable
data class Detail(val resepId: Int)

@Serializable
data class Masak(val resepId: Int)
