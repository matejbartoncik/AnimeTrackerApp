package bartoncik.animetrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import bartoncik.animetrackerapp.ui.screens.DetailScreen
import bartoncik.animetrackerapp.ui.screens.LibraryScreen
import bartoncik.animetrackerapp.ui.screens.SearchScreen
import bartoncik.animetrackerapp.ui.theme.AnimeTrackerTheme
import bartoncik.animetrackerapp.viewmodel.AnimeViewModelFactory
import bartoncik.animetrackerapp.viewmodel.LibraryViewModel
import bartoncik.animetrackerapp.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnimeTrackerTheme {
                val navController = rememberNavController()
                val factory = AnimeViewModelFactory(application)

                NavHost(navController = navController, startDestination = "library") {

                    composable("library") {
                        val viewModel: LibraryViewModel = viewModel(factory = factory)
                        LibraryScreen(
                            viewModel = viewModel,
                            onNavigateToSearch = { navController.navigate("search") },
                            onNavigateToDetail = { animeId -> navController.navigate("detail/$animeId") }
                        )
                    }

                    composable("search") {
                        val viewModel: SearchViewModel = viewModel(factory = factory)
                        SearchScreen(viewModel = viewModel)
                    }

                    composable(
                        route = "detail/{animeId}",
                        arguments = listOf(navArgument("animeId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
                        val viewModel: LibraryViewModel = viewModel(factory = factory)

                        DetailScreen(
                            animeId = animeId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}