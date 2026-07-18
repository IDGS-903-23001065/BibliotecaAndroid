package com.example.bibliotecaapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bibliotecaapp.network.RetrofitClient
import com.example.bibliotecaapp.repository.BookRepository
import com.example.bibliotecaapp.ui.screens.BookFormScreen
import com.example.bibliotecaapp.ui.screens.MainScreen
import com.example.bibliotecaapp.viewmodel.BookViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

@Composable
fun Navigation() {
    val navController = rememberNavController()
    
    // Configuración del ViewModel con Factory para pasarle el Repository
    val repository = remember { BookRepository(RetrofitClient.instance) }
    val viewModel: BookViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookViewModel(repository) as T
            }
        }
    )

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(navController = navController, viewModel = viewModel)
        }
        composable("add_book") {
            BookFormScreen(navController = navController, viewModel = viewModel)
        }
        composable(
            route = "edit_book/{id}/{title}/{author}/{year}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("title") { type = NavType.StringType },
                navArgument("author") { type = NavType.StringType },
                navArgument("year") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id")
            val title = backStackEntry.arguments?.getString("title") ?: ""
            val author = backStackEntry.arguments?.getString("author") ?: ""
            val year = backStackEntry.arguments?.getString("year") ?: ""
            
            BookFormScreen(
                navController = navController,
                viewModel = viewModel,
                bookId = id,
                initialTitle = title,
                initialAuthor = author,
                initialYear = year
            )
        }
    }
}
