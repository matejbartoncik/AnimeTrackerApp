package bartoncik.animetrackerapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bartoncik.animetrackerapp.model.EpisodeEntity
import bartoncik.animetrackerapp.ui.theme.AnimePurple
import bartoncik.animetrackerapp.ui.theme.CanonGreen
import bartoncik.animetrackerapp.ui.theme.FillerRed
import bartoncik.animetrackerapp.viewmodel.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    animeId: Int,
    viewModel: LibraryViewModel,
    onBack: () -> Unit
) {
    val episodes by viewModel.getEpisodes(animeId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seznam Epizod") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Zpět")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.markWholeSeasonWatched(animeId) },
                containerColor = AnimePurple,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Done, null)
                Spacer(Modifier.width(8.dp))
                Text("Vše shlédnuto")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(episodes) { episode ->
                EpisodeRow(
                    episode = episode,
                    onChecked = { _ ->
                        viewModel.toggleEpisode(episode.localId, episode.isWatched)
                    }
                )
            }
        }
    }
}

@Composable
fun EpisodeRow(episode: EpisodeEntity, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = episode.isWatched,
            onCheckedChange = onChecked,
            colors = CheckboxDefaults.colors(checkedColor = AnimePurple)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "EP ${episode.episodeNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = AnimePurple,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = episode.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val tagText = if (episode.isFiller) "FILLER" else if (episode.isRecap) "RECAP" else "CANON"
        val tagColor = if (episode.isFiller || episode.isRecap) FillerRed else CanonGreen

        Surface(
            color = tagColor.copy(alpha = 0.2f),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = tagText,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = tagColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}