package com.excuselab.app.feature.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.excuselab.app.core.components.EmptyState
import com.excuselab.app.core.components.ExcuseLabTopBar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resumeWithException

@Composable
fun CameraScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    fun hasPermission() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    var granted by remember { mutableStateOf(hasPermission()) }
    var answered by remember { mutableStateOf(false) }
    var photo by remember { mutableStateOf<ImageBitmap?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        answered = true
    }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.CAMERA) }
    LifecycleResumeEffect(Unit) {
        granted = hasPermission()
        onPauseOrDispose {}
    }

    Scaffold(topBar = { ExcuseLabTopBar(title = "Camera", onBack = onBack) }) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        val current = photo
        when {
            !granted && !answered -> Box(modifier)
            !granted -> {
                val canAsk = activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
                EmptyState(
                    title = "Camera permission needed",
                    message = "ExcuseLab uses the camera only to take a photo on this screen.",
                    modifier = modifier,
                    actionLabel = if (canAsk) "Allow camera" else "Open settings",
                    onAction = {
                        if (canAsk) {
                            launcher.launch(Manifest.permission.CAMERA)
                        } else {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                            )
                        }
                    },
                )
            }
            error != null -> EmptyState(
                title = "Camera unavailable",
                message = error.orEmpty(),
                modifier = modifier,
                actionLabel = "Try again",
                onAction = { error = null },
            )
            current != null -> Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(
                    bitmap = current,
                    contentDescription = "Captured photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                    Button(onClick = { photo = null }, modifier = Modifier.weight(1f)) { Text("Retake") }
                }
            }
            else -> CameraPreview(onPhoto = { photo = it }, onError = { error = it }, modifier = modifier)
        }
    }
}

@Composable
private fun CameraPreview(
    onPhoto: (ImageBitmap) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(Size(1280, 960), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER),
                    )
                    .build(),
            )
            .build()
    }
    var ready by remember { mutableStateOf(false) }
    var capturing by remember { mutableStateOf(false) }

    LaunchedEffect(lifecycleOwner) {
        val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        var provider: ProcessCameraProvider? = null
        try {
            provider = ProcessCameraProvider.awaitInstance(context)
            if (!provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                onError("This device has no rear camera.")
                return@LaunchedEffect
            }
            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
            ready = true
            awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError("Could not start the camera: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            ready = false
            provider?.unbind(preview, imageCapture)
        }
    }

    Box(modifier) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        Button(
            onClick = {
                capturing = true
                previewView.display?.rotation?.let { imageCapture.targetRotation = it }
                scope.launch {
                    try {
                        onPhoto(imageCapture.takePhoto())
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        onError("Could not take the photo: ${e.message ?: e.javaClass.simpleName}")
                    } finally {
                        capturing = false
                    }
                }
            },
            enabled = ready && !capturing,
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp),
        ) { Text(if (capturing) "Taking photo…" else "Take photo") }
    }
}

private suspend fun ImageCapture.takePhoto(): ImageBitmap = suspendCancellableCoroutine { cont ->
    takePicture(
        Dispatchers.Default.asExecutor(),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                cont.resumeWith(runCatching { image.use { it.toBitmap().rotated(it.imageInfo.rotationDegrees).asImageBitmap() } })
            }

            override fun onError(exception: ImageCaptureException) {
                cont.resumeWithException(exception)
            }
        },
    )
}

private fun Bitmap.rotated(degrees: Int): Bitmap =
    if (degrees == 0) this
    else Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees.toFloat()) }, true)
