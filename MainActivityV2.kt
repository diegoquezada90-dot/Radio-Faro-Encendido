package cl.faroencendido.radio

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale

private const val STREAM_URL = "https://streampanel.online/8726/stream"
private const val WHATSAPP_URL = "https://wa.me/56967402539"
private val Navy = Color(0xFF101D33)
private val Gold = Color(0xFFD6B36A)
private val Cream = Color(0xFFF7F5EF)
private val Muted = Color(0xFF687386)

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = SessionToken(this, ComponentName(this, RadioPlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            try { mediaController = controllerFuture?.get() } catch (_: Exception) { }
        }, mainExecutor)

        setContent {
            var playing by remember { mutableStateOf(false) }
            DisposableEffect(mediaController) {
                val controller = mediaController
                val listener = object : androidx.media3.common.Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
                }
                controller?.addListener(listener)
                playing = controller?.isPlaying == true
                onDispose { controller?.removeListener(listener) }
            }
            MaterialTheme {
                RadioHome(playing) {
                    val controller = mediaController ?: return@RadioHome
                    if (controller.isPlaying) controller.pause() else {
                        if (controller.mediaItemCount == 0) {
                            controller.setMediaItem(
                                MediaItem.Builder().setUri(STREAM_URL)
                                    .setMediaMetadata(
                                        androidx.media3.common.MediaMetadata.Builder()
                                            .setTitle("Radio Faro Encendido")
                                            .setArtist("Una voz de fe, enseñanza y esperanza")
                                            .build()
                                    ).build()
                            )
                            controller.prepare()
                        }
                        controller.play()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        mediaController?.release()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onDestroy()
    }
}

@Composable
private fun RadioHome(isPlaying: Boolean, onPlayPause: () -> Unit) {
    val context = LocalContext.current
    var showComments by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().background(Navy).padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_faro),
                contentDescription = "Logo de Faro Encendido",
                modifier = Modifier.size(width = 150.dp, height = 112.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text("RADIO FARO ENCENDIDO", color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("Una voz de fe, enseñanza y esperanza", color = Gold, fontSize = 13.sp,
                textAlign = TextAlign.Center)
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp)) {
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF2D8A58)))
                Spacer(Modifier.width(8.dp))
                Text("SEÑAL EN VIVO", color = Color(0xFF26764B), fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(14.dp))
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Navy, shadowElevation = 3.dp) {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (isPlaying) "Ahora estás escuchando" else "Conéctate con nosotros",
                            color = Gold, fontSize = 12.sp)
                        Spacer(Modifier.height(5.dp))
                        Text("Radio Faro Encendido", color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(if (isPlaying) "Transmisión en reproducción" else "Himnos, enseñanza y esperanza",
                            color = Color(0xFFD8DDE5), fontSize = 12.sp)
                    }
                    FilledIconButton(onClick = onPlayPause, modifier = Modifier.size(64.dp), shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Gold, contentColor = Navy)) {
                        Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar radio" else "Escuchar radio",
                            modifier = Modifier.size(34.dp))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CONECTA CON RADIO FARO", color = Navy, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.7f)))
            }
            Spacer(Modifier.height(14.dp))

            ActionCard("Comentarios y saludos", "Comparte un mensaje con la comunidad",
                { Icon(Icons.Outlined.Chat, null, tint = Gold, modifier = Modifier.size(23.dp)) }) {
                showComments = true
            }
            ActionCard("WhatsApp", "Comunícate directamente con nosotros",
                { Text("W", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold) }) {
                try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_URL))) }
                catch (_: Exception) {
                    Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
                }
            }
            ActionCard("¿Quiénes somos?", "Conoce la historia y misión de Faro Encendido",
                { Icon(Icons.Outlined.Info, null, tint = Gold, modifier = Modifier.size(23.dp)) }) {
                showAbout = true
            }

            Spacer(Modifier.height(24.dp))
            Text("FARO ENCENDIDO", color = Navy, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(8.dp))
            Text("Una identidad institucional cristiana, con distintas iniciativas y un mismo propósito: servir a Dios y compartir su Palabra.",
                color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Text("© Faro Encendido", color = Muted, fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 22.dp))
    }

    if (showComments) CommentsDialog { showComments = false }
    if (showAbout) AboutDialog { showAbout = false }
}

@Composable
private fun ActionCard(title: String, subtitle: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Surface(onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        color = Color.White,
        shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Navy),
                contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Text("›", color = Gold, fontSize = 25.sp)
        }
    }
}

private data class RadioComment(val id: String, val name: String, val message: String, val date: String)

@Composable
private fun CommentsDialog(onDismiss: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val comments = remember { mutableStateListOf<RadioComment>() }
    var name by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val registration = db.collection("comentarios")
            .orderBy("fecha", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) loadError = true
                else if (snapshot != null) {
                    loadError = false
                    comments.clear()
                    snapshot.documents.forEach { doc ->
                        val date = doc.getTimestamp("fecha")?.toDate()?.let {
                            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(it)
                        } ?: "Recién publicado"
                        comments.add(RadioComment(doc.id, doc.getString("nombre") ?: "Oyente",
                            doc.getString("mensaje") ?: "", date))
                    }
                }
            }
        onDispose { registration.remove() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comentarios y saludos", color = Navy, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 560.dp)) {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 50) name = it },
                    label = { Text("Tu nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(value = message, onValueChange = { if (it.length <= 500) message = it },
                    label = { Text("Escribe tu saludo o comentario") }, modifier = Modifier.fillMaxWidth(),
                    minLines = 2, maxLines = 4)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (name.isBlank() || message.isBlank()) {
                            Toast.makeText(context, "Escribe tu nombre y tu mensaje", Toast.LENGTH_SHORT).show()
                        } else {
                            sending = true
                            db.collection("comentarios").add(
                                hashMapOf("nombre" to name.trim(), "mensaje" to message.trim(),
                                    "fecha" to FieldValue.serverTimestamp())
                            ).addOnSuccessListener {
                                name = ""; message = ""; sending = false
                            }.addOnFailureListener {
                                sending = false
                                Toast.makeText(context, "No se pudo publicar. Inténtalo de nuevo.",
                                    Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !sending && name.isNotBlank() && message.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) { Text(if (sending) "Publicando…" else "Publicar comentario") }

                Spacer(Modifier.height(10.dp))
                Text("Mensajes de la comunidad", color = Navy, fontWeight = FontWeight.SemiBold)
                if (loadError) Text("No se pudieron cargar los comentarios.", color = MaterialTheme.colorScheme.error)
                if (comments.isEmpty() && !loadError) Text("Todavía no hay comentarios. ¡Sé el primero en saludar!",
                    color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 210.dp)) {
                    items(comments, key = { it.id }) { item ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(item.name, color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(item.message, color = Muted, fontSize = 13.sp)
                            Text(item.date, color = Muted, fontSize = 10.sp)
                            HorizontalDivider(color = Gold.copy(alpha = 0.35f))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = Navy) } },
        containerColor = Cream
    )
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Quiénes somos?", color = Navy, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 540.dp).verticalScroll(rememberScrollState())) {
                Image(painter = painterResource(R.drawable.foto_pastoral),
                    contentDescription = "Fotografía pastoral original",
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)))
                Spacer(Modifier.height(12.dp))
                Text(
                    "Faro Encendido nació en el año 2025, bajo la dirección de sus pastores Diego Quezada y Elizabet Ahumada, con el propósito de acercar la academia bíblica y teológica a las comunidades cristianas, promoviendo una formación sólida, accesible y comprometida con las Escrituras. Bajo esta identidad institucional se desarrollan distintas iniciativas que comparten una misma visión: Seminario Faro Encendido, dedicado a la formación y enseñanza bíblica; Publicaciones Faro Encendido, orientado a la elaboración y difusión de recursos de estudio; Revista Camino a Emaús, un espacio de comunicación, reflexión y actualidad cristiana; y ahora Radio Faro Encendido, un medio para compartir enseñanza, fe y esperanza. Aunque cada iniciativa tiene su propia identidad y labor, todas forman parte de un mismo propósito: poner el conocimiento bíblico y teológico al alcance de la iglesia y contribuir a su edificación.",
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = Navy) } },
        containerColor = Cream
    )
}
