package id.belajarandroid.gempa

import android.graphics.RectF
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.color
import org.maplibre.android.style.expressions.Expression.eq
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.expressions.Expression.interpolate
import org.maplibre.android.style.expressions.Expression.linear
import org.maplibre.android.style.expressions.Expression.literal
import org.maplibre.android.style.expressions.Expression.product
import org.maplibre.android.style.expressions.Expression.step
import org.maplibre.android.style.expressions.Expression.stop
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleOpacity
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleSortKey
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val SUMBER = "gempa"
private const val LAPISAN = "gempa-lingkaran"
private const val LAPISAN_DIPILIH = "gempa-dipilih"
private const val GAYA_TERANG = "https://tiles.openfreemap.org/styles/liberty"
private const val GAYA_GELAP = "https://tiles.openfreemap.org/styles/dark"

private val INDONESIA = LatLngBounds.from(latNorth = 7.0, lonEast = 142.0, latSouth = -12.0, lonWest = 94.0)

@Composable
fun PetaGempa(
    gempa: List<Gempa>,
    idDipilih: String?,
    gelap: Boolean,
    saatPilih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Preview tidak bisa menjalankan peta.
    if (LocalInspectionMode.current) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), Alignment.Center) {
            Text(text = "Peta")
        }
        return
    }

    val peta = rememberMapView()
    val pilihTerbaru by rememberUpdatedState(saatPilih)
    var kendali by remember { mutableStateOf<MapLibreMap?>(null) }
    var gaya by remember { mutableStateOf<Style?>(null) }

    AndroidView(
        factory = {
            peta.getMapAsync { map ->
                map.uiSettings.isRotateGesturesEnabled = false
                map.uiSettings.isTiltGesturesEnabled = false
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(INDONESIA, 0))
                map.addOnMapClickListener { titik ->
                    val id = map.gempaDiDekat(titik, jarak = 16 * peta.resources.displayMetrics.density)
                    if (id != null) pilihTerbaru(id)
                    id != null
                }
                kendali = map
            }
            peta
        },
        update = { it.contentDescription = "Peta ${gempa.size} titik gempa" },
        modifier = modifier
    )

    LaunchedEffect(kendali, gelap) {
        gaya = null
        kendali?.setStyle(Style.Builder().fromUri(if (gelap) GAYA_GELAP else GAYA_TERANG)) {
            it.tambahLapisanGempa()
            gaya = it
        }
    }
    LaunchedEffect(gaya, gempa) {
        gaya?.getSourceAs<GeoJsonSource>(SUMBER)?.setGeoJson(gempa.keGeoJson())
    }
    LaunchedEffect(gaya, idDipilih) {
        val lapisan = gaya?.getLayerAs<CircleLayer>(LAPISAN_DIPILIH)
        lapisan?.setFilter(eq(get("id"), literal(idDipilih.orEmpty())))
    }
    val dipilih = gempa.find { it.id == idDipilih }
    LaunchedEffect(kendali, dipilih) {
        kendali?.animateCamera(
            if (dipilih == null) {
                CameraUpdateFactory.newLatLngBounds(INDONESIA, 0)
            } else {
                CameraUpdateFactory.newLatLngZoom(LatLng(dipilih.lintang, dipilih.bujur), 6.0)
            }
        )
    }
}

/** MapView harus diberi tahu setiap kali layarnya dibuka, ditinggal, atau ditutup. */
@Composable
private fun rememberMapView(): MapView {
    val context = LocalContext.current
    val pemilik = LocalLifecycleOwner.current
    val peta = remember {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(pemilik) {
        val pengamat = LifecycleEventObserver { _, kejadian ->
            when (kejadian) {
                Lifecycle.Event.ON_START -> peta.onStart()
                Lifecycle.Event.ON_RESUME -> peta.onResume()
                Lifecycle.Event.ON_PAUSE -> peta.onPause()
                Lifecycle.Event.ON_STOP -> peta.onStop()
                Lifecycle.Event.ON_DESTROY -> peta.onDestroy()
                else -> Unit
            }
        }
        pemilik.lifecycle.addObserver(pengamat)
        onDispose { pemilik.lifecycle.removeObserver(pengamat) }
    }
    return peta
}

/** GeoJSON menulis bujur lebih dulu, baru lintang. */
private fun List<Gempa>.keGeoJson(): FeatureCollection = FeatureCollection.fromFeatures(
    map { gempa ->
        Feature.fromGeometry(Point.fromLngLat(gempa.bujur, gempa.lintang)).apply {
            addStringProperty("id", gempa.id)
            addNumberProperty("magnitudo", gempa.magnitudo)
            addNumberProperty("kedalaman", gempa.kedalaman)
        }
    }
)

private fun Style.tambahLapisanGempa() {
    val ukuran = interpolate(linear(), get("magnitudo"), stop(3, 6), stop(5, 11), stop(7, 24))
    val warna = step(
        get("kedalaman"),
        color(Golongan.DANGKAL.warna.toInt()),
        stop(60, color(Golongan.MENENGAH.warna.toInt())),
        stop(301, color(Golongan.DALAM.warna.toInt()))
    )

    addSource(GeoJsonSource(SUMBER))
    addLayer(
        CircleLayer(LAPISAN, SUMBER).withProperties(
            circleRadius(ukuran),
            circleColor(warna),
            circleOpacity(0.75f),
            circleStrokeColor("#FFFFFF"),
            circleStrokeWidth(1.5f),
            // Gempa kecil digambar terakhir, supaya tidak tertutup yang besar.
            circleSortKey(product(literal(-1), get("magnitudo")))
        )
    )
    addLayer(
        CircleLayer(LAPISAN_DIPILIH, SUMBER)
            .withProperties(
                circleRadius(ukuran),
                circleColor(warna),
                circleStrokeColor("#FFFFFF"),
                circleStrokeWidth(5f)
            )
            .withFilter(eq(get("id"), literal("")))
    )
}

/** Jari tidak setepat ujung pena, jadi yang dicari adalah kotak di sekitar ketukan. */
private fun MapLibreMap.gempaDiDekat(titik: LatLng, jarak: Float): String? {
    val layar = projection.toScreenLocation(titik)
    val kotak = RectF(layar.x - jarak, layar.y - jarak, layar.x + jarak, layar.y + jarak)
    return queryRenderedFeatures(kotak, LAPISAN).minByOrNull { fitur ->
        val lokasi = fitur.geometry() as Point
        titik.distanceTo(LatLng(lokasi.latitude(), lokasi.longitude()))
    }?.getStringProperty("id")
}
