package vn.edu.vlsc.mobileainhom2.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import vn.edu.vlsc.mobileainhom2.R
import vn.edu.vlsc.mobileainhom2.databinding.ActivityOcrScanBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class OcrScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOcrScanBinding
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var recognizer: TextRecognizer

    private var cameraProvider: ProcessCameraProvider? = null
    private var imageAnalysis: ImageAnalysis? = null

    @Volatile
    private var isPaused: Boolean = false
    private var latestText: String = ""

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            binding.tvOcrResult.setText(R.string.ocr_permission_denied)
            Toast.makeText(this, R.string.ocr_permission_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOcrScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        binding.btnPauseScan.setOnClickListener {
            isPaused = !isPaused
            binding.btnPauseScan.setText(
                if (isPaused) R.string.btn_resume_scan else R.string.btn_pause_scan
            )
        }

        binding.btnUseText.setOnClickListener {
            if (latestText.isBlank()) {
                Toast.makeText(this, R.string.ocr_empty_warning, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val resultIntent = Intent().putExtra(EXTRA_SCANNED_TEXT, latestText)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = binding.previewView.surfaceProvider
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(cameraExecutor, ::analyzeFrame) }
                imageAnalysis = analysis

                provider.unbindAll()
                provider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (e: Exception) {
                Log.e(TAG, "Camera initialization failed", e)
                binding.tvOcrResult.setText(R.string.ocr_camera_error)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun analyzeFrame(imageProxy: ImageProxy) {
        if (isPaused) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val text = visionText.text.trim()
                if (!isPaused && text.isNotBlank() && text != latestText) {
                    latestText = text
                    binding.tvOcrResult.text = text
                }
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "ML Kit OCR failed", error)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    override fun onDestroy() {
        imageAnalysis?.clearAnalyzer()
        cameraProvider?.unbindAll()
        imageAnalysis = null
        if (this::recognizer.isInitialized) {
            recognizer.close()
        }
        if (this::cameraExecutor.isInitialized) {
            cameraExecutor.shutdown()
        }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "OcrScanActivity"
        const val EXTRA_SCANNED_TEXT = "extra_scanned_text"
    }
}
