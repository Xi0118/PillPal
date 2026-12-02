package com.pillpal.ui.screens.scan

import android.Manifest
import android.content.pm.PackageManager
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillpal.domain.model.ParsedMedicineLabel
import com.pillpal.ui.components.ScreenHeader
import com.pillpal.ui.theme.PillPalGreen
import com.pillpal.ui.theme.PillPalRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ScanScreen(
    onBack: () -> Unit,
    onBackfill: (ParsedMedicineLabel) -> Unit,
    onManualEntry: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onPermissionResult(granted) }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            viewModel.onPermissionResult(true)
        }
    }

    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(state.permissionGranted) {
        if (state.permissionGranted == true) {
            runCatching {
                val provider = withContext(Dispatchers.IO) {
                    ProcessCameraProvider.getInstance(context).get()
                }
                imageCapture.targetRotation =
                    previewView.display?.rotation ?: Surface.ROTATION_0
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            }
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScreenHeader(title = "扫描标签", onBack = onBack, modifier = Modifier.padding(horizontal = 16.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (state.permissionGranted == true) {
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                    FramingOverlay(modifier = Modifier.align(Alignment.Center))
                } else {
                    PermissionPlaceholder(
                        granted = state.permissionGranted,
                        onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (state.permissionGranted == true) {
                    StatusBubble(
                        status = state.status,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (state.status) {
                    ScanStatus.SUCCESS -> {
                        state.parsed?.let { ReviewCard(it) }
                        Button(
                            onClick = { state.parsed?.let(onBackfill) },
                            enabled = state.parsed != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PillPalGreen)
                        ) {
                            Text("确认，填入表单", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = viewModel::reset,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("重新扫描")
                        }
                    }
                    else -> {
                        Button(
                            onClick = {
                                val executor = ContextCompat.getMainExecutor(context)
                                imageCapture.takePicture(
                                    executor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            viewModel.recognize(image)
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            viewModel.onCaptureError()
                                        }
                                    }
                                )
                            },
                            enabled = state.permissionGranted == true && state.status != ScanStatus.READING,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PillPalGreen)
                        ) {
                            Text(
                                if (state.status == ScanStatus.READING) "识别中…" else "扫描",
                                color = Color.White
                            )
                        }
                    }
                }

                TextButton(onClick = onManualEntry, modifier = Modifier.fillMaxWidth()) {
                    Text("手动录入")
                }
            }
        }
    }
}

@Composable
private fun FramingOverlay(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .border(2.dp, Color.White, RoundedCornerShape(16.dp))
        )
        Text(
            "将药品标签对准取景框",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StatusBubble(status: ScanStatus, modifier: Modifier = Modifier) {
    val (text, color) = when (status) {
        ScanStatus.READY -> "就绪" to PillPalGreen
        ScanStatus.READING -> "识别中…" to Color(0xFF1976D2)
        ScanStatus.ERROR -> "请重试" to PillPalRed
        ScanStatus.SUCCESS -> "识别成功" to PillPalGreen
    }
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun PermissionPlaceholder(
    granted: Boolean?,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (granted == false) {
            Text("需要相机权限才能扫描标签", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRequest) {
                Text("授权相机")
            }
        } else {
            CircularProgressIndicator()
            Spacer(Modifier.height(8.dp))
            Text("正在请求相机权限…", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ReviewCard(parsed: ParsedMedicineLabel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "识别结果（可在表单中修改）",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(4.dp))
            ReviewField("药品名", parsed.name)
            ReviewField("过期日期", parsed.expiryDate)
            ReviewField("剂量", parsed.dosage)
        }
    }
}

@Composable
private fun ReviewField(label: String, value: String?) {
    Row {
        Text(
            "$label：",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value ?: "未识别",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
