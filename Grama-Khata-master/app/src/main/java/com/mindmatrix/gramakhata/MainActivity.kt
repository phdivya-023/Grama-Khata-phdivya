package com.mindmatrix.gramakhata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindmatrix.gramakhata.ui.GramaKhataApp
import com.mindmatrix.gramakhata.ui.GramaKhataViewModel
import com.mindmatrix.gramakhata.ui.GramaKhataViewModelFactory
import com.mindmatrix.gramakhata.ui.theme.GramaKhataTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as GramaKhataApplication).repository

        setContent {
            GramaKhataTheme {
                val viewModel: GramaKhataViewModel = viewModel(
                    factory = GramaKhataViewModelFactory(repository)
                )
                GramaKhataApp(viewModel = viewModel)
            }
        }
    }
}
