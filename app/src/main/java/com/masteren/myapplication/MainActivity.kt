package com.masteren.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.masteren.myapplication.network.NetworkModule
import com.masteren.myapplication.repository.AuthRepository
import com.masteren.myapplication.repository.DemoRepository
import com.masteren.myapplication.repository.PantryRepository
import com.masteren.myapplication.ui.AppNavHost
import com.masteren.myapplication.ui.theme.MyApplicationTheme
import com.masteren.myapplication.viewmodel.AuthViewModel
import com.masteren.myapplication.viewmodel.DemoViewModel
import com.masteren.myapplication.viewmodel.PantryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val api = NetworkModule.api(applicationContext)
        val cookieJar = NetworkModule.cookieJar(applicationContext)

        val authRepo = AuthRepository(api, cookieJar)
        val pantryRepo = PantryRepository(api)
        val demoRepo = DemoRepository(api)

        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier) {
                    val authViewModel: AuthViewModel = viewModel(
                        factory = AuthViewModel.Factory(authRepo)
                    )
                    val pantryViewModel: PantryViewModel = viewModel(
                        factory = PantryViewModel.Factory(pantryRepo)
                    )
                    val demoViewModel: DemoViewModel = viewModel(
                        factory = DemoViewModel.Factory(demoRepo)
                    )

                    AppNavHost(
                        authViewModel = authViewModel,
                        pantryViewModel = pantryViewModel,
                        demoViewModel = demoViewModel
                    )
                }
            }
        }
    }
}
