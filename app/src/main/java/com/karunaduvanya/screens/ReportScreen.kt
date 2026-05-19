package com.karunaduvanya.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import androidx.navigation.NavController
import com.karunaduvanya.ui.theme.AlertRed
import com.karunaduvanya.viewmodels.ReportViewModel
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    viewModel: ReportViewModel = viewModel()
) {
    var selectedAnimal by remember { mutableStateOf("") }
    val animals = listOf("Elephant", "Tiger", "Wild Boar", "Leopard", "Gaur", "Other")

    val identificationResult by viewModel.identificationResult.collectAsState()
    val isIdentifying by viewModel.isIdentifying.collectAsState()
    
    var isSubmitting by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Automatically select the identified animal
    LaunchedEffect(identificationResult) {
        if (identificationResult != null && identificationResult != "Unknown" && !identificationResult!!.contains("Error")) {
            val matched = animals.find { identificationResult!!.contains(it, ignoreCase = true) }
            if (matched != null) {
                selectedAnimal = matched
            } else {
                selectedAnimal = "Other"
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            uri?.let {
                // Convert Image URI to Base64
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    val outputStream = ByteArrayOutputStream()
                    // Compress to avoid sending huge payloads to API
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
                    val byteArray = outputStream.toByteArray()
                    val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                    
                    viewModel.identifyImage(base64String)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Sighting") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Select Animal Sighted:", style = MaterialTheme.typography.titleMedium)
            
            Column {
                animals.forEach { animal ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (animal == selectedAnimal),
                            onClick = { selectedAnimal = animal }
                        )
                        Text(text = animal)
                    }
                }
            }

            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isIdentifying
            ) {
                if (isIdentifying) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Identify via Image (AI)")
                }
            }

            if (identificationResult != null) {
                Text(
                    text = "AI Result: $identificationResult", 
                    color = if (identificationResult!!.contains("Error")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = { /* Fetch Location Placeholder */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Use Current Location")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (!isSubmitting) {
                        isSubmitting = true
                        viewModel.submitAlert(selectedAnimal, onSuccess = {
                            Toast.makeText(context, "Alert Added Successfully!", Toast.LENGTH_SHORT).show()
                            // Reset the form
                            selectedAnimal = ""
                            viewModel.clearIdentificationResult()
                            isSubmitting = false
                            navController.navigateUp()
                        }, onFailure = {
                            Toast.makeText(context, "Failed to add alert. Try again.", Toast.LENGTH_SHORT).show()
                            isSubmitting = false
                        })
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isSubmitting && selectedAnimal.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Submit Alert", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
