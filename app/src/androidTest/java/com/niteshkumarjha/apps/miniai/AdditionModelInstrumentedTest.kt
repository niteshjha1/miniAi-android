package com.niteshkumarjha.apps.miniai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.niteshkumarjha.apps.miniai.data.inference.OnnxInferenceEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AdditionModelInstrumentedTest {

    @Test
    fun testAdditionModelInference() = runBlocking {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val assetPath = "models/addition_model.onnx"

        val inputStream = appContext.assets.open(assetPath)
        val tempFile = File(appContext.cacheDir, "test_addition_model.onnx")
        tempFile.outputStream().use { output ->
            inputStream.copyTo(output)
        }

        val engine = OnnxInferenceEngine()
        try {
            val loadResult = engine.loadModel(tempFile)
            assertTrue("Model should load successfully", loadResult.isSuccess)

            val inputA = 23.12f
            val inputB = 12.23f
            val expectedSum = 35.35f

            val inferenceResult = engine.runInference(floatArrayOf(inputA, inputB))
            assertTrue("Inference should run successfully", inferenceResult.isSuccess)

            val prediction = inferenceResult.getOrThrow().first()
            println("Prediction for $inputA + $inputB = $prediction (expected ~$expectedSum)")

            assertEquals(expectedSum, prediction, 0.05f)
        } finally {
            engine.close()
            tempFile.delete()
        }
    }
}
