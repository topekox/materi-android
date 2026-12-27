package id.belajarandroid.restoran

import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerTest {
    private val pesanan = """{"idPermintaan":"permintaan-1","meja":3,"item":[{"menuId":4,"jumlah":1}]}"""

    private fun uji(isi: suspend (HttpClient) -> Unit) = testApplication {
        application {
            restoran(
                Restoran(daftarMenu),
                Petugas(mapOf(Peran.DAPUR to "111111", Peran.KASIR to "222222"))
            )
        }
        isi(client)
    }

    private suspend fun HttpClient.kirim(alamat: String, isi: String, token: String = ""): HttpResponse =
        post(alamat) {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(isi)
        }

    private suspend fun HttpClient.ubah(alamat: String, isi: String, token: String): HttpResponse =
        patch(alamat) {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(isi)
        }

    private suspend fun HttpClient.token(pin: String): String =
        Json.decodeFromString<HasilMasuk>(kirim("/masuk", """{"pin":"$pin"}""").bodyAsText()).token

    @Test
    fun semuaGambarMenuAda() = uji { client ->
        val menu = Json.decodeFromString<List<Menu>>(client.get("/menu").bodyAsText())

        assertEquals(daftarMenu, menu)
        menu.forEach { assertTrue(it.nama, client.get(it.gambar).bodyAsBytes().size > 1_000) }
    }

    @Test
    fun pesananSampaiLunas() = uji { client ->
        val dapur = client.token("111111")
        val kasir = client.token("222222")
        val jawaban = client.kirim("/pesanan", pesanan)
        assertEquals(201, jawaban.status.value)
        val id = Json.decodeFromString<Pesanan>(jawaban.bodyAsText()).id

        assertEquals(200, client.ubah("/pesanan/$id", """{"status":"DIMASAK"}""", dapur).status.value)
        assertEquals(409, client.kirim("/pesanan/$id/batal", "").status.value)
        assertEquals(200, client.ubah("/pesanan/$id", """{"status":"SIAP"}""", dapur).status.value)
        assertEquals(200, client.ubah("/pesanan/$id", """{"status":"DIHIDANGKAN"}""", kasir).status.value)
        val struk = client.kirim("/pembayaran", """{"meja":3,"idPesanan":["$id"],"uang":50000}""", kasir)

        assertEquals(Struk(3, 28_000, 50_000, 22_000), Json.decodeFromString<Struk>(struk.bodyAsText()))
        assertTrue(client.get("/pesanan/$id").bodyAsText().contains("LUNAS"))
    }

    @Test
    fun petugasHarusMasukDanSesuaiPeran() = uji { client ->
        val tanpaToken = client.get("/pesanan?status=BARU")
        assertEquals(401, tanpaToken.status.value)
        assertEquals("""{"pesan":"Masuk dengan PIN dulu"}""", tanpaToken.bodyAsText())

        val dapur = client.token("111111")
        val kasir = client.token("222222")
        assertEquals(403, client.kirim("/pembayaran", """{"meja":1,"idPesanan":[],"uang":0}""", dapur).status.value)
        assertEquals(403, client.ubah("/menu/1", """{"tersedia":false}""", kasir).status.value)
        assertEquals(200, client.ubah("/menu/1", """{"tersedia":false}""", dapur).status.value)
    }

    @Test
    fun kesalahanDijelaskan() = uji { client ->
        assertEquals(400, client.kirim("/pesanan", "bukan json").status.value)
        assertEquals(404, client.get("/pesanan/tidak-ada").status.value)

        val salah = client.kirim("/masuk", """{"pin":"000000"}""")
        assertEquals(403, salah.status.value)
        assertEquals("""{"pesan":"PIN salah"}""", salah.bodyAsText())
        repeat(9) { client.kirim("/masuk", """{"pin":"000000"}""") }
        assertEquals(429, client.kirim("/masuk", """{"pin":"000000"}""").status.value)
    }
}
