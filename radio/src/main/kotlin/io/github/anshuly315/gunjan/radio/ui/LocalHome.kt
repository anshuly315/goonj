package io.github.anshuly315.gunjan.radio.ui

import io.github.anshuly315.gunjan.radio.ui.icons.Check
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistAdd
import io.github.anshuly315.gunjan.radio.ui.icons.GraphicEq
import io.github.anshuly315.gunjan.radio.ui.icons.PlaylistPlay
import io.github.anshuly315.gunjan.radio.ui.icons.Piano
import io.github.anshuly315.gunjan.radio.ui.icons.CalendarMonth
import io.github.anshuly315.gunjan.radio.ui.icons.HistoryEdu
import io.github.anshuly315.gunjan.radio.ui.icons.History
import io.github.anshuly315.gunjan.radio.ui.icons.ExpandMore
import io.github.anshuly315.gunjan.radio.ui.icons.ArtistOutline
import io.github.anshuly315.gunjan.radio.ui.icons.Artist
import io.github.anshuly315.gunjan.radio.ui.icons.AlbumOutline
import io.github.anshuly315.gunjan.radio.ui.icons.Audiotrack
import io.github.anshuly315.gunjan.radio.ui.icons.Category
import io.github.anshuly315.gunjan.radio.ui.icons.MusicNote
import io.github.anshuly315.gunjan.radio.ui.icons.Album
import io.github.anshuly315.gunjan.radio.ui.icons.Person
import io.github.anshuly315.gunjan.radio.ui.icons.Folder
import androidx.compose.material3.Icon
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import io.github.anshuly315.gunjan.radio.local.LocalAlbum
import io.github.anshuly315.gunjan.radio.local.LocalArtist
import io.github.anshuly315.gunjan.radio.local.splitArtists
import io.github.anshuly315.gunjan.radio.local.LocalLibrary
import io.github.anshuly315.gunjan.radio.local.LocalPlayer
import io.github.anshuly315.gunjan.radio.local.LocalPlaylist
import io.github.anshuly315.gunjan.radio.local.LocalSong
import io.github.anshuly315.gunjan.radio.local.PlayStats
import io.github.anshuly315.gunjan.radio.local.SmartMix
import io.github.anshuly315.gunjan.radio.local.toAlbums
import io.github.anshuly315.gunjan.radio.local.albumOrder
import io.github.anshuly315.gunjan.radio.local.toArtists
import io.github.anshuly315.gunjan.radio.ui.icons.ArrowBack
import io.github.anshuly315.gunjan.radio.ui.icons.Delete
import io.github.anshuly315.gunjan.radio.ui.icons.Favorite
import io.github.anshuly315.gunjan.radio.ui.icons.FavoriteBorder
import io.github.anshuly315.gunjan.radio.ui.icons.LocalIcons
import io.github.anshuly315.gunjan.radio.ui.icons.MoreHoriz
import io.github.anshuly315.gunjan.radio.ui.icons.PlayArrow
import io.github.anshuly315.gunjan.radio.ui.icons.QueueMusic
import io.github.anshuly315.gunjan.radio.ui.icons.Settings
import io.github.anshuly315.gunjan.radio.ui.icons.Shuffle
import io.github.anshuly315.gunjan.radio.ui.mixart.MixArtwork
import io.github.anshuly315.gunjan.radio.ui.mixart.MixBanner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics

/** Where the Local tab is. Pages stack, so Back goes up one level. */
internal sealed interface LPage {
    data object Home : LPage
    data object Songs : LPage
    data object Albums : LPage
    data object Artists : LPage
    data object Playlists : LPage
    data object Favourites : LPage
    data object Recent : LPage
    data class Mix(val key: String) : LPage
    data class Album(val id: Long) : LPage
    data class Artist(val name: String) : LPage
    data class Playlist(val id: String) : LPage
    data object Folders : LPage
    data class Folder(val path: String) : LPage
    data object Genres : LPage
    data class Genre(val name: String) : LPage
    data class Groups(val kind: io.github.anshuly315.gunjan.radio.local.GroupKind) : LPage
    data class Group(val kind: io.github.anshuly315.gunjan.radio.local.GroupKind, val name: String) : LPage
}

private fun groupLook(kind: io.github.anshuly315.gunjan.radio.local.GroupKind): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> =
    when (kind) {
        io.github.anshuly315.gunjan.radio.local.GroupKind.Years -> LocalIcons.CalendarMonth to Color(0xFF9FD8FF)
        io.github.anshuly315.gunjan.radio.local.GroupKind.Composers -> LocalIcons.HistoryEdu to Color(0xFFE8C07D)
        io.github.anshuly315.gunjan.radio.local.GroupKind.AlbumArtists -> LocalIcons.Person to Color(0xFFB5E36B)
    }

/** One folder of the phone and the songs in it. */
internal data class LocalFolderGroup(val path: String, val songs: List<LocalSong>) {
    val name: String get() = folderName(path)
    val albums: Int get() = songs.map { it.albumId }.distinct().size
}

private fun fmt(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}


/** The redesigned Local tab: smart-mix hero, shelves, then Songs / Albums / Artists / Playlists / Favourites pages. */
@Composable
@OptIn(ExperimentalFoundationApi::class)
internal fun LocalHome(
    all: List<LocalSong>,
    mixes: List<SmartMix>,
    player: LocalPlayer,
    bottomPadding: Dp,
    onVybe: () -> Unit,
    sortLabel: String,
    sorter: (List<LocalSong>) -> List<LocalSong>,
    sortMenu: @Composable () -> Unit,
    onDeleted: (Set<Long>) -> Unit = {},
    onHideFolder: (String) -> Unit = {},
    onRescanFolder: (String) -> Unit = {},
    onChooseFolders: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var moreChips by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val library = remember { LocalLibrary.get(context) }
    val stats = remember { PlayStats(context) }
    val favIds by library.favourites.collectAsState()
    val playlists by library.playlists.collectAsState()
    val stack = remember { mutableStateListOf<LPage>(LPage.Home) }
    val lastDepth = remember { androidx.compose.runtime.mutableIntStateOf(1) }
    val page = stack.last()
    // The tapped shortcut's circle (window bounds), flying up to become the next page's header.
    val flight = remember { TileFlight() }
    val badge = remember(page) { headerBadgeFor(page) }
    var hostPos by remember { mutableStateOf(Offset.Zero) }
    BackHandler(enabled = stack.size > 1) { stack.removeAt(stack.lastIndex) }
    // "Go to album / artist / folder" from the Now Playing menu lands here.
    val navRequest by LocalNav.request.collectAsState()
    androidx.compose.runtime.LaunchedEffect(navRequest) {
        val target = navRequest ?: return@LaunchedEffect
        LocalNav.request.value = null
        stack.add(
            when (target) {
                is LocalNavTarget.Album -> LPage.Album(target.id)
                is LocalNavTarget.Artist -> LPage.Artist(target.name)
                is LocalNavTarget.Folder -> LPage.Folder(target.path)
                LocalNavTarget.Folders -> LPage.Folders
            },
        )
    }
    val byId = remember(all) { all.associateBy { it.id } }
    val albums = remember(all) { all.toAlbums() }
    val artists = remember(all) { all.toArtists() }
    val favourites = remember(all, favIds) { all.filter { it.id in favIds } }
    val recent = remember(all, page) { all.filter { stats.lastPlayed(it.id) > 0 }.sortedByDescending { stats.lastPlayed(it.id) }.take(40) }
    fun play(list: List<LocalSong>, i: Int, name: String) { scope.launch { player.play(list, i, name) } }
    fun go(p: LPage) { stack.add(p) }
    val folders = remember(all) { all.groupBy { it.folder }.map { (f, s) -> LocalFolderGroup(f, s.sortedBy { it.title.lowercase() }) }.sortedBy { it.name.lowercase() } }
    val genres = remember(all) { all.filter { !it.genre.isNullOrBlank() }.groupBy { it.genre!!.trim() }.toList().sortedByDescending { it.second.size } }
    val extraGroups = remember(all) { io.github.anshuly315.gunjan.radio.local.GroupKind.values().associateWith { it.groups(all) } }
    val actions = remember(all, library, player) {
        LocalActions(
            library = library,
            all = all,
            play = ::play,
            playNext = { songs -> scope.launch { player.playNext(songs) } },
            addToQueue = { songs -> scope.launch { player.addToQueue(songs) } },
            playOnRepeat = { songs, name -> scope.launch { player.playOnRepeat(songs, name) } },
            openAlbum = { go(LPage.Album(it)) },
            openArtist = { go(LPage.Artist(splitArtists(it).first())) },
            openFolder = { go(LPage.Folder(it)) },
            hideFolder = { f -> if (stack.lastOrNull() == LPage.Folder(f)) stack.removeAt(stack.lastIndex); onHideFolder(f) },
            rescanFolder = onRescanFolder,
            chooseFolders = onChooseFolders,
            songEdited = player::refresh,
        )
    }
    fun back() { stack.removeAt(stack.lastIndex) }
    fun songsOf(p: LocalPlaylist) = p.songIds.mapNotNull { byId[it] }
    var query by remember { mutableStateOf("") }
    val viewPrefs = remember { context.getSharedPreferences("local_view", android.content.Context.MODE_PRIVATE) }
    // Each kind of list keeps its own pinch level: songs read well as a list, albums as a grid.
    val level = remember { mutableIntStateOf(viewPrefs.getInt("level", 2).coerceIn(0, LEVEL_MAX)) }
    fun setLevel(l: Int) { level.intValue = l; viewPrefs.edit().putInt("level", l).apply() }
    // Every section page opens in the same grid (pinch to change it, which is remembered per page).
    val albumLevel = remember { mutableIntStateOf(viewPrefs.getInt("level_albums", 4).coerceIn(0, LEVEL_MAX)) }
    fun setAlbumLevel(l: Int) { albumLevel.intValue = l; viewPrefs.edit().putInt("level_albums", l).apply() }
    val artistLevel = remember { mutableIntStateOf(viewPrefs.getInt("level_artists", 4).coerceIn(0, LEVEL_MAX)) }
    fun setArtistLevel(l: Int) { artistLevel.intValue = l; viewPrefs.edit().putInt("level_artists", l).apply() }
    val playlistLevel = remember { mutableIntStateOf(viewPrefs.getInt("level_playlists", 4).coerceIn(0, LEVEL_MAX)) }
    fun setPlaylistLevel(l: Int) { playlistLevel.intValue = l; viewPrefs.edit().putInt("level_playlists", l).apply() }
    val folderLevel = remember { mutableIntStateOf(viewPrefs.getInt("level_folders", 4).coerceIn(0, LEVEL_MAX)) }
    fun setFolderLevel(l: Int) { folderLevel.intValue = l; viewPrefs.edit().putInt("level_folders", l).apply() }
    val genreLevel = remember { mutableIntStateOf(viewPrefs.getInt("level_genres", 4).coerceIn(0, LEVEL_MAX)) }
    val gridOpen = remember { mutableStateOf(viewPrefs.getBoolean("grid_open", true)) }
    val tileOrder = remember { mutableStateOf(TileOrder.load(viewPrefs, "tile_order")) }
    val arranging = remember { mutableStateOf(false) }
    fun setGenreLevel(l: Int) { genreLevel.intValue = l; viewPrefs.edit().putInt("level_genres", l).apply() }
    val groupLevels = remember { io.github.anshuly315.gunjan.radio.local.GroupKind.values().associateWith { k -> mutableIntStateOf(viewPrefs.getInt("level_" + k.name.lowercase(), 4).coerceIn(0, LEVEL_MAX)) } }
    fun setGroupLevel(k: io.github.anshuly315.gunjan.radio.local.GroupKind, l: Int) { groupLevels.getValue(k).intValue = l; viewPrefs.edit().putInt("level_" + k.name.lowercase(), l).apply() }

    ProvideLocalDeleter(library, { ids -> player.removeFromQueue(ids); onDeleted(ids) }) {
    CompositionLocalProvider(LocalActionsLocal provides actions, LocalHeaderBadge provides badge, LocalTileFlight provides flight) {
    Box(Modifier.fillMaxSize().onGloballyPositioned { hostPos = it.positionInWindow() }) {
    // One transition for every section page: forward slides in from the right with a fade, back
    // returns the other way, the same whether it is Songs, Albums or Folders.
    val depth = stack.size
    androidx.compose.animation.AnimatedContent(
        targetState = page,
        modifier = Modifier.unfurl(flight),
        transitionSpec = {
            if (flight.start != null) {
                return@AnimatedContent androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(120))
                    .togetherWith(androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(90)))
            }
            val forward = depth >= lastDepth.intValue
            val dir = if (forward) 1 else -1
            (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220)) +
                androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(280)) { it / 6 * dir })
                .togetherWith(
                    androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(160)) +
                        androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(280)) { -it / 8 * dir },
                )
        },
        label = "localPage",
    ) { page ->
    SideEffect { lastDepth.intValue = depth }
    when (page) {
        LPage.Home -> {
            // Pinching anywhere on Local home switches the Tracks section's view (same level as the
            // Songs page); the shelves above keep their own layout.
            val columnScale = gridColumnScale()
            LazyColumn(Modifier.fillMaxSize().pinchLevel(level, ::setLevel), contentPadding = PaddingValues(bottom = bottomPadding)) {
                item {
                    MyMusicTitle(remember(all, albums) { librarySummary(all, albums.size) }) { sortMenu() }
                    // With Khoj at the top of the tab, library search lives there.
                    if (LocalKhojBar.current == null) {
                        Box(Modifier.padding(horizontal = 20.dp)) { SearchBox(query, { query = it }, "Search songs, albums, artists") {} }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                if (query.isNotBlank()) {
                    val q = query.trim().lowercase()
                    val hits = all.filter { it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) || it.album.lowercase().contains(q) }
                    item { Heading("${songsLabel(hits.size)}") }
                    itemsIndexed(hits) { i, s -> SongRow(s, library, favIds, playlists, hits, onClick = { play(hits, i, "Search") }) }
                    return@LazyColumn
                }
                if (recent.isNotEmpty()) item {
                    LastPlayedCard(recent.first(), onPlay = { play(recent, 0, "Recently played") }, onShuffleAll = { play(all.shuffled(), 0, "My Music") })
                    Spacer(Modifier.height(20.dp))
                }
                item {
                    // The same glass tile grid as Radio's, each section in its own colour.
                    val tiles = buildList {
                            add(QuickTile("Songs", Color(0xFF6EE7C8), IconGlyph(LocalIcons.Audiotrack)) { go(LPage.Songs) })
                            add(QuickTile("Albums", Color(0xFFFFB86B), IconGlyph(LocalIcons.Album)) { go(LPage.Albums) })
                            add(QuickTile("Artists", Color(0xFF8EC5FF), IconGlyph(LocalIcons.Artist)) { go(LPage.Artists) })
                            if (genres.isNotEmpty()) add(QuickTile("Genres", Color(0xFFC9A2FF), IconGlyph(LocalIcons.Piano)) { go(LPage.Genres) })
                            // Shown only when some file carries the tag, as Genres is.
                            // Composers has no tile (Anshul, 2026-12-19); its page stays for later.
                            extraGroups.forEach { (k, g) ->
                                if (g.isNotEmpty() && k != io.github.anshuly315.gunjan.radio.local.GroupKind.Composers) {
                                    val (icon, tint) = groupLook(k)
                                    add(QuickTile(k.title, tint, IconGlyph(icon)) { go(LPage.Groups(k)) })
                                }
                            }
                            add(QuickTile("Playlists", Color(0xFF7FD6A5), IconGlyph(LocalIcons.PlaylistPlay)) { go(LPage.Playlists) })
                            add(QuickTile("Favourites", Color(0xFFFF8FB1), IconGlyph(LocalIcons.Favorite)) { go(LPage.Favourites) })
                            // Always there, so a new library's grid is the same set of tiles (9 fell into an uneven 5 + 4).
                            add(QuickTile("Recent", Color(0xFF7FC8E8), IconGlyph(LocalIcons.History)) { go(LPage.Recent) })
                            // Tap opens the Folders page; a long press opens the folder picker, as the old pill did.
                            add(QuickTile("Folders", Color(0xFFFFD36B), IconGlyph(LocalIcons.Folder), onLongClick = onChooseFolders) { go(LPage.Folders) })
                            // No Vybe tile: mood search in the Khoj bar is Vybe, and its one-time setup is there.
                        }
                    // Rows of four when that comes out even, else rows of five (ten tiles = two rows of five).
                    val columns = if (tiles.size % 4 == 0) 4 else 5
                    val ordered = TileOrder.apply(tiles, tileOrder.value) { it.label }
                    // Folds to its first row (the choice is kept); arranging always shows them all.
                    QuickTileGrid(
                        if (gridOpen.value || arranging.value) ordered else ordered.take(columns),
                        columns,
                        arranging = arranging.value,
                        onMove = { from, to ->
                            tileOrder.value = TileOrder.move(ordered.map { it.label }, from, to)
                            TileOrder.save(viewPrefs, "tile_order", tileOrder.value)
                        },
                        onArrange = { arranging.value = true },
                    )
                    ArrangeFooter(arranging.value, { arranging.value = it }) {
                        if (tiles.size > columns) {
                            Row(
                                Modifier.clip(RoundedCornerShape(50))
                                    .clickable { gridOpen.value = !gridOpen.value; viewPrefs.edit().putBoolean("grid_open", gridOpen.value).apply() }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(if (gridOpen.value) "Show less" else "Show all ${tiles.size}", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(4.dp))
                                Icon(LocalIcons.ExpandMore, null, tint = Muted, modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = if (gridOpen.value) 180f else 0f })
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }
                if (mixes.isNotEmpty()) item {
                    Heading("Made for you")
                    MixHero(mixes, onOpen = { go(LPage.Mix(it.key)) }, onPlay = { play(it.songs, 0, it.title) })
                    Spacer(Modifier.height(16.dp))
                }
                if (recent.size > 1) item {
                    // The latest song is already the card at the top; this shelf carries on from the one before.
                    Shelf("Recently played", { go(LPage.Recent) }) {
                        itemsIndexed(recent.drop(1).take(15)) { i, s ->
                            Tile({ LocalArt(s, Modifier.fillMaxWidth().aspectRatio(1f), 18.dp) }, s.title, s.artist, { o, c -> SongMenu(s, o, c, library, favIds, playlists, recent) }, onClick = { play(recent, i + 1, "Recently played") })
                        }
                    }
                }
                if (artists.isNotEmpty()) item {
                    val top = remember(artists, recent) { artists.sortedByDescending { a -> a.songs.sumOf { stats.count(it.id) } * 1000 + a.songs.size }.take(15) }
                    Heading("Your artists") { go(LPage.Artists) }
                    ArtistCircles(top) { go(LPage.Artist(it.name)) }
                    Spacer(Modifier.height(22.dp))
                }
                val mostPlayed = all.map { it to stats.count(it.id) }.filter { it.second > 0 }.sortedByDescending { it.second }.take(5)
                if (mostPlayed.isNotEmpty()) item {
                    Heading("Most played")
                    MostPlayedCard(mostPlayed, onPlay = { i -> play(mostPlayed.map { it.first }, i, "Most played") })
                    Spacer(Modifier.height(22.dp))
                }
                item {
                    Shelf("Playlists", { go(LPage.Playlists) }) {
                        item { NewTile(Modifier.width(140.dp)) { go(LPage.Playlists) } }
                        items(playlists, key = { it.id }) { p -> PlaylistTile(p, ::songsOf, Modifier.width(140.dp), { o, c -> PlaylistMenu(o, c, p, songsOf(p), library, ::play) }) { go(LPage.Playlist(p.id)) } }
                    }
                }
                if (albums.isNotEmpty()) item {
                    val newest = albums.sortedByDescending { a -> a.songs.maxOf { it.addedAt } }.take(15)
                    Shelf("Recently added albums", { go(LPage.Albums) }) {
                        items(newest, key = { it.albumId }) { a -> AlbumTile(a, Modifier.width(140.dp), { o, c -> GroupMenu(o, c, a.songs, a.title, library, playlists, ::play, subtitle = a.artist, artist = a.artist) }) { go(LPage.Album(a.albumId)) } }
                    }
                }
                if (favourites.isNotEmpty()) item {
                    Shelf("Favourites", { go(LPage.Favourites) }) {
                        itemsIndexed(favourites.take(15)) { i, s ->
                            Tile({ LocalArt(s, Modifier.fillMaxWidth().aspectRatio(1f), 14.dp) }, s.title, s.artist, { o, c -> SongMenu(s, o, c, library, favIds, playlists, favourites) }, onClick = { play(favourites, i, "Favourites") })
                        }
                    }
                }
                val sorted = sorter(all)
                item {
                    Heading("All songs · ${songsLabel(sorted.size)}")
                    PlayShuffleButtons(onPlay = { play(sorted, 0, "My Music") }, onShuffle = { play(sorted.shuffled(), 0, "My Music") })
                    Spacer(Modifier.height(12.dp))
                }
                pinchItems(
                    items = sorted,
                    level = level.intValue,
                    title = { it.title },
                    subtitle = { it.artist + if (it.album.isNotBlank()) " · ${it.album}" else "" },
                    art = { s, m, c -> LocalArt(s, m, c) },
                    trailing = { s -> if (s.id in favIds) Text("♥", color = Color(0xFFFF8FB1), fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { contentDescription = "Favourite" }.padding(horizontal = 8.dp)) },
                    menu = { s, open, close -> SongMenu(s, open, close, library, favIds, playlists, sorted) },
                    columnScale = columnScale,
                    moreButton = true,
                    onClick = { i -> play(sorted, i, "My Music") },
                )
            }
        }
        LPage.Songs -> {
            val sorted = sorter(all)
            SongListPage("Songs", "${songsLabel(all.size)}", sorted, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, "My Music")
        }
        LPage.Favourites -> SongListPage("Favourites", "${songsLabel(favourites.size)}", favourites, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, "Favourites", emptyTitle = "No favourites yet", emptyText = "Tap ♡ on any song, here or in the player, and it lands on this page.", emptyIcon = LocalIcons.Favorite, emptyTint = Color(0xFFFF8FB1))
        LPage.Recent -> SongListPage("Recently played", "${songsLabel(recent.size)}", recent, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, "Recently played", emptyTitle = "Nothing played yet", emptyText = "Songs you play from your phone show up here, newest first.", emptyIcon = LocalIcons.History, emptyTint = Color(0xFF7FC8E8))
        is LPage.Mix -> {
            val m = mixes.firstOrNull { it.key == page.key }
            SongListPage(m?.title ?: "Mix", "${songsLabel(m?.songs?.size ?: 0)}", m?.songs.orEmpty(), library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, m?.title ?: "Mix", mixKey = page.key)
        }
        is LPage.Album -> {
            val a = albums.firstOrNull { it.albumId == page.id }
            if (a == null) { LaunchedEffect(Unit) { back() } } else AlbumPage(a, library, favIds, playlists, bottomPadding, ::back)
        }
        is LPage.Artist -> {
            val a = artists.firstOrNull { it.name.equals(page.name, ignoreCase = true) }
            SongListPage(
                a?.name ?: "Artist", "${songsLabel(a?.songs?.size ?: 0)} · ${albumsLabel(a?.albums ?: 0)}", a?.songs.orEmpty().sortedBy { it.title.lowercase() }, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, a?.name ?: "Artist",
                art = a?.songs?.firstOrNull(),
                menu = if (a != null) { o, c -> GroupMenu(o, c, a.songs, a.name, library, playlists, ::play) } else null,
            )
        }
        is LPage.Playlist -> {
            val p = playlists.firstOrNull { it.id == page.id }
            if (p == null) { LaunchedEffect(Unit) { back() } } else {
                PlaylistPage(p, songsOf(p), library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play)
            }
        }
        LPage.Albums -> Column(Modifier.fillMaxSize()) {
            PageHeader("Albums", ::back)
            PinchCollection(
                items = albums, level = albumLevel, bottomPadding = bottomPadding, onLevel = ::setAlbumLevel,
                title = { it.title }, subtitle = { it.artist },
                art = { a, m, c -> LocalArt(a.songs.first(), m, c) },
                menu = { a, o, c -> GroupMenu(o, c, a.songs, a.title, library, playlists, ::play, subtitle = a.artist, artist = a.artist) },
                onClick = { go(LPage.Album(albums[it].albumId)) },
            )
        }
        LPage.Artists -> Column(Modifier.fillMaxSize()) {
            PageHeader("Artists", ::back)
            PinchCollection(
                items = artists, level = artistLevel, bottomPadding = bottomPadding, onLevel = ::setArtistLevel,
                title = { it.name }, subtitle = { "${songsLabel(it.songs.size)} · ${albumsLabel(it.albums)}" },
                art = { a, m, c -> LocalArt(a.songs.first(), m, c) },
                menu = { a, o, c -> GroupMenu(o, c, a.songs, a.name, library, playlists, ::play) },
                onClick = { go(LPage.Artist(artists[it].name)) },
            )
        }
        LPage.Playlists -> {
            var creating by remember { mutableStateOf(false) }
            if (creating) NameDialog("New playlist", "", "Create", { creating = false }) { n -> val p = library.createPlaylist(n); creating = false; go(LPage.Playlist(p.id)) }
            Column(Modifier.fillMaxSize()) {
                PageHeader("Playlists", ::back) {
                    // The empty state carries its own Create button; one way to do it at a time.
                    if (playlists.isNotEmpty()) Text("+ New", color = Mint, fontSize = 14.sp, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { creating = true }.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                if (playlists.isEmpty()) {
                    EmptyState(
                        icon = LocalIcons.PlaylistAdd,
                        tint = Color(0xFF7FD6A5),
                        title = "No playlists yet",
                        text = "Make one here, or add songs to a playlist from any song's ⋮ menu.",
                        action = "Create playlist",
                        onAction = { creating = true },
                    )
                }
                PinchCollection(
                    items = playlists, level = playlistLevel, bottomPadding = bottomPadding, onLevel = ::setPlaylistLevel,
                    title = { it.name }, subtitle = { "${songsLabel(it.songIds.size)}" },
                    art = { p, m, _ -> PlaylistArt(p, songsOf(p), m) },
                    menu = { p, o, c -> PlaylistMenu(o, c, p, songsOf(p), library, ::play) },
                    onClick = { go(LPage.Playlist(playlists[it].id)) },
                )
            }
        }
        LPage.Folders -> Column(Modifier.fillMaxSize()) {
            PageHeader("Folders", ::back) {
                IconCircle(LocalIcons.Settings, "Choose folders", onChooseFolders)
            }
            PinchCollection(
                items = folders, level = folderLevel, bottomPadding = bottomPadding, onLevel = ::setFolderLevel,
                title = { it.name }, subtitle = { "${songsLabel(it.songs.size)} · /${it.path}" },
                art = { f, m, c -> LocalArt(f.songs.first(), m, c) },
                menu = { f, o, c -> GroupMenu(o, c, f.songs, f.name, library, playlists, ::play, subtitle = "/" + f.path, folder = f.path) },
                key = { it.path },
                onClick = { go(LPage.Folder(folders[it].path)) },
            )
        }
        is LPage.Folder -> {
            val f = folders.firstOrNull { it.path == page.path }
            if (f == null) { LaunchedEffect(Unit) { back() } } else {
                SongListPage(
                    f.name, "/" + f.path + " · ${songsLabel(f.songs.size)}", f.songs, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, f.name,
                    art = f.songs.firstOrNull(),
                    menu = { o, c -> GroupMenu(o, c, f.songs, f.name, library, playlists, ::play, subtitle = "/" + f.path, folder = f.path) },
                )
            }
        }
        LPage.Genres -> Column(Modifier.fillMaxSize()) {
            PageHeader("Genres", ::back)
            if (genres.isEmpty()) Text("None of your files have a genre tag.", color = Muted, modifier = Modifier.padding(20.dp))
            PinchCollection(
                items = genres, level = genreLevel, bottomPadding = bottomPadding, onLevel = ::setGenreLevel,
                title = { it.first }, subtitle = { "${songsLabel(it.second.size)}" },
                art = { g, m, c -> LocalArt(g.second.first(), m, c) },
                menu = { g, o, c -> GroupMenu(o, c, g.second, g.first, library, playlists, ::play) },
                key = { it.first },
                onClick = { go(LPage.Genre(genres[it].first)) },
            )
        }
        is LPage.Genre -> {
            val songs = genres.firstOrNull { it.first == page.name }?.second.orEmpty().sortedBy { it.title.lowercase() }
            SongListPage(page.name, "${songsLabel(songs.size)}", songs, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, page.name, art = songs.firstOrNull())
        }
        is LPage.Groups -> Column(Modifier.fillMaxSize()) {
            val groups = extraGroups[page.kind].orEmpty()
            PageHeader(page.kind.title, ::back)
            if (groups.isEmpty()) Text(page.kind.empty, color = Muted, modifier = Modifier.padding(20.dp))
            PinchCollection(
                items = groups, level = groupLevels.getValue(page.kind), bottomPadding = bottomPadding, onLevel = { setGroupLevel(page.kind, it) },
                title = { it.name }, subtitle = { songsLabel(it.songs.size) },
                art = { g, m, c -> LocalArt(g.songs.first(), m, c) },
                menu = { g, o, c -> GroupMenu(o, c, g.songs, g.name, library, playlists, ::play) },
                key = { it.name },
                onClick = { go(LPage.Group(page.kind, groups[it].name)) },
            )
        }
        is LPage.Group -> {
            // Kept in album order (album, then track), as the group was built.
            val songs = extraGroups[page.kind].orEmpty().firstOrNull { it.name == page.name }?.songs.orEmpty()
            if (songs.isEmpty()) { LaunchedEffect(Unit) { back() } } else {
                SongListPage(page.name, songsLabel(songs.size), songs, library, favIds, playlists, level, ::setLevel, bottomPadding, ::back, ::play, page.name, art = songs.firstOrNull())
            }
        }
    }
    }
    TileFlightOverlay(flight, badge, hostPos)
    }
    }
    }
}

@Composable
private fun Heading(text: String, more: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (more != null) Text("See all", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = more).padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun Shelf(title: String, onMore: () -> Unit, content: LazyListScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
        Heading(title, onMore)
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun Tile(art: @Composable () -> Unit, title: String, subtitle: String, menu: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }, onClick: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.width(146.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(18.dp)).combinedClickable(onClick = onClick, onLongClick = { open = true })) {
        menu(open) { open = false }
        art()
        Spacer(Modifier.height(6.dp))
        Text(title, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun AlbumTile(a: LocalAlbum, modifier: Modifier, menu: @Composable (Boolean, () -> Unit) -> Unit, onClick: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(12.dp)).combinedClickable(onClick = onClick, onLongClick = { open = true })) {
        menu(open) { open = false }
        LocalArt(a.songs.first(), Modifier.fillMaxWidth().aspectRatio(1f), 14.dp)
        Spacer(Modifier.height(6.dp))
        Text(a.title, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(a.artist, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun PlaylistTile(p: LocalPlaylist, songsOf: (LocalPlaylist) -> List<LocalSong>, modifier: Modifier, menu: @Composable (Boolean, () -> Unit) -> Unit, onClick: () -> Unit) {
    val songs = remember(p) { songsOf(p) }
    var open by remember { mutableStateOf(false) }
    Column(modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(12.dp)).combinedClickable(onClick = onClick, onLongClick = { open = true })) {
        menu(open) { open = false }
        PlaylistArt(p, songs, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(6.dp))
        Text(p.name, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${songsLabel(p.songIds.size)}", color = Muted, fontSize = 11.sp)
    }
}

/** 2x2 of covers when the playlist has enough different ones, else the first cover, else a tinted note. */
@Composable
private fun PlaylistArt(p: LocalPlaylist, songs: List<LocalSong>, modifier: Modifier) {
    val covers = songs.distinctBy { it.albumId }.take(4)
    if (covers.size >= 4) {
        Column(modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp))) {
            Row(Modifier.weight(1f)) { LocalArt(covers[0], Modifier.weight(1f).fillMaxSize(), 0.dp); LocalArt(covers[1], Modifier.weight(1f).fillMaxSize(), 0.dp) }
            Row(Modifier.weight(1f)) { LocalArt(covers[2], Modifier.weight(1f).fillMaxSize(), 0.dp); LocalArt(covers[3], Modifier.weight(1f).fillMaxSize(), 0.dp) }
        }
    } else if (covers.isNotEmpty()) {
        LocalArt(covers[0], modifier, 14.dp)
    } else {
        MixArtwork(key = "playlist:" + p.id, title = p.name, modifier = modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp)))
    }
}

@Composable
private fun NewTile(modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(12.dp)).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp)).background(Surface), Alignment.Center) { Text("+", color = Mint, fontSize = 36.sp) }
        Spacer(Modifier.height(6.dp))
        Text("New playlist", color = Ink, fontSize = 13.sp)
    }
}

/** The smart mixes as erhu's hero: one large banner of generated art per mix, swiped sideways. */
@Composable
private fun MixHero(mixes: List<SmartMix>, onOpen: (SmartMix) -> Unit, onPlay: (SmartMix) -> Unit) {
    val shown = remember(mixes) { mixes.take(6) }
    val state = rememberPagerState { shown.size }
    Column(Modifier.padding(bottom = 18.dp)) {
        HorizontalPager(state, contentPadding = PaddingValues(horizontal = 20.dp), pageSpacing = 12.dp, key = { shown[it].key }) { i ->
            val m = shown[i]
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // Wide on every phone, never towering on a tablet or squashed on a small screen.
                val height = (maxWidth / 1.75f).coerceIn(168.dp, 240.dp)
                MixBanner(
                    key = m.key,
                    title = m.title,
                    songCount = m.songs.size,
                    aspect = maxWidth / height,
                    onOpen = { onOpen(m) },
                    onPlay = { onPlay(m) },
                    modifier = Modifier.fillMaxWidth().height(height),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(shown.size) { i ->
                val active = i == state.currentPage
                val width by androidx.compose.animation.core.animateDpAsState(if (active) 18.dp else 6.dp, label = "mixDot")
                val color by androidx.compose.animation.animateColorAsState(if (active) Mint else Ink.copy(alpha = 0.32f), label = "mixDotColor")
                Box(Modifier.padding(horizontal = 2.dp).size(width, 6.dp).clip(CircleShape).background(color))
            }
        }
    }
}

@Composable
private fun TrackActions(songs: List<LocalSong>, name: String, play: (List<LocalSong>, Int, String) -> Unit, showCount: Boolean = true) {
    Row(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Chip("▶ Play all", true) { play(songs, 0, name) }
        Chip("Shuffle", false) { play(songs.shuffled(), 0, name) }
        if (showCount) Text("${songsLabel(songs.size)}", color = Muted, fontSize = 13.sp)
    }
}

/** The song's long-press sheet with its two dialogs (add to playlist, edit tags). Shared by rows, tiles and the pinch layouts. */
@Composable
private fun SongMenu(
    song: LocalSong,
    open: Boolean,
    close: () -> Unit,
    library: LocalLibrary,
    @Suppress("UNUSED_PARAMETER") favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    queue: List<LocalSong> = emptyList(),
    extra: @Composable (() -> Unit) -> Unit = {},
) {
    var adding by remember { mutableStateOf(false) }
    var tags by remember { mutableStateOf(false) }
    if (adding) AddToPlaylistDialog(listOf(song.id), library, playlists) { adding = false }
    val actions = LocalActionsLocal.current
    if (tags) LocalTagEditorDialog(song.trackId, onSaved = { actions?.songEdited?.invoke(song.trackId, it) }) { tags = false }
    if (open) SongSheet(song, queue, close, onAddToPlaylist = { adding = true }, onTags = { tags = true }, extra = extra)
}

/** Long-press sheet for an album, artist, genre or folder: the whole group at once. */
@Composable
private fun GroupMenu(
    open: Boolean,
    close: () -> Unit,
    songs: List<LocalSong>,
    name: String,
    library: LocalLibrary,
    playlists: List<LocalPlaylist>,
    @Suppress("UNUSED_PARAMETER") play: (List<LocalSong>, Int, String) -> Unit,
    subtitle: String = "${songsLabel(songs.size)}",
    folder: String? = null,
    artist: String? = null,
) {
    var adding by remember { mutableStateOf(false) }
    if (adding) AddToPlaylistDialog(songs.map { it.id }, library, playlists) { adding = false }
    if (open) GroupSheet(name, subtitle, songs, close, onAddToPlaylist = { adding = true }, folder = folder, artist = artist)
}

/** Long-press menu for a playlist: play, shuffle, rename, delete the list (files stay), or delete its songs from the phone. */
@Composable
private fun PlaylistMenu(
    open: Boolean,
    close: () -> Unit,
    p: LocalPlaylist,
    songs: List<LocalSong>,
    library: LocalLibrary,
    play: (List<LocalSong>, Int, String) -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    val deleter = LocalDeleter.current
    if (renaming) NameDialog("Rename playlist", p.name, "Save", { renaming = false }) { library.rename(p.id, it); renaming = false }
    if (removing) {
        AlertDialog(
            onDismissRequest = { removing = false },
            title = { Text("Delete \"${p.name}\"?") },
            text = { Text("The songs stay on your phone.") },
            confirmButton = { TextButton(onClick = { removing = false; library.delete(p.id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { removing = false }) { Text("Cancel") } },
        )
    }
    JellyMenu(expanded = open, onDismissRequest = close) {
        if (songs.isNotEmpty()) {
            DropdownMenuItem(text = { Text("Play") }, onClick = { close(); play(songs, 0, p.name) })
            DropdownMenuItem(text = { Text("Shuffle") }, onClick = { close(); play(songs.shuffled(), 0, p.name) })
        }
        DropdownMenuItem(text = { Text("Rename") }, onClick = { close(); renaming = true })
        DropdownMenuItem(text = { Text("Delete playlist") }, onClick = { close(); removing = true })
        if (songs.isNotEmpty()) DropdownMenuItem(text = { Text("Delete songs from device", color = Color(0xFFFF6B6B)) }, onClick = { close(); deleter(songs, "All ${songsLabel(songs.size)} in \"${p.name}\"") })
    }
}

/** One song row (Home's track list): tap to play, heart, and the song menu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SongRow(
    song: LocalSong,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    queue: List<LocalSong>,
    onClick: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val fav = song.id in favIds
    Row(Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = { menu = true }).padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        LocalArt(song, Modifier.size(46.dp), 10.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = Ink, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artist + if (song.album.isNotBlank()) " · ${song.album}" else "", color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(fmt(song.durationMs), color = Muted, fontSize = 12.sp)
        // Favouriting lives in the menu (⋮ or long-press); the row only shows the heart once it is on.
        if (fav) Text("♥", color = Color(0xFFFF8FB1), fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { contentDescription = "Favourite" }.padding(start = 8.dp))
        Icon(LocalIcons.MoreHoriz, "More", tint = Muted, modifier = Modifier.clip(CircleShape).clickable { menu = true }.padding(10.dp).size(20.dp))
        SongMenu(song, menu, { menu = false }, library, favIds, playlists, queue)
    }
}

/** Songs in the six-level pinch layout, with heart and the song menu. */
@Composable
private fun SongPinch(
    songs: List<LocalSong>,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    level: MutableIntState,
    onLevel: (Int) -> Unit,
    bottomPadding: Dp,
    queueName: String,
    play: (List<LocalSong>, Int, String) -> Unit,
    extra: @Composable (LocalSong, () -> Unit) -> Unit = { _, _ -> },
) {
    PinchCollection(
        items = songs,
        level = level,
        bottomPadding = bottomPadding,
        onLevel = onLevel,
        title = { it.title },
        subtitle = { it.artist + if (it.album.isNotBlank()) " · ${it.album}" else "" },
        art = { s, m, c -> LocalArt(s, m, c) },
        trailing = { s ->
            if (s.id in favIds) Text("♥", color = Color(0xFFFF8FB1), fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { contentDescription = "Favourite" }.padding(horizontal = 8.dp))
        },
        menu = { s, open, close -> SongMenu(s, open, close, library, favIds, playlists, songs) { c -> extra(s, c) } },
        moreButton = true,
        onClick = { i -> play(songs, i, queueName) },
    )
}

@Composable
private fun SongListPage(
    title: String,
    subtitle: String,
    songs: List<LocalSong>,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    level: MutableIntState,
    onLevel: (Int) -> Unit,
    bottomPadding: Dp,
    back: () -> Unit,
    play: (List<LocalSong>, Int, String) -> Unit,
    queueName: String,
    art: LocalSong? = null,
    emptyText: String = "Nothing here yet.",
    emptyTitle: String = "Nothing here yet",
    emptyIcon: androidx.compose.ui.graphics.vector.ImageVector = LocalIcons.Audiotrack,
    emptyTint: Color = Color(0xFF6EE7C8),
    mixKey: String? = null,
    menu: (@Composable (Boolean, () -> Unit) -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        PageHeader(title, back) {
            if (menu != null) {
                IconCircle(LocalIcons.MoreHoriz, "More") { menuOpen = true }
                menu(menuOpen) { menuOpen = false }
            }
        }
        // An empty page says so once, in its empty state; a "0 songs" line above it repeats it.
        if (songs.isNotEmpty() || mixKey != null || art != null) Row(Modifier.padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (mixKey != null) {
                MixArtwork(key = mixKey, title = title, modifier = Modifier.size(96.dp).clip(io.github.anshuly315.gunjan.radio.ui.appRounded(16.dp)))
                Spacer(Modifier.width(14.dp))
            } else if (art != null) { LocalArt(art, Modifier.size(72.dp), 14.dp); Spacer(Modifier.width(14.dp)) }
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        if (songs.isEmpty()) {
            EmptyState(icon = emptyIcon, tint = emptyTint, title = emptyTitle, text = emptyText)
        } else {
            TrackActions(songs, queueName, play, showCount = false)
            Box(Modifier.weight(1f)) { SongPinch(songs, library, favIds, playlists, level, onLevel, bottomPadding, queueName, play) }
        }
    }
}

/** A playlist: play, shuffle, rename, delete, and per-song remove and reorder. */
@Composable
private fun PlaylistPage(
    p: LocalPlaylist,
    songs: List<LocalSong>,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    level: MutableIntState,
    onLevel: (Int) -> Unit,
    bottomPadding: Dp,
    back: () -> Unit,
    play: (List<LocalSong>, Int, String) -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    if (renaming) NameDialog("Rename playlist", p.name, "Save", { renaming = false }) { library.rename(p.id, it); renaming = false }
    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text("Delete \"${p.name}\"?") },
            text = { Text("The songs stay on your phone.") },
            confirmButton = { TextButton(onClick = { deleting = false; library.delete(p.id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text("Cancel") } },
        )
    }
    Column(Modifier.fillMaxSize()) {
        PageHeader(p.name, back) {
            Box {
                Text("⋮", color = Ink, fontSize = 22.sp, modifier = Modifier.clip(CircleShape).clickable { menu = true }.clearAndSetSemantics { contentDescription = "More options" }.padding(horizontal = 14.dp, vertical = 8.dp))
                JellyMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Rename") }, onClick = { menu = false; renaming = true })
                    DropdownMenuItem(text = { Text("Delete playlist") }, onClick = { menu = false; deleting = true })
                }
            }
        }
        Row(Modifier.padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            PlaylistArt(p, songs, Modifier.size(72.dp))
            Spacer(Modifier.width(14.dp))
            Text("${songsLabel(songs.size)}", color = Muted, fontSize = 13.sp)
        }
        if (songs.isEmpty()) {
            Text("Add songs from any song's ⋮ menu → Add to playlist.", color = Muted, modifier = Modifier.padding(20.dp))
        } else {
            TrackActions(songs, p.name, play)
            Box(Modifier.weight(1f)) {
                SongPinch(songs, library, favIds, playlists, level, onLevel, bottomPadding, p.name, play) { s, close ->
                    val i = songs.indexOfFirst { it.id == s.id }
                    SheetRow(LocalIcons.Delete, "Remove from playlist") { close(); library.removeSong(p.id, s.id) }
                    if (i > 0) SheetRow(LocalIcons.QueueMusic, "Move up") { close(); library.move(p.id, i, i - 1) }
                    if (i in 0 until songs.lastIndex) SheetRow(LocalIcons.QueueMusic, "Move down") { close(); library.move(p.id, i, i + 1) }
                }
            }
        }
    }
}

@Composable
internal fun NameDialog(title: String, initial: String, confirm: String, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text("Name") }) },
        confirmButton = { TextButton(onClick = { onDone(name) }) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
internal fun AddToPlaylistDialog(songIds: List<Long>, library: LocalLibrary, playlists: List<LocalPlaylist>, onDismiss: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    if (creating) {
        NameDialog("New playlist", "", "Create", { creating = false }) { library.createPlaylist(it, songIds); creating = false; onDismiss() }
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to playlist") },
        text = {
            LazyColumn {
                item { Text("+ New playlist", color = Mint, modifier = Modifier.fillMaxWidth().clickable { creating = true }.padding(vertical = 12.dp)) }
                items(playlists, key = { it.id }) { p ->
                    Text(p.name + "  ·  ${p.songIds.size}", modifier = Modifier.fillMaxWidth().clickable { library.addSongs(p.id, songIds); onDismiss() }.padding(vertical = 12.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

/** A round icon button for page headers. */
@Composable
internal fun IconCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).glass(CircleShape).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, label, tint = Ink, modifier = Modifier.size(20.dp))
    }
}

/** A row for a folder, genre or other group: cover, name, count, and its long-press sheet. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupRow(
    cover: LocalSong,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    menu: @Composable (Boolean, () -> Unit) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = { open = true }).padding(start = 20.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalArt(cover, Modifier.size(56.dp), 12.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(LocalIcons.MoreHoriz, "More", tint = Muted, modifier = Modifier.clip(CircleShape).clickable { open = true }.padding(10.dp).size(20.dp))
        menu(open) { open = false }
    }
}

@Composable
private fun FolderRow(f: LocalFolderGroup, library: LocalLibrary, playlists: List<LocalPlaylist>, onClick: () -> Unit) {
    GroupRow(f.songs.first(), f.name, "${songsLabel(f.songs.size)} · ${albumsLabel(f.albums)} · /${f.path}", onClick) { o, c ->
        GroupMenu(o, c, f.songs, f.name, library, playlists, { _, _, _ -> }, subtitle = "/" + f.path, folder = f.path)
    }
}

/**
 * erhu's album page: the cover fills the top and fades into the page under the title, year, song count,
 * length and file format, then wide Play and Shuffle, then the numbered tracks with like and ⋯.
 */
@Composable
private fun AlbumPage(
    a: LocalAlbum,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    bottomPadding: Dp,
    back: () -> Unit,
) {
    val actions = LocalActionsLocal.current ?: return
    val songs = remember(a) { a.songs.albumOrder() }
    val year = remember(songs) { songs.maxOf { it.year }.takeIf { it > 0 } }
    val formats = remember(songs) { songs.map { it.formatLabel.substringBefore(' ') }.filter { it.isNotBlank() }.distinct() }
    val meta = remember(songs) {
        listOfNotNull(
            year?.toString(),
            "${songs.size} song" + if (songs.size == 1) "" else "s",
            "${(songs.sumOf { it.durationMs } / 60_000).coerceAtLeast(1)} min",
            formats.singleOrNull() ?: formats.takeIf { it.size > 1 }?.let { "Mixed formats" },
        ).joinToString(" · ")
    }
    var menu by remember { mutableStateOf(false) }
    // Multi-select (Poweramp's selection mode): null while off, otherwise the picked song ids.
    var selection by remember(a) { mutableStateOf<Set<Long>?>(null) }
    androidx.activity.compose.BackHandler(enabled = selection != null) { selection = null }
    GroupMenu(menu, { menu = false }, songs, a.title, library, playlists, { _, _, _ -> }, subtitle = a.artist, artist = a.artist)
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = bottomPadding + if (selection != null) 84.dp else 0.dp)) {
        item {
            // A square header is taller than a phone on its side: cap it there and crop the cover.
            val config = androidx.compose.ui.platform.LocalConfiguration.current
            val landscape = config.screenWidthDp > config.screenHeightDp
            Box(Modifier.fillMaxWidth().then(if (landscape) Modifier.height((config.screenHeightDp * 0.8f).dp) else Modifier.aspectRatio(1f))) {
                // The cover itself fades out, so whatever page is behind shows under the title. A scrim of
                // Bg can't do this: with the gradient look Bg is transparent black, and it came out black.
                LocalArt(
                    songs.first(),
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    0.42f to Color.Black, 0.68f to Color.Black.copy(alpha = 0.22f), 0.85f to Color.Black.copy(alpha = 0.08f), 1f to Color.Transparent,
                                ),
                                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
                            )
                        },
                    0.dp,
                )
                // Shade for the buttons on top, in the opposite of their colour: white icons vanish on a bright cover.
                Box(
                    Modifier.matchParentSize().background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(0f to OnInk.copy(alpha = 0.6f), 0.14f to OnInk.copy(alpha = 0.4f), 0.3f to OnInk.copy(alpha = 0f)),
                    ),
                )
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(LocalIcons.ArrowBack, "Back", back)
                    Spacer(Modifier.weight(1f))
                    IconCircle(LocalIcons.Check, if (selection == null) "Select songs" else "Stop selecting") {
                        selection = if (selection == null) emptySet() else null
                    }
                    Spacer(Modifier.width(10.dp))
                    IconCircle(LocalIcons.MoreHoriz, "More") { menu = true }
                }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(a.title, color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 34.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        a.artist, color = Ink.copy(alpha = 0.85f), fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(enabled = a.artist != "Various artists") { actions.openArtist(a.artist) }.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                    Text(meta, color = Muted, fontSize = 13.sp, maxLines = 1)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(50)).background(Ink).clickable { actions.play(songs, 0, a.title) },
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(LocalIcons.PlayArrow, null, tint = OnInk, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Play", color = OnInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    Modifier.weight(1f).height(52.dp).card(RoundedCornerShape(50)).clickable { actions.play(songs.shuffled(), 0, a.title) },
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(LocalIcons.Shuffle, null, tint = Ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Shuffle", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        itemsIndexed(songs, key = { _, s -> s.id }) { i, s ->
            val picked = selection
            AlbumTrackRow(
                i, s, songs, s.id in favIds, library, favIds, playlists,
                checked = picked?.contains(s.id),
                onToggle = { selection = (picked ?: emptySet()).let { if (s.id in it) it - s.id else it + s.id } },
            ) { actions.play(songs, i, a.title) }
        }
    }
    selection?.let { picked ->
        SelectionBar(
            picked = songs.filter { it.id in picked },
            total = songs.size,
            library = library,
            favIds = favIds,
            playlists = playlists,
            name = a.title,
            bottomPadding = bottomPadding,
            onSelectAll = { selection = if (picked.size == songs.size) emptySet() else songs.map { it.id }.toSet() },
            onDone = { selection = null },
        )
    }
    }
}

/**
 * The action bar of selection mode: how many songs are picked, select all, and what to do with
 * them. Every action ends selection mode except select-all, the way Poweramp's does.
 */
@Composable
private fun BoxScope.SelectionBar(
    picked: List<LocalSong>,
    total: Int,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    name: String,
    bottomPadding: Dp,
    onSelectAll: () -> Unit,
    onDone: () -> Unit,
) {
    val actions = LocalActionsLocal.current ?: return
    val context = LocalContext.current
    var adding by remember { mutableStateOf(false) }
    if (adding) AddToPlaylistDialog(picked.map { it.id }, library, playlists) { adding = false; onDone() }
    val enabled = picked.isNotEmpty()
    Column(
        Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = bottomPadding + 8.dp, start = 12.dp, end = 12.dp)
            .fillMaxWidth()
            .glass(io.github.anshuly315.gunjan.radio.ui.appRounded(26.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (picked.isEmpty()) "Tap songs to select" else "${songsLabel(picked.size)} selected",
                color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(start = 10.dp),
            )
            Text(
                if (picked.size == total) "Clear" else "Select all",
                color = Ink, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onSelectAll).padding(horizontal = 10.dp, vertical = 6.dp),
            )
            Text(
                "Done",
                color = Muted, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onDone).padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            SelectionAction(LocalIcons.PlayArrow, "Play", enabled) { actions.play(picked, 0, name); onDone() }
            SelectionAction(LocalIcons.PlaylistPlay, "Next", enabled) {
                actions.playNext(picked); android.widget.Toast.makeText(context, "${songsLabel(picked.size)} play next", android.widget.Toast.LENGTH_SHORT).show(); onDone()
            }
            SelectionAction(LocalIcons.QueueMusic, "Queue", enabled) {
                actions.addToQueue(picked); android.widget.Toast.makeText(context, "${songsLabel(picked.size)} added to queue", android.widget.Toast.LENGTH_SHORT).show(); onDone()
            }
            SelectionAction(LocalIcons.PlaylistAdd, "Playlist", enabled) { adding = true }
            val allLiked = enabled && picked.all { it.id in favIds }
            SelectionAction(if (allLiked) LocalIcons.Favorite else LocalIcons.FavoriteBorder, if (allLiked) "Unlike" else "Like", enabled) {
                // Like all when any is not liked yet; unlike all only when every one already is.
                picked.filter { (it.id in favIds) == allLiked }.forEach { library.toggleFavourite(it.id) }
                onDone()
            }
        }
    }
}

@Composable
private fun SelectionAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val tint = if (enabled) Ink else Muted.copy(alpha = 0.5f)
    Column(
        Modifier.clip(io.github.anshuly315.gunjan.radio.ui.appRounded(14.dp)).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, color = tint, fontSize = 11.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlbumTrackRow(
    index: Int,
    song: LocalSong,
    album: List<LocalSong>,
    fav: Boolean,
    library: LocalLibrary,
    favIds: Set<Long>,
    playlists: List<LocalPlaylist>,
    checked: Boolean? = null,
    onToggle: () -> Unit = {},
    onClick: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val number = (song.track % 1000).takeIf { it > 0 } ?: (index + 1)
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (checked == true) Ink.copy(alpha = 0.08f) else Color.Transparent)
            .combinedClickable(
                onClick = if (checked != null) onToggle else onClick,
                onLongClick = if (checked != null) onToggle else ({ menu = true }),
            ).padding(start = 20.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (checked != null) {
            Box(Modifier.width(30.dp)) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (checked) Ink else Color.Transparent)
                        .border(1.5.dp, if (checked) Ink else Muted, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (checked) Icon(LocalIcons.Check, null, tint = OnInk, modifier = Modifier.size(16.dp))
                }
            }
        } else {
            Text("$number", color = Muted, fontSize = 15.sp, modifier = Modifier.width(30.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(song.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(song.artist, song.formatLabel).filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            if (fav) LocalIcons.Favorite else LocalIcons.FavoriteBorder, if (fav) "Unlike" else "Like",
            tint = if (fav) Color(0xFFFF8FB1) else Muted,
            modifier = Modifier.clip(CircleShape).clickable { library.toggleFavourite(song.id) }.padding(10.dp).size(22.dp),
        )
        Icon(LocalIcons.MoreHoriz, "More", tint = Muted, modifier = Modifier.clip(CircleShape).clickable { menu = true }.padding(10.dp).size(20.dp))
        SongMenu(song, menu, { menu = false }, library, favIds, playlists, album)
    }
}


private fun headerBadgeFor(page: LPage): HeaderBadge? = when (page) {
    LPage.Songs -> HeaderBadge("Songs", LocalIcons.Audiotrack, Color(0xFF6EE7C8))
    LPage.Albums -> HeaderBadge("Albums", LocalIcons.Album, Color(0xFFFFB86B))
    LPage.Artists -> HeaderBadge("Artists", LocalIcons.Artist, Color(0xFF8EC5FF))
    LPage.Genres -> HeaderBadge("Genres", LocalIcons.Piano, Color(0xFFC9A2FF))
    LPage.Playlists -> HeaderBadge("Playlists", LocalIcons.PlaylistPlay, Color(0xFF7FD6A5))
    LPage.Favourites -> HeaderBadge("Favourites", LocalIcons.Favorite, Color(0xFFFF8FB1))
    LPage.Recent -> HeaderBadge("Recent", LocalIcons.History, Color(0xFF7FC8E8))
    LPage.Folders -> HeaderBadge("Folders", LocalIcons.Folder, Color(0xFFFFD36B))
    is LPage.Groups -> groupLook(page.kind).let { (icon, tint) -> HeaderBadge(page.kind.title, icon, tint) }
    else -> null
}

/** One entry of Local home's shortcut row: [icon] at rest, [pressedIcon] while lit in [tint]. */
private data class Shortcut(val label: String, val icon: ImageVector, val pressedIcon: ImageVector, val tint: Color, val onClick: (androidx.compose.ui.geometry.Rect) -> Unit)

/**
 * Local home's shortcuts as one row of round glass buttons, every section one tap away. At rest
 * they are neutral glass with a plain icon; pressed, a button fills with its own colour, glows,
 * squeezes slightly and its icon fills in. The colour holds briefly so a quick tap still shows it.
 */
@Composable
private fun ShortcutGrid(items: List<Shortcut>) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        items.forEach { sc -> ShortcutButton(sc, Modifier.weight(1f)) }
    }
}

@Composable
private fun ShortcutButton(sc: Shortcut, modifier: Modifier) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    var lit by remember { mutableStateOf(false) }
    var circle by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    LaunchedEffect(interaction) {
        var since = 0L
        interaction.interactions.collect { i ->
            when (i) {
                is androidx.compose.foundation.interaction.PressInteraction.Press -> {
                    since = System.currentTimeMillis(); lit = true
                }
                is androidx.compose.foundation.interaction.PressInteraction.Release,
                is androidx.compose.foundation.interaction.PressInteraction.Cancel -> launch {
                    val held = System.currentTimeMillis() - since
                    if (held < 260L) kotlinx.coroutines.delay(260L - held)
                    lit = false
                }
            }
        }
    }
    val p by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(if (lit) 120 else 320),
        label = "shortcut",
    )
    val restInk = Ink.copy(alpha = 0.82f)
    val darkInk = Color(0xFF10161A)
    Column(
        modifier
            .clickable(interactionSource = interaction, indication = null) { sc.onClick(circle ?: androidx.compose.ui.geometry.Rect.Zero) }
            .padding(horizontal = 1.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(48.dp).onGloballyPositioned { circle = it.boundsInWindow() }.graphicsLayer {
                val k = 1f - 0.06f * p
                scaleX = k; scaleY = k
            },
            contentAlignment = Alignment.Center,
        ) {
            // Soft glow in the button's colour, spilling past its edge.
            Box(
                Modifier.matchParentSize().drawBehind {
                    if (p > 0f) {
                        val r = size.minDimension * 0.95f
                        drawCircle(
                            Brush.radialGradient(
                                listOf(sc.tint.copy(alpha = 0.55f * p), Color.Transparent),
                                center = center, radius = r,
                            ),
                            radius = r,
                        )
                    }
                },
            )
            Box(Modifier.matchParentSize().glass(CircleShape))
            if (p > 0f) {
                Box(
                    Modifier.matchParentSize().graphicsLayer { alpha = p }.clip(CircleShape).drawBehind {
                        drawCircle(
                            Brush.radialGradient(
                                listOf(lerp(sc.tint, Color.White, 0.25f), sc.tint),
                                center = Offset(size.width * 0.35f, size.height * 0.30f),
                                radius = size.minDimension * 0.75f,
                            ),
                        )
                        // Top highlight, like the glass rim.
                        drawCircle(
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.Transparent), endY = size.height * 0.5f),
                        )
                    },
                )
            }
            Icon(
                if (p > 0.5f) sc.pressedIcon else sc.icon,
                contentDescription = sc.label,
                tint = lerp(restInk, darkInk, p),
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        BasicText(
            sc.label,
            style = TextStyle(
                color = lerp(Ink, sc.tint, p),
                textAlign = TextAlign.Center,
                fontWeight = if (lit) FontWeight.SemiBold else FontWeight.Normal,
            ),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 11.sp, stepSize = 0.5.sp),
        )
    }
}

/**
 * What an empty page shows: a lit disc with the page's icon, a short title, one line on how to fill
 * it, and the button that does, when there is one. Replaces a lone grey sentence at the top.
 */
@Composable
private fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    text: String,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(tint.copy(alpha = 0.45f), tint.copy(alpha = 0.12f)))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text, color = Muted, fontSize = 14.sp, lineHeight = 20.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            Text(
                action,
                color = Color(0xFF14110F),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(tint).clickable(onClick = onAction).padding(horizontal = 22.dp, vertical = 11.dp),
            )
        }
    }
}
