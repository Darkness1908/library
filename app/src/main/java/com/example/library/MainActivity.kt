package com.example.library

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.library.data.local.AppDatabase
import com.example.library.data.network.RetrofitInstance
import com.example.library.data.repository.BookRepository
import com.example.library.ui.screen.MainScreen
import com.example.library.ui.screen.BookDetailsScreen
import com.example.library.ui.viewModel.BookViewModel
import kotlinx.serialization.Serializable

@Serializable
object MainScreenRoute

@Serializable
data class BookDetailsScreenRoute(val bookId: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Инициализируем базу данных Room (передаем контекст приложения)
        val database = AppDatabase.getDatabase(applicationContext)

        // 2. Создаем репозиторий и передаем туда готовый BookDao
        val repository = BookRepository(database.bookDao(), RetrofitInstance.api)

        // 3. Создаем фабрику, которая научит Android правильно собирать нашу BookViewModel
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return BookViewModel(repository) as T
            }
        }

        setContent {
            val navController = rememberNavController()

            // 4. Запрашиваем ViewModel, передавая нашу фабрику в параметры!
            val vm: BookViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = viewModelFactory)

            NavHost(
                navController = navController,
                startDestination = MainScreenRoute
            ) {
                composable<MainScreenRoute> {
                    MainScreen(vm) { id ->
                        navController.navigate(BookDetailsScreenRoute(id))
                    }
                }
                composable<BookDetailsScreenRoute> { backStackEntry ->
                    val args: BookDetailsScreenRoute = backStackEntry.toRoute()
                    BookDetailsScreen(
                        viewModel = vm,
                        bookId = args.bookId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
