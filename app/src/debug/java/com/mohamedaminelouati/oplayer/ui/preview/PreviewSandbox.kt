package com.mohamedaminelouati.oplayer.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val PaletaSandbox = listOf(
    Color(0xFF00E5FF),
    Color(0xFFFF2D9B),
    Color(0xFFFF4D00),
    Color(0xFF34C759),
    Color(0xFF7C4DFF)
)

private val NombresColorSandbox = listOf("Cian", "Magenta", "Naranja", "Verde", "Violeta")

@Composable
fun PreviewSandboxScreen() {
    var modoOscuro by remember { mutableStateOf(true) }
    var tamanoTarjeta by remember { mutableStateOf(180f) }
    var indiceColor by remember { mutableStateOf(0) }

    val esquema = if (modoOscuro) {
        darkColorScheme(primary = PaletaSandbox[indiceColor], surface = Color(0xFF17171D))
    } else {
        lightColorScheme(primary = PaletaSandbox[indiceColor], surface = Color(0xFFFFFFFF))
    }

    MaterialTheme(colorScheme = esquema) {
        val fondo = if (modoOscuro) Color(0xFF0F0F13) else Color(0xFFF4F4F7)
        val colorTexto = if (modoOscuro) Color(0xFFEDEDF2) else Color(0xFF14141A)
        val colorSecundario = if (modoOscuro) Color(0xFF9A9AA6) else Color(0xFF5C5C66)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(fondo)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = if (modoOscuro) "Panel de prueba · Oscuro" else "Panel de prueba · Claro",
                color = colorTexto,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tema oscuro", color = colorTexto, fontSize = 15.sp)
                Switch(
                    checked = modoOscuro,
                    onCheckedChange = { modoOscuro = it }
                )
            }

            Card(
                modifier = Modifier.size(tamanoTarjeta.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PaletaSandbox[indiceColor])
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${tamanoTarjeta.roundToInt()} dp\n${NombresColorSandbox[indiceColor]}",
                        color = Color(0xFF101014),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Tamaño de la tarjeta", color = colorSecundario, fontSize = 13.sp)
                Slider(
                    value = tamanoTarjeta,
                    onValueChange = { tamanoTarjeta = it },
                    valueRange = 120f..280f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { tamanoTarjeta = (tamanoTarjeta - 20f).coerceAtLeast(120f) }
                ) {
                    Text("−")
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { tamanoTarjeta = (tamanoTarjeta + 20f).coerceAtMost(280f) }
                ) {
                    Text("+")
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { indiceColor = (indiceColor + 1) % PaletaSandbox.size }
            ) {
                Text("Cambiar color")
            }

            Text(
                text = buildString {
                    append("Tema: ")
                    append(if (modoOscuro) "Oscuro" else "Claro")
                    append(" · Tamaño: ")
                    append(tamanoTarjeta.roundToInt())
                    append(" dp · Color: ")
                    append(NombresColorSandbox[indiceColor])
                },
                color = colorSecundario,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(
    name = "Sandbox interactivo",
    showBackground = true,
    widthDp = 400,
    heightDp = 780
)
@Composable
private fun PreviewSandboxPreview() {
    PreviewSandboxScreen()
}
