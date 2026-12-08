package com.example.dsy1105_007d_2026.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_007d_2026.viewmodel.FeriadosViewModel

@Composable
fun FeriadosScreen(vm: FeriadosViewModel = viewModel()) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Feriados de Chile", style = MaterialTheme.typography.headlineSmall)
        Text("Úsalos para planificar tus activaciones.")

        if (vm.cargando) CircularProgressIndicator()

        vm.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Button(onClick = { vm.cargar() }) { Text("Reintentar") }
        }

        LazyColumn {
            items(vm.feriados) { f ->
                // La API entrega "2026-12-25"; la mostramos como 25/12/2026
                val p = f.date.split("-")
                val fecha = if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else f.date
                Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(fecha, style = MaterialTheme.typography.titleMedium)
                        Text(f.localName)
                    }
                }
            }
        }
    }
}