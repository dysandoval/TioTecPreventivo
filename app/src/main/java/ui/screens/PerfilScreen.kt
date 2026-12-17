package com.example.tiotecpreventivo.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.tiotecpreventivo.viewmodel.PerfilViewModel
import java.io.File
import java.io.IOException

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel,
    onContinuar: () -> Unit
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var tempUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var errorFoto by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        val pendiente = tempUri
        if (tomada && pendiente != null) imageUri = pendiente
        else pendiente?.let { context.contentResolver.delete(it, null, null) }
        tempUri = null
    }

    val tomarFoto: () -> Unit = {
        errorFoto = null
        try {
            val archivo = File.createTempFile("perfil_", ".jpg", File(context.cacheDir, "fotos").apply { mkdirs() })
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
            tempUri = uri
            cameraLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            tempUri?.let { context.contentResolver.delete(it, null, null) }
            tempUri = null
            errorFoto = "Este dispositivo no tiene una cámara disponible."
        } catch (_: IOException) {
            errorFoto = "No se pudo preparar la foto."
        } catch (_: SecurityException) {
            errorFoto = "No se pudo acceder a la cámara."
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
        if (permitido) tomarFoto() else errorFoto = "Puedes continuar sin foto o elegir una de la galería."
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            imageUri = uri
            errorFoto = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Crear perfil ficticio",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Completa los datos de prueba para continuar.",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Foto de perfil",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Sin foto",
                    modifier = Modifier.size(70.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        OutlinedButton(onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) tomarFoto()
            else permissionLauncher.launch(Manifest.permission.CAMERA)
        }) {
            Text(if (imageUri == null) "Tomar foto de perfil (Opcional)" else "Cambiar foto")
        }
        OutlinedButton(onClick = {
            galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text("Elegir foto de la galería") }
        errorFoto?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().testTag("perfil-nombre"),
            value = state.nombre,
            onValueChange = viewModel::cambiarNombre,
            label = { Text("Nombre ficticio") },
            enabled = !state.cargando,
            singleLine = true,
            isError = state.nombreError != null,
            trailingIcon = {
                if (state.nombreError != null) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error en nombre",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            supportingText = {
                state.nombreError?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().testTag("perfil-experiencia"),
            value = state.nivelExperiencia,
            onValueChange = viewModel::cambiarNivel,
            label = { Text("Nivel de experiencia digital") },
            placeholder = { Text("Ejemplo: Básico") },
            enabled = !state.cargando,
            singleLine = true,
            isError = state.nivelError != null,
            trailingIcon = {
                if (state.nivelError != null) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error en nivel",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            supportingText = {
                state.nivelError?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        )

        EstadoGuardado(
            cargando = state.cargando,
            guardado = state.perfilId != null,
            error = state.errorServidor
        )

        Button(
            onClick = { viewModel.guardarEnBackend(onContinuar) },
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continuar")
        }
    }
}
