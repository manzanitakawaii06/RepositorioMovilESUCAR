package PantallasyComponentes

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cl.esucar.repositorio.ui.Canvas
import cl.esucar.repositorio.ui.Forest
import cl.esucar.repositorio.ui.Ink
import cl.esucar.repositorio.ui.Muted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/** Visor de PDF a pantalla completa. Lee un archivo local, así que funciona sin conexión. */
@Composable
fun PdfViewerDialog(archivo: File, titulo: String, onClose: () -> Unit) {
    val renderer = remember(archivo) {
        try {
            PdfRenderer(ParcelFileDescriptor.open(archivo, ParcelFileDescriptor.MODE_READ_ONLY))
        } catch (e: Exception) {
            null
        }
    }
    DisposableEffect(renderer) {
        onDispose { try { renderer?.close() } catch (_: Exception) { } }
    }
    val mutex = remember { Mutex() }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (renderer != null) "${renderer.pageCount} páginas · guardado en tu dispositivo" else "",
                            fontSize = 11.sp, color = Muted
                        )
                    }
                    TextButton(onClick = onClose) { Text("Cerrar", color = Forest, fontWeight = FontWeight.SemiBold) }
                }
                if (renderer == null) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No se pudo abrir el archivo. Vuelve a descargarlo con conexión.", color = Muted, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(renderer.pageCount) { index ->
                            PdfPagina(renderer, index, mutex)
                        }
                    }
                }
            }
        }
    }
}

private class PaginaRenderizada(val bitmap: Bitmap?)

@Composable
private fun PdfPagina(renderer: PdfRenderer, index: Int, mutex: Mutex) {
    val pagina by produceState<PaginaRenderizada?>(initialValue = null, renderer, index) {
        value = PaginaRenderizada(
            withContext(Dispatchers.IO) {
                // PdfRenderer solo permite una página abierta a la vez
                mutex.withLock { renderizar(renderer, index) }
            }
        )
    }
    val actual = pagina
    when {
        actual == null -> Box(
            Modifier.fillMaxWidth().height(320.dp).background(Color.White),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp, color = Forest) }

        actual.bitmap == null -> Box(
            Modifier.fillMaxWidth().height(120.dp).background(Color.White),
            contentAlignment = Alignment.Center
        ) { Text("No se pudo mostrar la página ${index + 1}", color = Muted, fontSize = 12.sp) }

        else -> Image(
            bitmap = actual.bitmap.asImageBitmap(),
            contentDescription = "Página ${index + 1}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(actual.bitmap.width.toFloat() / actual.bitmap.height.toFloat()),
            contentScale = ContentScale.FillWidth
        )
    }
}

private fun renderizar(renderer: PdfRenderer, index: Int): Bitmap? {
    return try {
        renderer.openPage(index).use { page ->
            val ancho = 1080
            val alto = (ancho.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
        }
    } catch (e: Exception) {
        null
    }
}