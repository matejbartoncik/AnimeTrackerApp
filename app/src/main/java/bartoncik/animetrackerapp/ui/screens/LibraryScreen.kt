package bartoncik.animetrackerapp.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import bartoncik.animetrackerapp.model.AnimeEntity
import bartoncik.animetrackerapp.ui.components.AnimeCard
import bartoncik.animetrackerapp.ui.theme.AnimePurple
import bartoncik.animetrackerapp.viewmodel.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onNavigateToSearch: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val libraryList by viewModel.libraryList.collectAsState()
    var animeToDelete by remember { mutableStateOf<AnimeEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Moje Anime", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToSearch,
                containerColor = AnimePurple,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Přidat anime")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(libraryList) { anime ->
                AnimeCard(
                    anime = anime,
                    onClick = { onNavigateToDetail(anime.id) },
                    onDelete = { animeToDelete = anime }
                )
            }
        }
    }

    animeToDelete?.let { anime ->
        AlertDialog(
            onDismissRequest = { animeToDelete = null },
            title = { Text("Smazat anime?") },
            text = { Text("Opravdu chceš smazat \"${anime.titleEnglish}\" a všechny jeho epizody?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAnime(anime.id)
                        animeToDelete = null
                    }
                ) {
                    Text("Smazat", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { animeToDelete = null }) {
                    Text("Zrušit")
                }
            }
        )
    }
}