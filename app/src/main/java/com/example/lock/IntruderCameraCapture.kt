package com.example.lock

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.util.concurrent.Executors

object IntruderCameraCapture {
  private val cameraExecutor = Executors.newSingleThreadExecutor()

  fun captureSilentSelfie(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    onCaptured: (String) -> Unit,
    onError: (Throwable) -> Unit = {},
  ) {
    if (
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return
    }

    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener(
      {
        runCatching {
            val cameraProvider = cameraProviderFuture.get()
            if (!cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
              return@runCatching
            }

            val imageCapture =
              ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
              lifecycleOwner,
              CameraSelector.DEFAULT_FRONT_CAMERA,
              imageCapture,
            )

            val dir = File(context.filesDir, "intruders").apply { mkdirs() }
            val outputFile = File(dir, "intruder_${System.currentTimeMillis()}.jpg")
            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

            imageCapture.takePicture(
              outputOptions,
              cameraExecutor,
              object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                  ContextCompat.getMainExecutor(context).execute {
                    runCatching { cameraProvider.unbindAll() }
                    onCaptured(outputFile.absolutePath)
                  }
                }

                override fun onError(exception: ImageCaptureException) {
                  ContextCompat.getMainExecutor(context).execute {
                    runCatching { cameraProvider.unbindAll() }
                    onError(exception)
                  }
                }
              },
            )
          }
          .onFailure { onError(it) }
      },
      ContextCompat.getMainExecutor(context),
    )
  }
}
