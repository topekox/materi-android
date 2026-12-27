package id.belajarandroid.restoran

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.auth.principal
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.minutes

fun main() {
    val alamat = System.getenv("HOST") ?: "127.0.0.1"
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val pin = mapOf(
        Peran.DAPUR to (System.getenv("PIN_DAPUR") ?: pinAcak()),
        Peran.KASIR to (System.getenv("PIN_KASIR") ?: pinAcak())
    )

    println("Server restoran: http://$alamat:$port/menu")
    pin.forEach { (peran, nomor) -> println("PIN $peran: $nomor") }

    embeddedServer(CIO, port = port, host = alamat) {
        restoran(Restoran(daftarMenu), Petugas(pin))
    }.start(wait = true)
}

fun Application.restoran(restoran: Restoran, petugas: Petugas) {
    pasangPlugin(petugas)

    routing {
        staticResources("/gambar", "gambar")

        get("/menu") { call.respond(restoran.semuaMenu()) }

        route("/pesanan") {
            post { call.respond(HttpStatusCode.Created, restoran.pesan(call.receive())) }
            get("/{id}") { call.respond(restoran.satu(call.id())) }
            post("/{id}/batal") { call.respond(restoran.batalkan(call.id())) }
        }

        rateLimit(BATAS_MASUK) {
            post("/masuk") {
                val hasil = petugas.masuk(call.receive<Masuk>().pin)
                if (hasil == null) {
                    call.respond(HttpStatusCode.Forbidden, Galat("PIN salah"))
                } else {
                    call.respond(hasil)
                }
            }
        }

        authenticate {
            get("/pesanan") {
                val status = call.request.queryParameters["status"].orEmpty().split(",")
                    .map { nama ->
                        Status.entries.find { it.name == nama } ?: throw DataSalah("Status tidak dikenal")
                    }
                call.respond(restoran.denganStatus(status.toSet()))
            }
            patch("/pesanan/{id}") {
                val tujuan = call.receive<UbahStatus>().status
                call.respond(restoran.ubahStatus(call.id(), tujuan, call.peran()))
            }
            patch("/menu/{id}") {
                call.harus(Peran.DAPUR)
                val id = call.id().toIntOrNull() ?: throw DataSalah("Nomor menu tidak sah")
                call.respond(restoran.ubahMenu(id, call.receive<UbahMenu>().tersedia))
            }
            post("/pembayaran") {
                call.harus(Peran.KASIR)
                call.respond(restoran.bayar(call.receive()))
            }
        }
    }
}

private val BATAS_MASUK = RateLimitName("masuk")

private fun Application.pasangPlugin(petugas: Petugas) {
    install(CallLogging) { disableDefaultColors() }
    install(ContentNegotiation) {
        json(Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        })
    }
    install(RateLimit) {
        register(BATAS_MASUK) { rateLimiter(limit = 10, refillPeriod = 1.minutes) }
    }
    install(Authentication) {
        bearer { authenticate { petugas.peran(it.token) } }
    }
    install(StatusPages) {
        exception<DataSalah> { call, e -> call.galat(HttpStatusCode.BadRequest, e.message) }
        exception<TidakBerhak> { call, e -> call.galat(HttpStatusCode.Forbidden, e.message) }
        exception<TidakDitemukan> { call, e -> call.galat(HttpStatusCode.NotFound, e.message) }
        exception<Bentrok> { call, e -> call.galat(HttpStatusCode.Conflict, e.message) }
        exception<BadRequestException> { call, _ ->
            call.galat(HttpStatusCode.BadRequest, "Isi permintaan tidak sesuai")
        }
        status(HttpStatusCode.Unauthorized) { call, kode -> call.galat(kode, "Masuk dengan PIN dulu") }
        status(HttpStatusCode.TooManyRequests) { call, kode ->
            call.galat(kode, "Terlalu sering mencoba, tunggu sebentar")
        }
    }
}

private suspend fun ApplicationCall.galat(kode: HttpStatusCode, pesan: String?) =
    respond(kode, Galat(pesan.orEmpty()))

private fun ApplicationCall.id(): String = parameters["id"].orEmpty()

private fun ApplicationCall.peran(): Peran = principal<Peran>() ?: throw TidakBerhak("Belum masuk")

private fun ApplicationCall.harus(peran: Peran) {
    if (peran() != peran) throw TidakBerhak("Hanya $peran yang boleh melakukan ini")
}
