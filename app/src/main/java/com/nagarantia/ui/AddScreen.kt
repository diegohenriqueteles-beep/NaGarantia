package com.nagarantia.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Prazos comuns: garantia legal de 90 dias + contratual do fabricante, tipicamente 6 meses a 5 anos. */
private data class Preset(val label: String, val months: Int)

private val PRESETS = listOf(
    Preset("3 meses", 3),
    Preset("6 meses", 6),
    Preset("1 ano", 12),
    Preset("3 anos", 36),
    Preset("5 anos", 60),
)
private const val DEFAULT_PRESET = 2 // 1 ano
private const val CUSTOM = -1

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(vm: WarrantyViewModel, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var preset by rememberSaveable { mutableIntStateOf(DEFAULT_PRESET) }
    var menuOpen by remember { mutableStateOf(false) }
    var cDays by rememberSaveable { mutableStateOf("") }
    var cMonths by rememberSaveable { mutableStateOf("") }
    var cYears by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().format(dateFmt)) }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onDone)

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) photoPath = pendingPath else pendingPath?.let { File(it).delete() }
    }

    fun launchCamera() {
        val dir = File(ctx.filesDir, "fotos").apply { mkdirs() }
        val file = File(dir, "foto_${System.currentTimeMillis()}.jpg")
        pendingPath = file.absolutePath
        val uri: Uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        takePicture.launch(uri)
    }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Nova garantia") }) }) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
        ) {
            if (photoPath != null) {
                AsyncImage(
                    model = File(photoPath!!),
                    contentDescription = "Foto do produto",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                )
                Spacer(Modifier.height(8.dp))
            }
            OutlinedButton(onClick = ::launchCamera, modifier = Modifier.fillMaxWidth()) {
                Text(if (photoPath == null) "Tirar foto do produto" else "Tirar outra foto")
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Produto") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = date, onValueChange = { date = it },
                label = { Text("Data da compra (dd/mm/aaaa)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = it }) {
                OutlinedTextField(
                    value = if (preset == CUSTOM) "Personalizado" else PRESETS[preset].label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tempo de garantia") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    PRESETS.forEachIndexed { i, p ->
                        DropdownMenuItem(
                            text = { Text(p.label, fontWeight = if (preset == i) FontWeight.Bold else FontWeight.Normal) },
                            trailingIcon = { if (preset == i) Icon(Icons.Default.Check, contentDescription = "Selecionado") },
                            onClick = { preset = i; menuOpen = false },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Personalizado", fontWeight = if (preset == CUSTOM) FontWeight.Bold else FontWeight.Normal) },
                        trailingIcon = { if (preset == CUSTOM) Icon(Icons.Default.Check, contentDescription = "Selecionado") },
                        onClick = { preset = CUSTOM; menuOpen = false },
                    )
                }
            }
            if (preset == CUSTOM) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val num = KeyboardOptions(keyboardType = KeyboardType.Number)
                    OutlinedTextField(
                        value = cDays, onValueChange = { cDays = it.filter(Char::isDigit).take(4) },
                        label = { Text("Dias") }, singleLine = true, keyboardOptions = num,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = cMonths, onValueChange = { cMonths = it.filter(Char::isDigit).take(3) },
                        label = { Text("Meses") }, singleLine = true, keyboardOptions = num,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = cYears, onValueChange = { cYears = it.filter(Char::isDigit).take(2) },
                        label = { Text("Anos") }, singleLine = true, keyboardOptions = num,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            error?.let { Text(it, color = androidx.compose.ui.graphics.Color(0xFFC62828)) }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val totalMonths: Int
                    val extraDays: Int
                    if (preset == CUSTOM) {
                        totalMonths = (cYears.toIntOrNull() ?: 0) * 12 + (cMonths.toIntOrNull() ?: 0)
                        extraDays = cDays.toIntOrNull() ?: 0
                    } else {
                        totalMonths = PRESETS[preset].months
                        extraDays = 0
                    }
                    val d = try { LocalDate.parse(date, dateFmt) } catch (e: DateTimeParseException) { null }
                    when {
                        name.isBlank() -> error = "Informe o nome do produto."
                        d == null -> error = "Data inválida. Use dd/mm/aaaa."
                        totalMonths == 0 && extraDays == 0 -> error = "Informe o tempo de garantia."
                        else -> {
                            vm.add(name.trim(), photoPath, d.toEpochDay(), totalMonths, extraDays)
                            onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Salvar") }
            OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Cancelar") }
        }
    }
}
