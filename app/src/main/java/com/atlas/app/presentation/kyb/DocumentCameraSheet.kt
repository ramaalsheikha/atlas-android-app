package com.atlas.app.presentation.kyb

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.atlas.app.R
import com.atlas.app.presentation.common.GhostButton
import com.atlas.app.presentation.common.LoadingContent
import com.atlas.app.presentation.common.PrimaryButton
import com.atlas.app.presentation.common.SectionLabel
import com.atlas.app.presentation.theme.Gold
import com.atlas.app.presentation.theme.Ink
import com.atlas.app.presentation.theme.InkMuted
import com.atlas.app.presentation.theme.Paper
import java.io.File

@Composable
fun DocumentCameraSheet(
    onCaptured: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var denied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result ->
        granted = result
        denied = !result
    }

    LaunchedEffect(Unit) {
        if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink)
        ) {
            when {
                granted -> CameraCaptureContent(onCaptured = onCaptured, onDismiss = onDismiss)
                denied -> PermissionDeniedContent(onDismiss = onDismiss)
                else -> LoadingContent()
            }
        }
    }
}

@Composable
private fun CameraCaptureContent(
    onCaptured: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val providerHolder = remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var capturing by remember { mutableStateOf(false) }
    var captureFailed by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { providerHolder.value?.unbindAll() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel(text = stringResource(R.string.kyb_camera_section))
            Text(
                text = stringResource(R.string.kyb_camera_title),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineSmall,
                color = Paper
            )
            Text(
                text = stringResource(R.string.kyb_camera_hint),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        val providerFuture = ProcessCameraProvider.getInstance(ctx)
                        providerFuture.addListener({
                            val provider = providerFuture.get()
                            providerHolder.value = provider
                            val preview = Preview.Builder().build()
                            preview.setSurfaceProvider(previewView.surfaceProvider)
                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(modifier = Modifier.padding(24.dp)) {
            if (captureFailed) {
                Text(
                    text = stringResource(R.string.kyb_camera_error),
                    modifier = Modifier.padding(bottom = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Gold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = stringResource(R.string.kyb_camera_capture),
                    onClick = {
                        if (capturing) return@PrimaryButton
                        capturing = true
                        captureFailed = false
                        val file = File(
                            context.cacheDir,
                            "atlas_capture_${System.currentTimeMillis()}.jpg"
                        )
                        imageCapture.takePicture(
                            ImageCapture.OutputFileOptions.Builder(file).build(),
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    onCaptured(Uri.fromFile(file).toString())
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    capturing = false
                                    captureFailed = true
                                }
                            }
                        )
                    },
                    modifier = Modifier.weight(1f),
                    loading = capturing,
                    containerColor = Gold,
                    contentColor = Ink
                )
                GhostButton(
                    text = stringResource(R.string.ext_close),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    enabled = !capturing
                )
            }
        }
    }
}

@Composable
private fun PermissionDeniedContent(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.kyb_camera_permission_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Paper,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.kyb_camera_permission_body),
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center
        )
        GhostButton(text = stringResource(R.string.ext_close), onClick = onDismiss)
    }
}
