package com.tuapp.faceml

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var tvResultado: TextView

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageView.setImageURI(it)
            detectarRostros(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        tvResultado = findViewById(R.id.tvResultado)
        val btnSeleccionar: Button = findViewById(R.id.btnSeleccionar)

        btnSeleccionar.setOnClickListener {
            pickImage.launch("image/*")
        }
    }

    private fun detectarRostros(uri: Uri) {
        val image = InputImage.fromFilePath(this, uri)

        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()

        val detector = FaceDetection.getClient(options)

        detector.process(image)
            .addOnSuccessListener { faces ->
                if (faces.isEmpty()) {
                    tvResultado.text = "No se encontraron rostros."
                    return@addOnSuccessListener
                }

                val sb = StringBuilder()
                sb.append("Rostros encontrados: ${faces.size}\n\n")

                faces.forEachIndexed { index, face ->
                    val box = face.boundingBox
                    val sonrisa = face.smilingProbability
                    val ojoIzq = face.leftEyeOpenProbability
                    val ojoDer = face.rightEyeOpenProbability

                    sb.append("Rostro ${index + 1}:\n")
                    sb.append("  Coordenadas: left=${box.left}, top=${box.top}, right=${box.right}, bottom=${box.bottom}\n")
                    sb.append("  Probabilidad de sonrisa: ${formatear(sonrisa)}\n")
                    sb.append("  Probabilidad ojo izquierdo abierto: ${formatear(ojoIzq)}\n")
                    sb.append("  Probabilidad ojo derecho abierto: ${formatear(ojoDer)}\n\n")
                }

                tvResultado.text = sb.toString()
            }
            .addOnFailureListener { e ->
                tvResultado.text = "Error al detectar rostros: ${e.message}"
            }
    }

    private fun formatear(valor: Float?): String {
        return if (valor != null) "${(valor * 100).toInt()}%" else "No disponible"
    }
}