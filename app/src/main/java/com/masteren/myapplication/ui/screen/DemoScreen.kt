package com.masteren.myapplication.ui.screen

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.masteren.myapplication.model.UiState
import com.masteren.myapplication.ui.component.AppBackground
import com.masteren.myapplication.viewmodel.AuthViewModel
import com.masteren.myapplication.viewmodel.DemoViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun DemoScreen(
    modifier: Modifier,
    authViewModel: AuthViewModel,
    demoViewModel: DemoViewModel,
    onUnauthorized: () -> Unit
) {
    val context = LocalContext.current
    val sampleState by demoViewModel.sampleState.collectAsState()
    val selectedImageUrl by demoViewModel.selectedImageUrl.collectAsState()
    val recognizeState by demoViewModel.recognizeState.collectAsState()
    val saveState by demoViewModel.saveState.collectAsState()
    val source by demoViewModel.source.collectAsState()
    val candidateCount by demoViewModel.candidateCount.collectAsState()
    val logoutState by authViewModel.logoutState.collectAsState()

    var showCameraPanel by remember { mutableStateOf(false) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) {
            notice = "画像の選択をキャンセルしました"
            return@rememberLauncherForActivityResult
        }
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        if (bytes != null) {
            demoViewModel.recognizeByGalleryBytes(bytes)
        } else {
            notice = "画像の読み込みに失敗しました"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCameraPanel = true
            permissionDenied = false
        } else {
            permissionDenied = true
            notice = "カメラ権限が拒否されました"
        }
    }

    LaunchedEffect(Unit) {
        authViewModel.clearLogoutState()
        demoViewModel.loadSamples()
    }

    LaunchedEffect(sampleState, recognizeState, saveState, logoutState) {
        val sampleError = sampleState as? UiState.Error
        val recognizeError = recognizeState as? UiState.Error
        val saveError = saveState as? UiState.Error
        if (sampleError?.code == 401 || recognizeError?.code == 401 || saveError?.code == 401) {
            onUnauthorized()
        }
        if (logoutState is UiState.Success) {
            onUnauthorized()
        }
    }

    AppBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("デモ認識", style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { demoViewModel.loadSamples() },
                        modifier = Modifier
                            .height(36.dp)
                            .widthIn(min = 0.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "サンプル更新",
                            maxLines = 1,
                            softWrap = false,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = { authViewModel.logout() },
                        modifier = Modifier
                            .height(36.dp)
                            .widthIn(min = 0.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ログアウト",
                            maxLines = 1,
                            softWrap = false,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xA8121A2A)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "入力元: ${sourceLabel(source)}",
                        color = Color(0xFFD7E6FF)
                    )

                    when (val s = sampleState) {
                        UiState.Loading -> Text("サンプル画像を読み込み中...")
                        is UiState.Success -> Text("候補 ${candidateCount} 件 / 表示 ${s.data.size} 件")
                        is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                        UiState.Idle -> Text("サンプルを更新してください")
                    }

                    notice?.let {
                        Text(it, color = Color(0xFFEFCB68))
                    }

                    if (permissionDenied) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("カメラ権限が必要です", color = MaterialTheme.colorScheme.error)
                            Button(onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            }) {
                                Text("設定を開く")
                            }
                        }
                    }

                    SampleGrid(
                        sampleState = sampleState,
                        selectedImageUrl = selectedImageUrl,
                        onSelect = {
                            demoViewModel.selectImage(it)
                            previewImageUrl = it
                        }
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { galleryPicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                            Text("画像を選ぶ")
                        }
                        Button(onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                                == android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                showCameraPanel = true
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }, modifier = Modifier.weight(1f)) {
                            Text("カメラ撮影")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { demoViewModel.recognizeSelectedImage() },
                            enabled = selectedImageUrl != null && recognizeState !is UiState.Loading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("サンプル認識")
                        }

                        val saveEnabled = recognizeState is UiState.Success && saveState !is UiState.Loading && source != "camera"
                        Button(
                            onClick = { demoViewModel.saveRecognizedItems() },
                            enabled = saveEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("在庫に保存")
                        }
                    }

                    if (source == "camera") {
                        Text("カメラ撮影モードはデモ表示のみで、在庫保存はできません。", color = Color(0xFFEFCB68))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (saveState is UiState.Loading) {
                Text("保存中...")
            }
            if (saveState is UiState.Success) {
                Text("${(saveState as UiState.Success<Int>).data} 件を在庫に保存しました", color = Color(0xFF4CD67F))
                LaunchedEffect(saveState) { demoViewModel.clearSaveState() }
            }
            if (saveState is UiState.Error) {
                Text((saveState as UiState.Error).message, color = MaterialTheme.colorScheme.error)
            }

            when (val state = recognizeState) {
                UiState.Idle -> Text("認識結果はまだありません")
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (source == "camera") {
                                notice = "再撮影してお試しください"
                            } else {
                                demoViewModel.recognizeSelectedImage()
                            }
                        }) {
                            Text("再試行")
                        }
                    }
                }
                is UiState.Success -> {
                    Text("認識結果", color = Color(0xFFD7E6FF))
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.data.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xB0142030))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(item.name ?: item.nameJa ?: "不明")
                                    item.confidence?.let { conf ->
                                        Text("信頼度: ${formatConfidence(conf)}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCameraPanel) {
            CameraCapturePanel(
                onCancel = {
                    showCameraPanel = false
                    notice = "撮影をキャンセルしました"
                },
                onCaptured = { file ->
                    showCameraPanel = false
                    val bytes = prepareCameraBytes(file)
                    demoViewModel.recognizeByCameraBytes(bytes)
                    notice = "撮影完了。認識中..."
                },
                onError = { msg ->
                    showCameraPanel = false
                    notice = msg
                }
            )
        }

        previewImageUrl?.let { url ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC000000))
                    .clickable { previewImageUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
        }
    }
}

@Composable
private fun SampleGrid(
    sampleState: UiState<List<String>>,
    selectedImageUrl: String?,
    onSelect: (String) -> Unit
) {
    when (sampleState) {
        UiState.Idle, UiState.Loading -> {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
        }

        is UiState.Error -> {
            Text(sampleState.message, color = MaterialTheme.colorScheme.error)
        }

        is UiState.Success -> {
            if (sampleState.data.isEmpty()) {
                Text("No sample images")
                return
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sampleState.data) { url ->
                    val selected = selectedImageUrl == url
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(0xFF58A6FF) else Color(0x553A4A66),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(Color(0x22000000))
                            .clickable { onSelect(url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraCapturePanel(
    onCancel: () -> Unit,
    onCaptured: (File) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setJpegQuality(90)
                    .build()
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )
                imageCapture = capture
            } catch (e: Exception) {
                onError("カメラ初期化に失敗しました: ${e.message}")
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            runCatching {
                cameraProviderFuture.get().unbindAll()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .background(Color(0xFF101820), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onCancel) { Text("キャンセル") }
                Button(onClick = {
                    val capture = imageCapture
                    if (capture == null) {
                        onError("カメラの準備が完了していません")
                        return@Button
                    }
                    val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                    val options = ImageCapture.OutputFileOptions.Builder(file).build()
                    capture.takePicture(
                        options,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                onCaptured(file)
                            }

                            override fun onError(exception: ImageCaptureException) {
                                onError("撮影に失敗しました: ${exception.message}")
                            }
                        }
                    )
                }) {
                    Text("撮影")
                }
            }
        }
    }
}

private fun sourceLabel(source: String): String {
    return when (source) {
        "camera" -> "カメラ"
        "gallery" -> "ギャラリー"
        else -> source
    }
}

private fun formatConfidence(confidence: Double): String {
    val ratio = if (confidence > 1.0) confidence / 100.0 else confidence
    val pct = (ratio * 100.0).coerceIn(0.0, 100.0)
    return String.format("%.1f%%", pct)
}

private fun prepareCameraBytes(file: File): ByteArray {
    val origin = file.readBytes()
    val bitmap = BitmapFactory.decodeByteArray(origin, 0, origin.size) ?: return origin

    val degree = runCatching {
        when (ExifInterface(file.absolutePath).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)

    val rotated = if (degree != 0f) {
        Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            Matrix().apply { postRotate(degree) },
            true
        )
    } else {
        bitmap
    }

    val scaled = resizeIfNeeded(rotated, maxSide = 1600)
    return bitmapToJpegBytes(scaled, quality = 88)
}

private fun resizeIfNeeded(src: Bitmap, maxSide: Int): Bitmap {
    val w = src.width
    val h = src.height
    val longest = maxOf(w, h)
    if (longest <= maxSide) return src

    val scale = maxSide.toFloat() / longest.toFloat()
    val nw = (w * scale).toInt().coerceAtLeast(1)
    val nh = (h * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(src, nw, nh, true)
}

private fun bitmapToJpegBytes(bitmap: Bitmap, quality: Int): ByteArray {
    val tmp = File.createTempFile("camera_upload_", ".jpg")
    FileOutputStream(tmp).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    }
    return tmp.readBytes().also { tmp.delete() }
}
