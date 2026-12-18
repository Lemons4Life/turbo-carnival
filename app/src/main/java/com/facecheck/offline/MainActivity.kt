package com.facecheck.offline

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var detailView: TextView
    private var pendingImageUri: Uri? = null
    private var pendingRequestId: String? = null
    private var detectionStarted = false
    private var dashboardVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == ACTION_DETECT) {
            handleRequest(intent)
        } else {
            showDashboard()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        detectionStarted = false
        if (intent.action == ACTION_DETECT) handleRequest(intent) else showDashboard()
    }

    private fun showDashboard(message: String = "ProtectionPlus is ready") {
        dashboardVisible = true
        val navy = Color.rgb(13, 20, 38)
        val card = Color.rgb(24, 35, 58)
        val cyan = Color.rgb(72, 210, 220)
        val white = Color.WHITE
        val muted = Color.rgb(173, 187, 207)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "PROTECTIONPLUS"
            textSize = 27f
            setTextColor(white)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        content.addView(TextView(this).apply {
            text = "PERSONAL SECURITY SYSTEM  •  BETA"
            textSize = 11f
            setTextColor(cyan)
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(22))
        })

        statusView = TextView(this).apply {
            text = "●  SYSTEM READY"
            textSize = 19f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(dp(16), dp(17), dp(16), dp(8))
            setBackgroundColor(card)
        }
        content.addView(statusView, cardParams())
        detailView = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(16), 0, dp(16), dp(17))
            setBackgroundColor(card)
        }
        content.addView(detailView, cardParams())

        section(content, "AUTHENTICATION", white)
        infoCard(content, "01  DEVICE CREDENTIAL", "Android fingerprint / PIN / password", card, muted, white)
        infoCard(content, "02  FACE SCANNER", "On-device ML Kit face detection • Offline", card, muted, white)
        infoCard(content, "03  AUTOMATION", "MacroDroid intent integration enabled", card, muted, white)

        section(content, "SECURITY ACTIVITY", white)
        infoCard(content, "LATEST RESULT", message, card, muted, white)
        infoCard(content, "PRIVACY", "Images are processed locally. No network permission is included.", card, muted, white)

        val scan = Button(this).apply {
            text = "SCAN FACE NOW"
            textSize = 16f
            setTextColor(Color.BLACK)
            setBackgroundColor(cyan)
            isAllCaps = false
            setOnClickListener { startCameraScan() }
        }
        content.addView(scan, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(20) })

        val help = TextView(this).apply {
            text = "MacroDroid can also send an image_path to the built-in scanner.\n\nProtectionPlus does not replace Android's lock screen or biometric authentication. Face detection only confirms that a face appears in an image; it is not identity matching or liveness detection."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(4), dp(18), dp(4), dp(18))
        }
        content.addView(help)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun cardParams() = LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(2)
    }

    private fun section(parent: LinearLayout, title: String, color: Int) {
        parent.addView(TextView(this).apply {
            text = title
            textSize = 13f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(color)
            setPadding(dp(2), dp(18), 0, dp(8))
        })
    }

    private fun infoCard(parent: LinearLayout, title: String, body: String, background: Int, muted: Int, foreground: Int) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            setBackgroundColor(background)
        }
        box.addView(TextView(this).apply {
            text = title
            textSize = 12f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(foreground)
        })
        box.addView(TextView(this).apply {
            text = body
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(4), 0, 0)
        })
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    }

    private fun startCameraScan() {
        try {
            val dir = File(cacheDir, "scans").apply { mkdirs() }
            val image = File(dir, "protectionplus_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", image)
            pendingImageUri = uri
            val camera = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(android.provider.MediaStore.EXTRA_OUTPUT, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
            startActivityForResult(camera, REQUEST_CAMERA)
        } catch (e: Exception) {
            showDashboard("Could not open camera: ${e.localizedMessage ?: "camera unavailable"}")
        }
    }

    @Deprecated("Camera result callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CAMERA) {
            val uri = pendingImageUri
            if (resultCode == RESULT_OK && uri != null) runDetection(uri)
            else showDashboard("Scan cancelled. No image was processed.")
        }
    }

    private fun handleRequest(request: Intent) {
        if (detectionStarted) return
        pendingRequestId = request.getStringExtra(EXTRA_REQUEST_ID)
        val imageUri = extractImageUri(request)
        if (imageUri == null) {
            finishWithError("No image was supplied. Provide image_path or image_uri.")
            return
        }
        pendingImageUri = imageUri
        if (needsLegacyStoragePermission(imageUri) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), REQUEST_READ_STORAGE)
            return
        }
        runDetection(imageUri)
    }

    private fun extractImageUri(request: Intent): Uri? {
        val path = request.getStringExtra(EXTRA_IMAGE_PATH)?.trim()
        if (!path.isNullOrEmpty()) return if (path.startsWith("content://") || path.startsWith("file://")) Uri.parse(path) else Uri.fromFile(File(path))
        request.getStringExtra(EXTRA_IMAGE_URI)?.trim()?.takeIf { it.isNotEmpty() }?.let { return Uri.parse(it) }
        request.data?.let { return it }
        @Suppress("DEPRECATION")
        return request.getParcelableExtra(Intent.EXTRA_STREAM)
    }

    private fun needsLegacyStoragePermission(uri: Uri): Boolean {
        if (uri.scheme != "file") return false
        val path = uri.path ?: return false
        return path.startsWith(Environment.getExternalStorageDirectory().absolutePath)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_READ_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) pendingImageUri?.let { runDetection(it) }
            else finishWithError("Storage permission denied. Grant access or provide a readable content URI.")
        }
    }

    private fun runDetection(uri: Uri) {
        if (detectionStarted) return
        detectionStarted = true
        if (!dashboardVisible) showStatusScreen("Checking image for faces…") else updateStatus("SCANNING…", "Running offline face detection")
        val image = try { InputImage.fromFilePath(this, uri) }
        catch (e: Exception) { finishWithError(e.localizedMessage ?: "Could not open image."); return }
        val options = FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE).build()
        val detector = FaceDetection.getClient(options)
        detector.process(image)
            .addOnSuccessListener { faces ->
                val found = faces.isNotEmpty()
                val message = if (found) "Face detected • ${faces.size} face(s)" else "No face detected"
                sendResult(found, faces.size, "")
                updateStatus(if (found) "FACE DETECTED" else "NO FACE FOUND", message)
                detector.close()
                if (!dashboardVisible) window.decorView.postDelayed({ finish() }, 900)
                pendingImageUri?.let { if (it.scheme == "content" && it.authority == "$packageName.fileprovider") File(cacheDir, "scans").listFiles()?.filter { f -> f.name.startsWith("protectionplus_") }?.forEach { f -> f.delete() } }
            }
            .addOnFailureListener { e -> detector.close(); finishWithError(e.localizedMessage ?: "Face detection failed.") }
    }

    private fun showStatusScreen(message: String) {
        dashboardVisible = false
        statusView = TextView(this).apply { textSize = 18f; gravity = Gravity.CENTER; setPadding(28, 28, 28, 28) }
        setContentView(statusView)
        statusView.text = message
    }

    private fun showStatus(message: String) { showStatusScreen(message) }
    private fun updateStatus(title: String, detail: String) {
        if (dashboardVisible) {
            statusView.text = "●  $title"
            detailView.text = detail
        } else statusView.text = "$title\n\n$detail"
    }

    private fun finishWithError(message: String) {
        sendResult(false, 0, message)
        if (dashboardVisible) updateStatus("SCAN ERROR", message) else showStatus("ProtectionPlus error: $message")
        if (!dashboardVisible) window.decorView.postDelayed({ finish() }, 900)
    }

    private fun sendResult(faceDetected: Boolean, faceCount: Int, error: String) {
        val result = Intent(ACTION_RESULT).setPackage(MACRODROID_PACKAGE).apply {
            putExtra(EXTRA_FACE_DETECTED, faceDetected)
            putExtra(EXTRA_FACE_COUNT, faceCount)
            putExtra(EXTRA_RESULT, if (faceDetected) "TRUE" else "FALSE")
            putExtra(EXTRA_ERROR, error)
            putExtra(EXTRA_REQUEST_ID, pendingRequestId ?: "")
        }
        sendBroadcast(result)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val ACTION_DETECT = "com.facecheck.offline.DETECT"
        const val ACTION_RESULT = "com.facecheck.offline.RESULT"
        const val EXTRA_IMAGE_PATH = "image_path"
        const val EXTRA_IMAGE_URI = "image_uri"
        const val EXTRA_REQUEST_ID = "request_id"
        const val EXTRA_FACE_DETECTED = "face_detected"
        const val EXTRA_FACE_COUNT = "face_count"
        const val EXTRA_RESULT = "result"
        const val EXTRA_ERROR = "error"
        private const val MACRODROID_PACKAGE = "com.arlosoft.macrodroid"
        private const val REQUEST_READ_STORAGE = 701
        private const val REQUEST_CAMERA = 702
    }
}
