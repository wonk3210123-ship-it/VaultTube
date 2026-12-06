package com.mohamedaminelouati.oplayer.ui.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohamedaminelouati.oplayer.ui.common.formatTime

/**
 * Bucle A-B: marca el inicio y el fin de un tramo y lo repite.
 * Vive en el reproductor de audio y se activa desde el menú de tres puntos.
 */
@Composable
fun AbLoopDialog(
    loopStartMs: Long?,
    loopEndMs: Long?,
    currentPositionMs: Long,
    onDismiss: () -> Unit,
    onMarkStart: () -> Unit,
    onMarkEnd: () -> Unit,
    onClear: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bucle A-B") },
        text = {
            Column {
                Text(
                    "Posición actual: ${formatTime(currentPositionMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("A (inicio)", fontWeight = FontWeight.Bold)
                        Text(
                            loopStartMs?.let { formatTime(it) } ?: "Sin marcar",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("B (fin)", fontWeight = FontWeight.Bold)
                        Text(
                            loopEndMs?.let { formatTime(it) } ?: "Sin marcar",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (loopStartMs != null && loopEndMs != null && loopEndMs > loopStartMs) {
                        "Repitiendo el tramo marcado."
                    } else {
                        "Marca A al inicio del tramo y B al final."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onMarkStart) { Text("Marcar A") }
                    TextButton(onClick = onMarkEnd) { Text("Marcar B") }
                    TextButton(onClick = onClear) { Text("Quitar") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
    )
}
