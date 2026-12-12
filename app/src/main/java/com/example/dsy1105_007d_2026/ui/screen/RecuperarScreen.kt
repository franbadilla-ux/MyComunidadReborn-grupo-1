package com.example.dsy1105_007d_2026.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.dsy1105_007d_2026.viewmodel.RecuperarViewModel

@Composable
fun RecuperarScreen(
    navController: NavController,
    vm: RecuperarViewModel = viewModel()
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineSmall)
        Text("Ingresa el correo con el que te registraste.")

        OutlinedTextField(
            value = vm.correo,
            onValueChange = vm::onCorreoChange,
            label = { Text("Correo electrónico") },
            singleLine = true,
            isError = vm.error != null,
            trailingIcon = { IconoError(vm.error != null) },
            supportingText = {
                vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { vm.enviar() },
            enabled = !vm.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (vm.cargando) "Enviando..." else "Recuperar")
        }

        vm.resultado?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
            Text("Úsala para iniciar sesión y cámbiala desde tu perfil.")
        }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Volver al login")
        }
    }
    }