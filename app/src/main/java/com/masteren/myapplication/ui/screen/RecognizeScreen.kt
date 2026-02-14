package com.masteren.myapplication.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.ui.component.AppBackground
import com.masteren.myapplication.viewmodel.RecognizeViewModel

@Composable
fun RecognizeScreen(
    modifier: Modifier,
    recognizeViewModel: RecognizeViewModel,
    onUnauthorized: () -> Unit
) {
    val state by recognizeViewModel.state.collectAsState()
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedUri = uri
        recognizeViewModel.reset()
    }

    LaunchedEffect(state) {
        val error = state as? UiState.Error
        if (error?.code == 401) onUnauthorized()
    }

    AppBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("AI Recognize", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (selectedUri == null) "Choose Image" else "Change Image")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val uri = selectedUri ?: return@Button
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null) recognizeViewModel.recognize(bytes)
                },
                enabled = selectedUri != null && state !is UiState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Upload & Recognize")
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val current = state) {
                UiState.Idle -> Text("Pick an image to start")
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> {
                    Text(current.message, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        val uri = selectedUri ?: return@Button
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        if (bytes != null) recognizeViewModel.recognize(bytes)
                    }) {
                        Text("Retry")
                    }
                }
                is UiState.Success -> {
                    if (current.data.isEmpty()) {
                        Text("No items recognized")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(current.data) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xB0142030))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            item.name ?: item.nameJa ?: "Unknown",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text("Qty: ${item.quantity ?: 0.0} ${item.unit ?: ""}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
