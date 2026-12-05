package com.example.movierandomizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

private val Ink = Color(0xFF111522)
private val Panel = Color(0xFF1B2133)
private val Amber = Color(0xFFF5B83D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Amber, onPrimary = Color.Black,
                    background = Ink, surface = Panel
                )
            ) {
                val vm: MovieViewModel = viewModel()
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (vm.movie == null) HomeScreen(vm) else DetailScreen(vm)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: MovieViewModel) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Movie Randomizer", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Choose genres and a category, we'll pick the movie.")

        Text("Genres", fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            vm.genres.forEach { g ->
                FilterChip(
                    selected = g.id in vm.selected,
                    onClick = { vm.toggleGenre(g.id) },
                    label = { Text(g.name) },
                    enabled = vm.category != Category.SURPRISE
                )
            }
        }

        Text("Category", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.values().forEach { c ->
                FilterChip(
                    selected = vm.category == c,
                    onClick = { vm.selectCategory(c) },
                    label = { Text(c.label) }
                )
            }
        }
        if (vm.category == Category.SURPRISE)
            Text("Surprise me ignores genres.", fontSize = 13.sp)

        Button(
            onClick = { vm.randomize() },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (vm.loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Give me a movie", fontWeight = FontWeight.Bold)
        }
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        vm.apod?.let { ApodCard(it) }
    }
}

@Composable
fun ApodCard(apod: Apod) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column {
            if (apod.mediaType == "image")
                AsyncImage(
                    model = apod.url, contentDescription = apod.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("NASA Photo of the Day", fontSize = 12.sp, color = Amber)
                Text(apod.title, fontWeight = FontWeight.SemiBold)
                Text(apod.explanation, maxLines = 3, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun DetailScreen(vm: MovieViewModel) {
    val m = vm.movie ?: return
    BackHandler { vm.clearMovie() }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AsyncImage(
            model = m.posterPath?.let { IMG_BASE + it }, contentDescription = m.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(16.dp))
        )
        Text(m.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        val year = m.releaseDate?.take(4).orEmpty()
        val score = m.voteAverage?.let { "TMDb %.1f/10".format(it) }.orEmpty()
        Text(listOf(year, score).filter { it.isNotBlank() }.joinToString("   "), color = Amber)
        Text(m.overview?.ifBlank { null } ?: "No description available.")

        Text("Your rating", fontWeight = FontWeight.SemiBold)
        Row {
            (1..5).forEach { i ->
                IconButton(onClick = { vm.rate(i) }) {
                    Icon(
                        if (i <= vm.rating) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = "$i stars",
                        tint = Amber, modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        Button(
            onClick = { vm.randomize() }, enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("New recommendation", fontWeight = FontWeight.Bold) }
        OutlinedButton(onClick = { vm.clearMovie() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back to options")
        }
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
