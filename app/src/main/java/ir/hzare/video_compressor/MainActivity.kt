package ir.hzare.video_compressor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentScreen by remember { mutableStateOf("welcome") }
            val primaryGreen = Color(0xFF2E7D32)
            val darkBrown = Color(0xFF4E342E)
            val bgCream = Color(0xFFEFEBE9)

            Surface(modifier = Modifier.fillMaxSize(), color = bgCream) {
                if (currentScreen == "welcome") {
                    WelcomeScreen(
                        primaryGreen = primaryGreen,
                        darkBrown = darkBrown,
                        onEnter = { currentScreen = "compressor" }
                    )
                } else {
                    CompressorScreen(
                        primaryGreen = primaryGreen,
                        darkBrown = darkBrown,
                        onBack = { currentScreen = "welcome" }
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(primaryGreen: Color, darkBrown: Color, onEnter: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "مهندس حسین زارع",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkBrown
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "سیستم هوشمند فشرده‌سازی ویدیو",
                    fontSize = 14.sp,
                    color = primaryGreen
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onEnter,
                    colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(text = "ورود به برنامه", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CompressorScreen(primaryGreen: Color, darkBrown: Color, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var statusText by remember { mutableStateOf("ویدیویی انتخاب نشده است") }
    var isProcessing by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            statusText = "ویدیو انتخاب شد. آماده فشردن."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(onClick = onBack) {
                Text(text = "← بازگشت", color = darkBrown, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "فشرده‌ساز آفلاین ویدیو",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = darkBrown
            )
            Spacer(modifier = Modifier.height(24.dp))

            // کادر آپلود در میانه صفحه
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = { launcher.launch("video/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = darkBrown),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "انتخاب ویدیو از حافظه")
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = statusText,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // کلید فشردن ویدیو
        Button(
            onClick = {
                val uri = selectedUri
                if (uri == null) {
                    statusText = "لطفاً ابتدا یک ویدیو انتخاب کنید!"
                    return@Button
                }
                isProcessing = true
                statusText = "در حال فشرده‌سازی واقعی ویدیو..."

                val outputDir = context.getExternalFilesDir(null) ?: context.filesDir
                val outputFile = File(outputDir, "compressed_${System.currentTimeMillis()}.mp4")

                val transformer = Transformer.Builder(context)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, result: ExportResult) {
                            isProcessing = false
                            statusText = "انجام شد! ذخیره در: ${outputFile.absolutePath}"
                        }

                        override fun onError(
                            composition: Composition,
                            result: ExportResult,
                            exception: ExportException
                        ) {
                            isProcessing = false
                            statusText = "خطا در پردازش: ${exception.localizedMessage}"
                        }
                    })
                    .build()

                val mediaItem = MediaItem.fromUri(uri)
                val editedMediaItem = EditedMediaItem.Builder(mediaItem).build()
                try {
                    transformer.start(editedMediaItem, outputFile.absolutePath)
                } catch (e: Exception) {
                    isProcessing = false
                    statusText = "خطا: ${e.localizedMessage}"
                }
            },
            enabled = !isProcessing,
            colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(55.dp)
        ) {
            Text(
                text = if (isProcessing) "در حال فشرده‌سازی..." else "فشردن ویدیو",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
