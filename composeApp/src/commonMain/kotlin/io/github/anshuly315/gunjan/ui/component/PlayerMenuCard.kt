package io.github.anshuly315.gunjan.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.anshuly315.gunjan.expect.saveImageToDevice
import multiplatform.network.cmptoast.ToastGravity
import multiplatform.network.cmptoast.showToast
import io.github.anshuly315.gunjan.expect.shareImage
import io.github.anshuly315.gunjan.expect.ui.isLyricsBlurSupported
import io.github.anshuly315.gunjan.expect.ui.rememberSaveImagePermission
import io.github.anshuly315.gunjan.expect.ui.toPngByteArray
import io.github.anshuly315.gunjan.ui.icon.Download
import io.github.anshuly315.gunjan.ui.icon.Fullscreen
import io.github.anshuly315.gunjan.ui.icon.Share
import io.github.anshuly315.gunjan.ui.icon.SimpIcons
import io.github.anshuly315.gunjan.ui.theme.appRounded
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One action of the player's menus. [keepsOpen] is for switches such as Like, which show their new state. */
class PlayerMenuItem(
    val icon: ImageVector,
    val text: String,
    val tint: Color? = null,
    val enabled: Boolean = true,
    val keepsOpen: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * The player's ⋮ menu: a card floating over the player, after Poweramp's, coloured by the cover.
 * A phone song, a YouTube song and a station all use it, each with its own [groups]. It follows the
 * app's theme: the cover's colours sit under a dark or a light veil.
 */
@Composable
fun PlayerMenuCard(
    art: @Composable (Modifier) -> Unit,
    title: String,
    subtitle: String,
    detail: String,
    groups: List<List<PlayerMenuItem>>,
    onDismiss: () -> Unit,
) {
    val veil = MaterialTheme.colorScheme.surface
    val light = veil.luminance() > 0.5f
    val ink = if (light) Color(0xFF1A1716) else Color.White
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onDismiss() } }.safeDrawingPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .popIn()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .widthIn(max = 420.dp)
                        .heightIn(max = maxHeight - 24.dp)
                        .clip(appRounded(28.dp))
                        .background(if (light) Color.White else Color(0xFF17130F))
                        .border(1.dp, ink.copy(alpha = 0.14f), appRounded(28.dp))
                        // A tap on the card's own empty space is not a tap outside it.
                        .pointerInput(Unit) { detectTapGestures { } },
            ) {
                // The cover, far out of focus. Without blur (before Android 12) the card stays plain:
                // a sharp picture behind the words would be unreadable.
                if (isLyricsBlurSupported()) {
                    Box(Modifier.matchParentSize().graphicsLayer { scaleX = 1.5f; scaleY = 1.5f }.blur(48.dp)) { art(Modifier.fillMaxSize()) }
                    Box(Modifier.matchParentSize().background((if (light) Color.White else Color(0xFF0E0B0D)).copy(alpha = if (light) 0.74f else 0.56f)))
                }
                Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        art(Modifier.size(72.dp).clip(appRounded(14.dp)))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, color = ink, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (subtitle.isNotBlank()) Text(subtitle, color = ink.copy(alpha = 0.78f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (detail.isNotBlank()) Text(detail, color = ink.copy(alpha = 0.78f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    groups.filter { it.isNotEmpty() }.forEach { group ->
                        Box(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.14f)))
                        Column(Modifier.padding(vertical = 2.dp)) {
                            group.chunked(2).forEach { line ->
                                Row(Modifier.fillMaxWidth()) {
                                    line.forEach { MenuRow(it, ink, Modifier.weight(1f), onDismiss) }
                                    if (line.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(
    item: PlayerMenuItem,
    ink: Color,
    modifier: Modifier,
    onDismiss: () -> Unit,
) {
    // The tints are pastels made for dark cards; on a light one they are deepened to stay readable.
    val tint = item.tint?.let { if (ink.luminance() < 0.5f) androidx.compose.ui.graphics.lerp(it, Color.Black, 0.3f) else it }
    val color = (tint ?: ink).copy(alpha = if (item.enabled) 1f else 0.38f)
    Row(
        modifier =
            modifier
                .heightIn(min = 44.dp)
                .clip(appRounded(12.dp))
                .clickable(enabled = item.enabled) {
                    if (!item.keepsOpen) onDismiss()
                    item.onClick()
                }.padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(item.icon, null, tint = color, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(item.text, color = color, fontSize = 14.sp, lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Eases a pop-up in from slightly small, once. */
@Composable
private fun Modifier.popIn(from: Float = 0.92f): Modifier {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 500f)) }
    return graphicsLayer {
        val s = from + (1f - from) * shown.value
        scaleX = s
        scaleY = s
        alpha = shown.value.coerceIn(0f, 1f)
    }
}

/**
 * Holding the cover: it lifts off the page with what can be done with the picture itself, plus
 * [groups] for the song it belongs to. [picture] is null when the song has none ([fallback] shows).
 */
@Composable
fun CoverMenu(
    picture: ImageBitmap?,
    fallback: @Composable (Modifier) -> Unit,
    title: String,
    coverItems: List<PlayerMenuItem>,
    groups: List<List<PlayerMenuItem>>,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var fullScreen by remember { mutableStateOf(false) }
    val fileName = remember(title) { title.filter { it.isLetterOrDigit() || it == ' ' }.trim().take(60).ifBlank { "Cover" } + ".png" }

    fun withPicture(block: suspend (ByteArray?) -> Unit) {
        val p = picture ?: return
        scope.launch { block(withContext(Dispatchers.Default) { p.toPngByteArray() }) }
    }
    val savePermission =
        rememberSaveImagePermission { granted ->
            if (!granted) {
                showToast("Permission to save pictures was not given", ToastGravity.Bottom)
            } else {
                withPicture { bytes ->
                    val ok = bytes != null && saveImageToDevice(bytes, fileName)
                    showToast(if (ok) "Picture saved to your gallery" else "Could not save the picture", ToastGravity.Bottom)
                    if (ok) onDismiss()
                }
            }
        }
    if (fullScreen && picture != null) {
        FullScreenPicture(picture, title) { fullScreen = false }
        return
    }
    val pictureItems =
        if (picture == null) {
            emptyList()
        } else {
            listOf(
                PlayerMenuItem(SimpIcons.Fullscreen, "View full screen", keepsOpen = true) { fullScreen = true },
            ) + coverItems +
                listOf(
                    PlayerMenuItem(SimpIcons.Download, "Save picture", keepsOpen = true) { savePermission.requestIfNeeded() },
                    PlayerMenuItem(SimpIcons.Share, "Share picture", keepsOpen = true) {
                        withPicture { bytes ->
                            if (bytes == null || !shareImage(bytes, fileName, "Share picture")) {
                                showToast("Could not share the picture", ToastGravity.Bottom)
                            }
                        }
                    },
                )
        }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onDismiss() } }) {
            if (isLyricsBlurSupported() && picture != null) {
                Image(picture, null, Modifier.fillMaxSize().graphicsLayer { scaleX = 1.3f; scaleY = 1.3f }.blur(60.dp), contentScale = ContentScale.Crop)
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)))
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
                val side = minOf(maxWidth - 88.dp, maxHeight * 0.42f, 340.dp)
                Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp).popIn(0.88f)) {
                    val shape = appRounded(26.dp)
                    val cover = Modifier.size(side).shadow(24.dp, shape).clip(shape)
                    if (picture != null) {
                        Image(picture, "Cover", cover.clickable(onClickLabel = "View full screen") { fullScreen = true }, contentScale = ContentScale.Crop)
                    } else {
                        fallback(cover)
                    }
                    Spacer(Modifier.height(18.dp))
                    Column(
                        Modifier
                            .width(side)
                            .clip(shape)
                            .background(Color(0xF0302A2A))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        (listOf(coverItems.takeIf { picture == null } ?: pictureItems) + groups).filter { it.isNotEmpty() }.forEachIndexed { i, group ->
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.14f)))
                            group.forEach { MenuRow(it, Color.White, Modifier.fillMaxWidth(), onDismiss) }
                        }
                    }
                }
            }
        }
    }
}

/** The picture alone on black: pinch to zoom, drag to move, tap or Back to close. */
@Composable
private fun FullScreenPicture(
    picture: ImageBitmap,
    title: String,
    onClose: () -> Unit,
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        var zoom by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        val transform =
            rememberTransformableState { z, pan, _ ->
                zoom = (zoom * z).coerceIn(1f, 5f)
                offset = if (zoom == 1f) Offset.Zero else offset + pan
            }
        Box(
            Modifier.fillMaxSize().background(Color.Black).transformable(transform).pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        zoom = if (zoom > 1f) 1f else 2.5f
                        offset = Offset.Zero
                    },
                    onTap = { onClose() },
                )
            },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                picture,
                title,
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    // Never dragged further than the zoomed picture's own edge.
                    val maxX = size.width * (zoom - 1f) / 2f
                    val maxY = size.height * (zoom - 1f) / 2f
                    translationX = offset.x.coerceIn(-maxX, maxX)
                    translationY = offset.y.coerceIn(-maxY, maxY)
                },
                contentScale = ContentScale.Fit,
            )
        }
    }
}
