package com.example.tiotecpreventivo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.tiotecpreventivo.data.remote.backend.SesionActiva
import com.example.tiotecpreventivo.viewmodel.*

@Composable
fun CuentaScreen(viewModel: CuentaViewModel, onVolver: () -> Unit = {}, onAlertas: (() -> Unit)? = null) {
    val estado = viewModel.uiState
    val titulo = when (estado.formulario) {
        FormularioCuenta.ENTRADA -> "Iniciar sesión"
        FormularioCuenta.REGISTRO -> "Crear cuenta"
        FormularioCuenta.RECUPERACION -> "Recuperar contraseña"
        FormularioCuenta.EDICION -> "Editar mi perfil"
    }

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(Icons.Default.Security, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
        Text("TíoTec Preventivo", style = MaterialTheme.typography.titleLarge)
        Text(titulo, style = MaterialTheme.typography.headlineMedium)

        if (estado.codigo != null) {
            Text("Guarda este código en un lugar seguro. Lo necesitarás para restablecer tu contraseña.")
            SelectionContainer { Text(estado.codigo, style = MaterialTheme.typography.titleMedium) }
            Button(onClick = viewModel::confirmarCodigo) { Text("Guardé el código") }
        } else {
            if (estado.formulario == FormularioCuenta.RECUPERACION) {
                Text("Usa el código que guardaste al crear tu cuenta o al recuperar tu contraseña por última vez.")
            }
            if (SesionActiva.caduco && estado.formulario == FormularioCuenta.ENTRADA) {
                Text("Tu sesión ha caducado. Vuelve a iniciar sesión.")
            }
            for (campo in camposCuenta(estado.formulario)) {
                val etiqueta = when (campo) {
                    CampoCuenta.USUARIO -> "Usuario"
                    CampoCuenta.NOMBRE -> "Nombre visible"
                    CampoCuenta.CLAVE -> if (estado.formulario == FormularioCuenta.RECUPERACION) "Nueva contraseña" else "Contraseña"
                    CampoCuenta.CODIGO -> "Código de recuperación"
                }
                val secreto = campo == CampoCuenta.CLAVE || campo == CampoCuenta.CODIGO
                CampoValidado(etiqueta, estado.campos[campo].orEmpty(), estado.errores[campo],
                    !estado.cargando, secreto, Modifier.testTag("cuenta-${campo.name.lowercase()}")) {
                    viewModel.cambiar(campo, it)
                }
            }
            AnimatedVisibility(estado.cargando) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { viewModel.enviar(onVolver) }, enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth().testTag("cuenta-enviar")
            ) {
                Text(if (estado.formulario == FormularioCuenta.EDICION) "Guardar cambios" else titulo)
            }
            when (estado.formulario) {
                FormularioCuenta.ENTRADA -> {
                    TextButton(onClick = { viewModel.mostrar(FormularioCuenta.REGISTRO) },
                        enabled = !estado.cargando) { Text("Crear cuenta") }
                    TextButton(onClick = { viewModel.mostrar(FormularioCuenta.RECUPERACION) },
                        enabled = !estado.cargando) { Text("Recuperar contraseña") }
                    onAlertas?.let { TextButton(onClick = it) { Text("Alertas de seguridad") } }
                }
                FormularioCuenta.EDICION -> TextButton(onClick = onVolver,
                    enabled = !estado.cargando) { Text("Volver") }
                else -> TextButton(onClick = { viewModel.mostrar(FormularioCuenta.ENTRADA) },
                    enabled = !estado.cargando) { Text("Volver a iniciar sesión") }
            }
        }
    }
}

@Composable
fun CampoValidado(
    etiqueta: String, valor: String, error: String?, habilitado: Boolean,
    secreto: Boolean = false, modifier: Modifier = Modifier, onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        enabled = habilitado,
        singleLine = true,
        isError = error != null,
        visualTransformation = if (secreto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = if (secreto) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        trailingIcon = { if (error != null) Icon(Icons.Default.Error, null) },
        supportingText = { error?.let { Text(it) } }
    )
}
