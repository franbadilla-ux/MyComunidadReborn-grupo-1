package com.example.dsy1105_007d_2026.view

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.dsy1105_007d_2026.data.model.EstadoOportunidad
import com.example.dsy1105_007d_2026.data.model.PotencialComercial
import com.example.dsy1105_007d_2026.data.model.Prioridad
import com.example.dsy1105_007d_2026.ui.screen.IconoError
import com.example.dsy1105_007d_2026.utils.UbicacionHelper
import com.example.dsy1105_007d_2026.viewmodel.OportunidadViewModel
import kotlinx.coroutines.launch

@Composable
fun OportunidadFormScreen(navController: NavController,
                          viewModel: OportunidadViewModel = viewModel(),
                          oportunidadId: Long? = null){
    val estado by viewModel.estado.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var buscando by remember { mutableStateOf(false) }

    fun buscarComuna() {
        scope.launch {
            buscando = true
            val comuna = UbicacionHelper.obtenerComuna(context)
            buscando = false
            if (comuna != null) viewModel.onComunaChange(comuna)
            else Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show()
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) buscarComuna()
        else Toast.makeText(context, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(oportunidadId) {
        if (oportunidadId != null) {
            viewModel.cargarParaEditar(oportunidadId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ){
        Text(
            text = if (oportunidadId == null) "Nueva oportunidad" else "Editar oportunidad",
            style = MaterialTheme.typography.headlineSmall
        )
        //nombre oportunidad
        OutlinedTextField(
            value = estado.nombreOportunidad,
            onValueChange = viewModel::onNombreChange,
            label = { Text("Nombre Oportunidad") },
            isError = estado.errores.errorNombre != null,
            trailingIcon = { IconoError(estado.errores.errorNombre != null) },
            supportingText = {
                estado.errores.errorNombre?.let {
                    Text(it)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        //tipo oportunidad
        OutlinedTextField(
            value = estado.tipo,
            onValueChange = viewModel::onTipoChange,
            label = {Text("Tipo de oportunidad")},
            isError = estado.errores.errorTipo != null,
            trailingIcon = { IconoError(estado.errores.errorTipo != null) },
            supportingText = { estado.errores.errorTipo?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        //descripción
        OutlinedTextField(
            value = estado.descripcion,
            onValueChange = viewModel::onDescripcionChange,
            label = {Text("Descripción oportunidad")},
            isError = estado.errores.errorDescripcion != null,
            trailingIcon = { IconoError(estado.errores.errorDescripcion != null) },
            supportingText = { estado.errores.errorDescripcion?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth(),

            )
        //Fuente de información
        OutlinedTextField(
            value = estado.fuente_de_descripcion,
            onValueChange = viewModel::onFuenteInfoChange,
            label = {Text("Fuente de la descripción")},
            isError = estado.errores.errorFuenteInformacion != null,
            trailingIcon = { IconoError(estado.errores.errorFuenteInformacion != null) },
            supportingText = { estado.errores.errorFuenteInformacion?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        //Fecha
        OutlinedTextField(
            value = estado.fecha,
            onValueChange = viewModel::onFechaChange,
            label = { Text("Fecha (dd/mm/aaaa)") },
            modifier = Modifier.fillMaxWidth()
        )
        //Comuna
        OutlinedTextField(
            value = estado.comuna,
            onValueChange = viewModel::onComunaChange,
            label = { Text("Comuna") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (UbicacionHelper.tienePermiso(context)) buscarComuna()
                else permisoLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            enabled = !buscando
        ) {
            Text(if (buscando) "Buscando ubicación..." else "Usar mi ubicación")
        }
        //Organizacion
        OutlinedTextField(
            value = estado.organizacion,
            onValueChange = viewModel::onOrganizacionChange,
            label = { Text("Organización") },
            modifier = Modifier.fillMaxWidth()
        )
        //contacto
        OutlinedTextField(
            value = estado.contacto,
            onValueChange = viewModel::onContactoChange,
            label = { Text("Contacto") },
            modifier = Modifier.fillMaxWidth()
        )
        //Publico esperado
        OutlinedTextField(
            value = estado.publicoEsperado,
            onValueChange = viewModel::onPublicoChange,
            label = { Text("Público esperado") },
            modifier = Modifier.fillMaxWidth()
        )

        viewModel.prioridadSugerida(estado)?.let { sugerida ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Prioridad sugerida: ${sugerida.name}")
                TextButton(onClick = { viewModel.onPrioridadChange(sugerida) }) {
                    Text("Aplicar")
                }
            }
        }

        //prioridad

        Text("Prioridad")

        Prioridad.entries.forEach { prioridad ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = estado.prioridad == prioridad,
                    onClick = {
                        viewModel.onPrioridadChange(prioridad)
                    }
                )

                Text(prioridad.name)
            }
        }
        estado.errores.errorPrioridad?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoError(true)
                Spacer(Modifier.width(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }


        //Potencial comercial


        Text("Potencial comercial")

        PotencialComercial.entries.forEach { potencial ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = estado.potencialComercial == potencial,
                    onClick = {
                        viewModel.onPotencialChange(potencial)
                    }
                )

                Text(potencial.name)
            }
        }
        estado.errores.errorPotencialComercial?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoError(true)
                Spacer(Modifier.width(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        //observaciones

        OutlinedTextField(
            value = estado.observaciones,
            onValueChange = viewModel::onObservacionesChange,
            label = {Text("Observaciones")},
            modifier = Modifier.fillMaxWidth()
        )
        //Estado
        Text("Estado")
        EstadoOportunidad.entries.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = estado.estado == opcion,
                    onClick = { viewModel.onEstadoChange(opcion) }
                )
                Text(opcion.name)
            }
        }
        //Fin Estado

        Button(
            onClick = {
                viewModel.saveUrSoul {
                    // Este bloque se ejecuta SOLO si la validación pasó y ya se guardó
                    if (oportunidadId == null) {
                        navController.navigate("lista") {
                            popUpTo("oportunidad") { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        navController.popBackStack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (oportunidadId == null) "Guardar oportunidad" else "Guardar cambios")
        }
    }
}
