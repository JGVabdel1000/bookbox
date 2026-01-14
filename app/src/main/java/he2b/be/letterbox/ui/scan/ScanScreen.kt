package he2b.be.letterbox.ui.scan

import android.Manifest
import he2b.be.letterbox.util.AppLogger
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import he2b.be.letterbox.R
import java.util.concurrent.Executors

/**
 * Barcode scanner screen.
 * Uses ML Kit for real-time barcode detection via device camera.
 * Features:
 * - Live camera preview with CameraX integration
 * - Real-time ISBN barcode recognition (linear barcodes)
 * - Automatic book search by ISBN
 * - Requires camera permission (requested via Accompanist)
 * - Navigates to search results upon successful scan
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(
    navController: NavHostController,
    viewModel: ScanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Redirect to ResultsScreen when ISBN is scanned
    LaunchedEffect(uiState.scannedIsbn) {
        uiState.scannedIsbn?.let { isbn ->
            navController.navigate("results/$isbn") {
                popUpTo("scan") { inclusive = false }
            }
            viewModel.resetScan()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            !cameraPermissionState.status.isGranted -> {
                // Demander la permission
                PermissionRequestScreen(
                    onRequestPermission = { cameraPermissionState.launchPermissionRequest() }
                )
            }
            uiState.errorMessage != null -> {
                // Afficher l'erreur
                val errorMsg = uiState.errorMessage
                ErrorScreen(
                    message = errorMsg ?: "Unknown error",
                    onRetry = { viewModel.resetScan() }
                )
            }
            uiState.isScanning -> {
                // Show camera and scanner
                CameraPreviewScreen(
                    onBarcodeScanned = { barcode ->
                        viewModel.onBarcodeScanned(barcode)
                    },
                    onError = { error ->
                        viewModel.onError(error)
                    }
                )
            }
        }
    }
}

@Composable
fun PermissionRequestScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.camera_permission_required),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = stringResource(R.string.camera_permission_message),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(onClick = onRequestPermission) {
            Text(stringResource(R.string.allow_camera_access))
        }
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.scan_error_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun CameraPreviewScreen(
    onBarcodeScanned: (String) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }

    // Ensure resources are released to avoid leaks
    DisposableEffect(Unit) {
        onDispose {
            try {
                barcodeScanner.close()
            } catch (_: Exception) {}
            executor.shutdown()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    // Preview
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // Image Analysis pour scanner les codes-barres
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(executor) { imageProxy ->
                                processImageProxy(
                                    imageProxy = imageProxy,
                                    barcodeScanner = barcodeScanner,
                                    onBarcodeScanned = onBarcodeScanned,
                                    onError = onError
                                )
                            }
                        }

                    // Select back camera
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        AppLogger.e("CameraPreview", "Erreur de liaison caméra", e)
                        onError("Erreur d'initialisation de la caméra: ${e.message}")
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay avec instructions
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            )
        ) {
            Text(
                text = stringResource(R.string.scan_instruction),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // Viewfinder frame
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(280.dp, 200.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium,
                border = androidx.compose.foundation.BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.primary
                )
            ) {}
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImageProxy(
    imageProxy: ImageProxy,
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    onBarcodeScanned: (String) -> Unit,
    onError: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    when (barcode.valueType) {
                        Barcode.TYPE_ISBN -> {
                            barcode.rawValue?.let { isbn ->
                                AppLogger.d("BarcodeScanner", "ISBN trouvé: $isbn")
                                onBarcodeScanned(isbn)
                            }
                        }
                        Barcode.TYPE_TEXT,
                        Barcode.TYPE_PRODUCT -> {
                            // Some ISBN codes are detected as TEXT or PRODUCT
                            barcode.rawValue?.let { value ->
                                // Check if it is an ISBN (10 or 13 digits)
                                if (value.matches(Regex("^\\d{10}(\\d{3})?$"))) {
                                    AppLogger.d("BarcodeScanner", "ISBN trouvé (comme texte): $value")
                                    onBarcodeScanned(value)
                                }
                            }
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                AppLogger.e("BarcodeScanner", "Erreur de scan", e)
                onError("Erreur de scan: ${e.message}")
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}