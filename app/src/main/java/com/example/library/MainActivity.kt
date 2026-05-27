package com.example.library

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.library.ui.screen.MainScreen
import com.example.library.ui.screen.BookDetailsScreen
import com.example.library.ui.viewModel.BookViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable
object MainScreenRoute

@Serializable
data class BookDetailsScreenRoute(val bookId: String)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val navController = rememberNavController()
            val vm: BookViewModel = hiltViewModel()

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
