package pl.zbiorki.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import pl.zbiorki.app.util.parseKwota

/** Dialog nowej / edytowanej listy: do czego jest i jaki ma cel. */
@Composable
fun ListaDialog(
    title: String,
    confirmLabel: String,
    initialNazwa: String = "",
    initialCel: String = "",
    onDismiss: () -> Unit,
    onConfirm: (nazwa: String, cel: Long) -> Unit,
) {
    var nazwa by rememberSaveable { mutableStateOf(initialNazwa) }
    var cel by rememberSaveable { mutableStateOf(initialCel) }
    val celValue = parseKwota(cel)
    val ok = nazwa.isNotBlank() && celValue != null && celValue > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nazwa,
                    onValueChange = { nazwa = it },
                    label = { Text("Do czego jest lista") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                OutlinedTextField(
                    value = cel,
                    onValueChange = { cel = it },
                    label = { Text("Cel (zł)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = ok,
                onClick = { if (celValue != null) onConfirm(nazwa.trim(), celValue) },
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
    )
}

/** Dialog osoby na liście: imię i nazwisko oraz ile zapłaciła. Numerek jest nadawany sam. */
@Composable
fun WpisDialog(
    numer: Int,
    confirmLabel: String,
    initialOsoba: String = "",
    initialKwota: String = "",
    onDismiss: () -> Unit,
    onConfirm: (osoba: String, kwota: Long) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var osoba by rememberSaveable { mutableStateOf(initialOsoba) }
    var kwota by rememberSaveable { mutableStateOf(initialKwota) }
    val kwotaValue = parseKwota(kwota)
    val ok = osoba.isNotBlank() && kwotaValue != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Numer $numer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = osoba,
                    onValueChange = { osoba = it },
                    label = { Text("Imię i nazwisko") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                OutlinedTextField(
                    value = kwota,
                    onValueChange = { kwota = it },
                    label = { Text("Ile zapłacił(a) (zł)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = ok,
                onClick = { if (kwotaValue != null) onConfirm(osoba.trim(), kwotaValue) },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Usuń", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Anuluj") }
            }
        },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
    )
}
