package PantallasyComponentes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.esucar.repositorio.data.Asignatura
import cl.esucar.repositorio.data.MaterialEstudio
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
private const val NOTIFICATION_CHANNEL_ID = "esucar_updates"

fun currentDateTime(): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date())

fun isInternetAvailable(context: Context): Boolean {
    return try {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } catch (_: Exception) { false }
}

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Novedades del repositorio",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Avisos de nuevos materiales y respuestas docentes" }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}

fun postNotification(context: Context, title: String, message: String) {
    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
    val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()
    try {
        NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    } catch (_: SecurityException) { }
}

fun saveMaterialToDevice(context: Context, material: MaterialEstudio) {
    val directory = File(context.filesDir, "materiales")
    if (!directory.exists()) directory.mkdirs()
    val safeId = material.id.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val file = File(directory, "$safeId.txt")
    val contents = buildString {
        appendLine(material.titulo)
        appendLine("Tipo: ${material.tipo.etiqueta}")
        appendLine("Asignatura: ${material.codigoAsignatura}")
        appendLine("Unidad: ${material.idUnidad}")
        appendLine()
        appendLine(material.resumen)
        appendLine()
        appendLine(material.contenido)
    }
    FileOutputStream(file).use { output -> output.write(contents.toByteArray(StandardCharsets.UTF_8)) }
}
