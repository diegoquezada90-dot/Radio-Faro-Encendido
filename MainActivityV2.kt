
package cl.faroencendido.radio

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

private const val STREAM_URL = "https://streampanel.online/8726/stream"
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
                RadioHome(
                    isPlaying = playing,
                    onPlayPause = {
                        val c = mediaController ?: return@RadioHome
                        if (c.isPlaying) c.pause() else {
                            if (c.mediaItemCount == 0) {
                                c.setMediaItem(
                                    MediaItem.Builder().setUri(STREAM_URL)
                                        .setMediaMetadata(
                                            androidx.media3.common.MediaMetadata.Builder()
                                                .setTitle("Radio Faro Encendido")
                                                .setArtist("Una voz de fe, enseñanza y esperanza")
                                                .build()
                                        ).build()
                                )
                                c.prepare()
                            }
                            c.play()
                        }
                    }
                )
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
    var expandedSection by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState())
    ) {
        // Encabezado sobrio: logo contenido y jerarquía tipográfica.
        Column(
            modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_faro),
                contentDescription = "Seminario Faro Encendido",
                modifier = Modifier.size(width = 156.dp, height = 116.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "RADIO FARO ENCENDIDO",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "Una voz de fe, enseñanza y esperanza",
                color = Gold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF2D8A58)))
                Spacer(Modifier.width(7.dp))
                Text("SEÑAL EN VIVO", color = Color(0xFF26764B), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(13.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Navy,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Ahora estás escuchando", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text("Radio Faro Encendido", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            if (isPlaying) "Transmisión en reproducción" else "Himnos, enseñanza y esperanza",
                            color = Color(0xFFD8DDE5), fontSize = 11.sp
                        )
                    }
                    FilledIconButton(
                        onClick = onPlayPause,
                        modifier = Modifier.size(58.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Gold,
                            contentColor = Navy
                        )
                    ) {
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar radio" else "Escuchar radio",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("FARO ENCENDIDO", color = Navy, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.65f)))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Una identidad, distintas iniciativas y un mismo propósito: servir a Dios y compartir su Palabra.",
                color = Muted, fontSize = 12.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(13.dp))

            InitiativeRow(
                title = "Seminario Faro Encendido",
                subtitle = "Formación y enseñanza bíblica",
                icon = { Icon(Icons.Outlined.School, null, tint = Gold, modifier = Modifier.size(21.dp)) },
                expanded = expandedSection == "seminario",
                onClick = { expandedSection = if (expandedSection == "seminario") null else "seminario" },
                detail = "Un espacio de formación cristiana dedicado al estudio responsable de las Escrituras y a la preparación de la iglesia."
            )
            InitiativeRow(
                title = "Publicaciones Faro Encendido",
                subtitle = "Libros y recursos de estudio",
                icon = { Icon(Icons.Outlined.Book, null, tint = Gold, modifier = Modifier.size(21.dp)) },
                expanded = expandedSection == "publicaciones",
                onClick = { expandedSection = if (expandedSection == "publicaciones") null else "publicaciones" },
                detail = "Materiales de enseñanza, reflexión y formación bíblica para las comunidades cristianas."
            )
            InitiativeRow(
                title = "Camino a Emaús",
                subtitle = "Revista cristiana",
                icon = { Icon(Icons.Outlined.MenuBook, null, tint = Gold, modifier = Modifier.size(21.dp)) },
                expanded = expandedSection == "emaus",
                onClick = { expandedSection = if (expandedSection == "emaus") null else "emaus" },
                detail = "Revista cristiana con contenidos de evangelismo, memorias, teología, noticias y vida de la iglesia."
            )

            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text("NUESTRA IDENTIDAD", color = Navy, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Faro Encendido es una identidad institucional cristiana desde la cual nacen y se desarrollan iniciativas orientadas a la enseñanza bíblica, la formación cristiana, la comunicación y la proclamación del evangelio.",
                        color = Muted, fontSize = 11.sp, lineHeight = 17.sp
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "Conoce nuestra historia",
                        color = Navy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            expandedSection = if (expandedSection == "identidad") null else "identidad"
                        }
                    )
                    if (expandedSection == "identidad") {
                        Spacer(Modifier.height(10.dp))
                        Image(
                            painter = painterResource(R.drawable.foto_pastoral),
                            contentDescription = "Fotografía pastoral",
                            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Faro Encendido: una identidad, distintas iniciativas y un mismo propósito: servir a Dios y compartir su Palabra.",
                            color = Navy, fontSize = 11.sp, lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Text(
            "© Faro Encendido",
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 18.dp)
        )
    }
}

@Composable
private fun InitiativeRow(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    expanded: Boolean,
    onClick: () -> Unit,
    detail: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Navy),
                    contentAlignment = Alignment.Center
                ) { icon() }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = Navy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, color = Muted, fontSize = 10.sp)
                }
                Text(if (expanded) "−" else "+", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Medium)
            }
            if (expanded) {
                Spacer(Modifier.height(9.dp))
                Text(detail, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}
