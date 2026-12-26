package id.belajarandroid.latihan

fun main() {
    val tag = mutableSetOf("kotlin", "android")

    println(tag.add("kotlin"))
    println(tag.add("compose"))
    println(tag)

    val nilai = listOf(80, 90, 80, 70)
    println(nilai.toSet())
}
