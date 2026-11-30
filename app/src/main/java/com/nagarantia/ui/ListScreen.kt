package com.nagarantia.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nagarantia.data.Warranty
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: WarrantyViewModel, onAdd: () -> Unit) {
    val items by vm.items.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Na Garantia") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Adicionar") }
        },
    ) { pad ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Nenhuma garantia cadastrada.\nToque em + para adicionar.")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(pad),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items, key = { it.id }) { w -> WarrantyCard(w, onDelete = { vm.remove(w) }) }
            }
        }
    }
}

@Composable
private fun WarrantyCard(w: Warranty, onDelete: () -> Unit) {
    val days = ChronoUnit.DAYS.between(LocalDate.now(), w.expiry)
    val (label, color) = when {
        days < 0 -> "Vencida" to Color(0xFFC62828)
        days <= 30 -> "Vence em $days dias" to Color(0xFFEF6C00)
        else -> "Vigente ($days dias)" to Color(0xFF2E7D32)
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (w.photoPath != null) {
                AsyncImage(
                    model = File(w.photoPath),
                    contentDescription = w.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)),
                )
            } else {
                Box(Modifier.size(72.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(w.name, style = MaterialTheme.typography.titleMedium)
                Text("Vence em ${w.expiry.format(dateFmt)}", style = MaterialTheme.typography.bodyMedium)
                Text(label, color = color, style = MaterialTheme.typography.labelLarge)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Excluir") }
        }
    }
}
