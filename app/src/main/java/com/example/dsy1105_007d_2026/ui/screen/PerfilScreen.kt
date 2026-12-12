package com.example.dsy1105_007d_2026.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.dsy1105_007d_2026.data.remote.Sesion
import com.example.dsy1105_007d_2026.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    navController: NavController,
    vm: PerfilViewModel = viewModel()
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineSmall)
        Text("Usuario: ${Sesion.usuario?.usuario ?: "-"}   Rol: ${Sesion.usuario?.rol ?: "-"}")

        OutlinedTextField(
            value = vm.nombre,
            onValueChange = vm::onNombreChange,
            label = { Text("Nombre") },
            singleLine = true,
            isError = vm.errorNombre != null,
            trailingIcon = { IconoError(vm.errorNombre != null) },
            supportingText = { vm.errorNombre?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = vm.correo,
            onValueChange = vm::onCorreoChange,
            label = { Text("Correo electrónico") },
            singleLine = true,
            isError = vm.errorCorreo != null,
            trailingIcon = { IconoError(vm.errorCorreo != null) },
            supportingText = { vm.errorCorreo?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = vm.clave,
            onValueChange = vm::onClaveChange,
            label = { Text("Nueva contraseña (opcional)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = vm.errorClave != null,
            trailingIcon = { IconoError(vm.errorClave != null) },
            supportingText = { vm.errorClave?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth()
        )

        vm.errorServidor?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoError(true)
                Spacer(Modifier.width(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
        vm.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        Button(
            onClick = { vm.guardar() },
            enabled = !vm.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (vm.cargando) "Guardando..." else "Guardar cambios")
        }
    }
}