package ge.myaivideo.app

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyAiVideoScreen() }
    }
}

@Composable
fun MyAiVideoScreen() {
    var prompt by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("რეალისტური") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("აღწერე ვიდეოს იდეა.") }

    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { photo = it }

    val bitmap = remember(photo) {
        photo?.let {
            runCatching {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("My AI Video", style = MaterialTheme.typography.headlineLarge)
                Text("შენი პირადი AI ვიდეოსტუდია")

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("აღწერე შენი ვიდეო") },
                    placeholder = { Text("მაგალითად: ქართველი გმირი კოსმოსში...") }
                )

                Text("ვიდეოს სტილი")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("რეალისტური", "ანიმე").forEach {
                        FilterChip(
                            selected = style == it,
                            onClick = { style = it },
                            label = { Text(it) }
                        )
                    }
                }

                Text("ფოტო (არასავალდებულო)")
                Button(onClick = {
                    picker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }) {
                    Text("ფოტოს არჩევა")
                }

                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "არჩეული ფოტო",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Text("ხანგრძლივობა: მაქსიმუმ 2 წუთი")

                Button(
                    onClick = {
                        status = if (prompt.isBlank()) {
                            "ჯერ ჩაწერე ვიდეოს იდეა."
                        } else {
                            "მოთხოვნა მზადაა ($style). რეალური ვიდეოგენერაციისთვის საჭიროა AI სერვერის დაკავშირება."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ვიდეოს შექმნა")
                }

                HorizontalDivider()
                Text("ჩემი ვიდეოები", style = MaterialTheme.typography.titleLarge)
                Text("შექმნილი ვიდეოები აქ გამოჩნდება.")
                Text(status)
            }
        }
    }
}