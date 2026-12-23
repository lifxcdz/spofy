
package com.soundify.ultra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

private val BG = Color(0xFFF4F4F6)
private val WH = Color(0xFFFCFCFD)
private val INK = Color(0xFF17171A)
private val MUT = Color(0xFF85858D)
private val GR = Color(0xFF1DB954)
private val ED = Color(0xFFDADAE0)

data class Track(
    val title: String,
    val artist: String,
    val album: String = "Soundify Mix"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Soundify()
        }
    }
}

@Composable
fun Soundify() {
    var page by remember { mutableStateOf("Home") }
    var tab by remember { mutableStateOf("Home") }
    var playing by remember { mutableStateOf(false) }

    var tr by remember {
        mutableStateOf(
            Track("Midnight Drive", "Soundify Discovery")
        )
    }

    var query by remember { mutableStateOf("") }
    var dark by remember { mutableStateOf(false) }
    var floating by remember { mutableStateOf(true) }
    var followSystem by remember { mutableStateOf(true) }
    var login by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var adminMsg by remember { mutableStateOf("") }

    val bg = if (dark) Color(0xFF101114) else BG
    val sf = if (dark) Color(0xFF1B1C20) else WH
    val tx = if (dark) Color.White else INK
    val line = if (dark) Color(0xFF303138) else ED

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = GR,
                background = bg,
                surface = sf,
                onSurface = tx
            )
        } else {
            lightColorScheme(
                primary = GR,
                background = bg,
                surface = sf,
                onSurface = tx
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(bg)
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 12 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 16 })
                },
                label = "nav"
            ) { p ->

                when (p) {
                    "Home" -> Home(
                        tx, MUT, sf, line, notice,
                        { tr = it; playing = true; page = "Player" },
                        { page = it }
                    )

                    "Search" -> Search(
                        query, { query = it },
                        tx, MUT, sf, line,
                        { tr = it; playing = true; page = "Player" }
                    )

                    "Library" -> ListPage(
                        "Your Library",
                        listOf(
                            "Liked Songs",
                            "Playlists",
                            "Albums",
                            "Artists",
                            "Recently Played",
                            "Local Music",
                            "Downloads"
                        ),
                        tx, MUT, sf, line,
                        { page = it }
                    )

                    "Profile" -> Profile(
                        login, tx, MUT, sf, line,
                        { login = true },
                        { page = it }
                    )

                    "Settings" -> Settings(
                        dark, { dark = it },
                        floating, { floating = it },
                        followSystem, { followSystem = it },
                        tx, MUT, sf, line,
                        { page = it }
                    )

                    "Player" -> Player(
                        tr, playing,
                        { playing = !playing },
                        { page = "Queue" },
                        { page = tab },
                        tx, MUT
                    )

                    "Queue" -> ListPage(
                        "Playing Queue",
                        (1..12).map { "Queued track $it" },
                        tx, MUT, sf, line,
                        {
                            tr = Track(it, "Discovery")
                            page = "Player"
                        }
                    )

                    "Playlists" -> ListPage(
                        "Playlists",
                        listOf(
                            "Favorites",
                            "Late Night",
                            "Focus",
                            "Road Trip",
                            "Create playlist"
                        ),
                        tx, MUT, sf, line,
                        {
                            tr = Track(it, "Playlist")
                            page = "Player"
                        }
                    )

                    "Downloads" -> ListPage(
                        "Downloads",
                        listOf("Offline audio", "Local music"),
                        tx, MUT, sf, line,
                        { page = "Player" }
                    )

                    "Equalizer" -> Equalizer(
                        tx, MUT,
                        { page = "Settings" }
                    )

                    "Notifications" -> ListPage(
                        "Notifications",
                        if (notice.isBlank()) {
                            listOf("You're all caught up")
                        } else {
                            listOf(notice)
                        },
                        tx, MUT, sf, line,
                        {}
                    )

                    "Admin" -> Admin(
                        adminMsg,
                        {
                            adminMsg = it
                            notice = it
                            page = "Profile"
                        },
                        tx, MUT
                    )

                    else -> Settings(
                        dark, { dark = it },
                        floating, { floating = it },
                        followSystem, { followSystem = it },
                        tx, MUT, sf, line,
                        { page = it }
                    )
                }
            }

            if (page !in listOf("Player", "Admin", "Queue")) {
                if (playing) {
                    Mini(
                        tr, playing,
                        { playing = !playing },
                        { page = "Player" },
                        dark
                    )
                }

                if (page in listOf("Home", "Search", "Library", "Profile")) {
                    Dock(
                        tab, floating, dark,
                        {
                            tab = it
                            page = it
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun Header(
    a: String,
    b: String,
    tx: Color,
    mut: Color,
    click: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                a,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                color = tx
            )

            if (b.isNotBlank()) {
                Text(
                    b,
                    fontSize = 13.sp,
                    color = mut
                )
            }
        }

        if (click != null) {
            IconButton(onClick = click) {
                Icon(
                    Icons.Default.MoreHoriz,
                    null,
                    tint = mut
                )
            }
        }
    }
}

@Composable
fun Home(
    tx: Color,
    mut: Color,
    sf: Color,
    ed: Color,
    note: String,
    play: (Track) -> Unit,
    go: (String) -> Unit
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 22.dp)
    ) {
        item {
            Header(
                "Good evening",
                "Music for your moment",
                tx, mut
            ) {
                go("Notifications")
            }

            Spacer(Modifier.height(18.dp))

            if (note.isNotBlank()) {
                InfoCard(note, sf, ed, tx)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Quick(
                    "Daily Mix",
                    "Made for you",
                    Modifier.weight(1f)
                )

                Quick(
                    "Fresh Finds",
                    "New discoveries",
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            Section(
                "Made for you",
                tx, mut
            ) {
                go("Playlists")
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                items(
                    listOf(
                        "Daily Discovery",
                        "Soft Focus",
                        "Night Drive",
                        "Morning Mood"
                    )
                ) {
                    Art(
                        it,
                        "Personal mix",
                        tx, mut
                    ) {
                        play(Track(it, "Soundify Mix"))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Section(
                "Trending now",
                tx, mut
            ) {
                go("Search")
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                items(
                    listOf(
                        "Trending Track",
                        "Popular Now",
                        "Fresh Pop",
                        "Indie Waves"
                    )
                ) {
                    Art(
                        it,
                        "Explore catalog",
                        tx, mut
                    ) {
                        play(Track(it, "Audius"))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Section(
                "Recently played",
                tx, mut
            ) {
                go("Library")
            }
        }

        items(
            listOf(
                "Midnight Drive",
                "Quiet Moments",
                "City Lights"
            )
        ) {
            RowTrack(
                it,
                "Soundify Discovery",
                sf, ed, tx, mut
            ) {
                play(Track(it, "Soundify Discovery"))
            }
        }
    }
}

@Composable
fun Search(
    q: String,
    set: (String) -> Unit,
    tx: Color,
    mut: Color,
    sf: Color,
    ed: Color,
    play: (Track) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Header(
            "Search",
            "Songs, artists, albums and playlists",
            tx, mut
        )

        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = q,
            onValueChange = set,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text("What do you want to play?")
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = ed,
                focusedBorderColor = GR,
                unfocusedContainerColor = sf,
                focusedContainerColor = sf
            )
        )

        Spacer(Modifier.height(20.dp))

        Text(
            if (q.isBlank()) "Browse all" else "Search results",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = tx
        )

        if (q.isBlank()) {
            listOf(
                "Pop",
                "Hip-Hop",
                "Electronic",
                "Indie",
                "Chill",
                "Rock",
                "Jazz",
                "R&B"
            ).forEach {
                InfoCard(
                    it, sf, ed, tx
                ) {
                    set(it)
                }
            }
        } else {
            Text(
                "Connect the live Audius repository to populate results.",
                color = mut
            )

            (1..5).forEach {
                RowTrack(
                    "$q result $it",
                    "Catalog result",
                    sf, ed, tx, mut
                ) {
                    play(Track("$q result $it", "Search"))
                }
            }
        }
    }
}

@Composable
fun Player(
    tr: Track,
    playing: Boolean,
    toggle: () -> Unit,
    queue: () -> Unit,
    close: () -> Unit,
    tx: Color,
    mut: Color
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = close) {
                Icon(Icons.Default.KeyboardArrowDown, null)
            }

            Text(
                "NOW PLAYING",
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = mut,
                fontSize = 11.sp
            )

            IconButton(onClick = queue) {
                Icon(Icons.Default.QueueMusic, null)
            }
        }

        Spacer(Modifier.weight(1f))

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFDDEDE2),
                            Color(0xFFE8E5F3)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                null,
                tint = GR,
                modifier = Modifier.size(90.dp)
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            tr.title,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = tx
        )

        Text(
            tr.artist,
            color = mut
        )

        var pos by remember {
            mutableFloatStateOf(.22f)
        }

        Slider(
            value = pos,
            onValueChange = { pos = it },
            colors = SliderDefaults.colors(
                thumbColor = GR,
                activeTrackColor = GR
            )
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0:42", color = mut, fontSize = 11.sp)
            Text("3:58", color = mut, fontSize = 11.sp)
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Shuffle, null)
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.SkipPrevious, null)
            }

            FilledIconButton(
                onClick = toggle,
                modifier = Modifier.size(68.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = tx
                )
            ) {
                Icon(
                    if (playing) Icons.Default.Pause
                    else Icons.Default.PlayArrow,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.SkipNext, null)
            }

            IconButton(onClick = {}) {
                Icon(Icons.Default.Repeat, null)
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = queue) {
                Icon(Icons.Default.QueueMusic, null)
                Text("Queue")
            }

            TextButton(onClick = {}) {
                Icon(Icons.Default.Devices, null)
                Text("Connect")
            }

            TextButton(onClick = {}) {
                Icon(Icons.Default.Share, null)
                Text("Share")
            }
        }
    }
}

@Composable
fun Mini(
    tr: Track,
    playing: Boolean,
    toggle: () -> Unit,
    open: () -> Unit,
    dark: Boolean
) {
    Surface(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp, vertical = 5.dp)
            .clickable { open() },
        shape = RoundedCornerShape(23.dp),
        color = if (dark) Color(0xDD25262A)
        else Color(0xDDFDFDFE),
        border = androidx.compose.foundation.BorderStroke(
            .7.dp,
            if (dark) Color(0xFF414248) else ED
        ),
        shadowElevation = 6.dp
    ) {
        Row(
            Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFE5E5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    null,
                    tint = GR
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    tr.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1
                )

                Text(
                    tr.artist,
                    color = MUT,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            IconButton(onClick = toggle) {
                Icon(
                    if (playing) Icons.Default.Pause
                    else Icons.Default.PlayArrow,
                    null
                )
            }
        }
    }
}

@Composable
fun Dock(
    tab: String,
    blur: Boolean,
    dark: Boolean,
    go: (String) -> Unit
) {
    Surface(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        shape = RoundedCornerShape(27.dp),
        color = if (dark) Color(0xDD1C1D21)
        else Color(0xDDFDFDFE),
        border = androidx.compose.foundation.BorderStroke(
            .7.dp,
            if (dark) Color(0xFF36373D) else ED
        ),
        shadowElevation = if (blur) 6.dp else 1.dp
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                "Home",
                "Search",
                "Library",
                "Profile"
            ).forEach {
                val ic = when (it) {
                    "Home" -> Icons.Default.Home
                    "Search" -> Icons.Default.Search
                    "Library" -> Icons.Default.LibraryMusic
                    else -> Icons.Default.Person
                }

                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(17.dp))
                        .clickable { go(it) }
                        .background(
                            if (tab == it) Color(0xFFE9F5ED)
                            else Color.Transparent
                        )
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        ic,
                        it,
                        tint = if (tab == it) GR else MUT,
                        modifier = Modifier.size(21.dp)
                    )

                    Text(
                        it,
                        fontSize = 10.sp,
                        color = if (tab == it) GR else MUT
                    )
                }
            }
        }
    }
}

@Composable
fun Profile(
    login: Boolean,
    tx: Color,
    mut: Color,
    sf: Color,
    ed: Color,
    sign: () -> Unit,
    go: (String) -> Unit
) {
    LazyColumn(Modifier.padding(20.dp)) {
        item {
            Header(
                "Profile",
                "Your Soundify account",
                tx, mut
            )

            Spacer(Modifier.height(20.dp))

            InfoCard(
                if (login) "Google account connected"
                else "Guest listener · Sign in to sync",
                sf, ed, tx
            )

            Button(
                onClick = sign,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.AccountCircle, null)

                Text(
                    if (login) "Connected"
                    else "Continue with Google"
                )
            }

            listOf(
                "Account settings" to "Settings",
                "Notifications" to "Notifications",
                "Playback & equalizer" to "Equalizer",
                "Appearance" to "Settings",
                "Privacy & security" to "Settings",
                "Admin announcement center" to "Admin",
                "Help & about" to "Settings"
            ).forEach {
                RowTrack(
                    it.first,
                    "Account and app controls",
                    sf, ed, tx, mut
                ) {
                    go(it.second)
                }
            }
        }
    }
}

@Composable
fun Settings(
    d: Boolean,
    sd: (Boolean) -> Unit,
    f: Boolean,
    sf: (Boolean) -> Unit,
    sys: Boolean,
    ss: (Boolean) -> Unit,
    tx: Color,
    m: Color,
    s: Color,
    e: Color,
    go: (String) -> Unit
) {
    Column(Modifier.padding(20.dp)) {
        Header(
            "Settings",
            "Make Soundify yours",
            tx, m
        )

        Spacer(Modifier.height(18.dp))

        SwitchRow(
            "Dark appearance",
            "Dark color scheme",
            d, sd, s, e, tx, m
        )

        SwitchRow(
            "Follow device style",
            "Adapt to Android appearance",
            sys, ss, s, e, tx, m
        )

        SwitchRow(
            "Floating iPhone-style dock",
            "Translucent player and navigation",
            f, sf, s, e, tx, m
        )

        listOf(
            "Audio quality",
            "Equalizer",
            "Autoplay & crossfade",
            "Connected account",
            "Listening history",
            "Privacy controls",
            "About Soundify"
        ).forEach {
            RowTrack(
                it,
                "Playback, account and app options",
                s, e, tx, m
            ) {
                go(
                    if (it == "Equalizer") "Equalizer"
                    else "Profile"
                )
            }
        }
    }
}

@Composable
fun ListPage(
    title: String,
    items: List<String>,
    tx: Color,
    m: Color,
    s: Color,
    e: Color,
    click: (String) -> Unit
) {
    LazyColumn(Modifier.padding(20.dp)) {
        item {
            Header(
                title,
                "Your music collection",
                tx, m
            )

            Spacer(Modifier.height(20.dp))
        }

        items(items) {
            RowTrack(
                it,
                "Soundify Library",
                s, e, tx, m
            ) {
                click(it)
            }
        }
    }
}

@Composable
fun Equalizer(
    tx: Color,
    m: Color,
    back: () -> Unit
) {
    Column(Modifier.padding(20.dp)) {
        Header(
            "Audio & Equalizer",
            "Tune your listening",
            tx, m
        )

        listOf(
            "Bass",
            "Low mids",
            "Mids",
            "High mids",
            "Treble"
        ).forEach {
            var v by remember {
                mutableFloatStateOf(.5f)
            }

            Text(it, color = tx)

            Slider(
                value = v,
                onValueChange = { v = it },
                colors = SliderDefaults.colors(
                    thumbColor = GR,
                    activeTrackColor = GR
                )
            )
        }

        Text(
            "Audio effects depend on device support.",
            color = m,
            fontSize = 12.sp
        )
    }
}

@Composable
fun Admin(
    msg: String,
    set: (String) -> Unit,
    tx: Color,
    m: Color
) {
    Column(Modifier.padding(20.dp)) {
        Header(
            "Admin Center",
            "Broadcast announcement",
            tx, m
        )

        InfoCard(
            "Demo panel only. Production broadcasts require secure server admin authorization and Firebase Cloud Messaging.",
            WH, ED, tx
        )

        var text by remember {
            mutableStateOf(msg)
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            label = {
                Text("Announcement message")
            },
            shape = RoundedCornerShape(18.dp)
        )

        Button(
            onClick = { set(text) },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Campaign, null)
            Text("Preview announcement")
        }

        Text(
            "Preview is local; it does not send push notifications to all users.",
            color = m,
            fontSize = 12.sp
        )
    }
}

@Composable
fun InfoCard(
    text: String,
    s: Color,
    e: Color,
    tx: Color,
    click: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.then(
            if (click != null) {
                Modifier.clickable { click() }
            } else {
                Modifier
            }
        ),
        shape = RoundedCornerShape(20.dp),
        color = s,
        border = androidx.compose.foundation.BorderStroke(
            .7.dp, e
        )
    ) {
        Text(
            text,
            Modifier.padding(16.dp),
            color = tx
        )
    }
}

@Composable
fun Section(
    title: String,
    tx: Color,
    m: Color,
    go: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            Modifier.weight(1f),
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = tx
        )

        TextButton(onClick = go) {
            Text("See all", color = m)
        }
    }
}

@Composable
fun Quick(
    title: String,
    sub: String,
    mod: Modifier
) {
    Surface(
        mod.height(76.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFE5F1E9),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, Color.White
        )
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.MusicNote,
                null,
                tint = GR
            )

            Spacer(Modifier.width(8.dp))

            Column {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                Text(
                    sub,
                    fontSize = 10.sp,
                    color = MUT
                )
            }
        }
    }
}

@Composable
fun Art(
    title: String,
    sub: String,
    tx: Color,
    m: Color,
    go: () -> Unit
) {
    Column(
        Modifier
            .width(148.dp)
            .clickable { go() }
    ) {
        Box(
            Modifier
                .size(148.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFDDEDE2),
                            Color(0xFFE8E5F3)
                        )
                    )
                )
                .border(
                    .7.dp,
                    Color.White,
                    RoundedCornerShape(21.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                null,
                tint = GR,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            title,
            color = tx,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )

        Text(
            sub,
            color = m,
            fontSize = 12.sp
        )
    }
}

@Composable
fun RowTrack(
    title: String,
    sub: String,
    s: Color,
    e: Color,
    tx: Color,
    m: Color,
    go: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(s)
            .border(
                .7.dp,
                e,
                RoundedCornerShape(17.dp)
            )
            .clickable { go() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE5E5E9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                null,
                tint = GR
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = tx,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )

            Text(
                sub,
                color = m,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        Icon(
            Icons.Default.MoreHoriz,
            null,
            tint = m
        )
    }
}

@Composable
fun SwitchRow(
    a: String,
    b: String,
    v: Boolean,
    change: (Boolean) -> Unit,
    s: Color,
    e: Color,
    tx: Color,
    m: Color
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(s)
            .border(
                .7.dp,
                e,
                RoundedCornerShape(18.dp)
            )
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                a,
                color = tx,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                b,
                color = m,
                fontSize = 11.sp
            )
        }

        Switch(
            checked = v,
            onCheckedChange = change
        )
    }
}
