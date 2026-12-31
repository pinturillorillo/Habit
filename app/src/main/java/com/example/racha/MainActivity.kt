package com.example.racha

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("racha", Context.MODE_PRIVATE)
        setContent {
            val colores = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colores) {
                Surface(Modifier.fillMaxSize()) { PantallaRacha(prefs) }
            }
        }
    }
}

private fun SharedPreferences.cargar() = Estado(
    racha = getInt("racha", 0),
    mejor = getInt("mejor", 0),
    ultima = getInt("ultima", 0),
    ultimoDia = getString("ultimoDia", null)?.let(LocalDate::parse)
)

private fun SharedPreferences.guardar(e: Estado) {
    edit()
        .putInt("racha", e.racha)
        .putInt("mejor", e.mejor)
        .putInt("ultima", e.ultima)
        .putString("ultimoDia", e.ultimoDia?.toString())
        .apply()
}

private val FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun dias(n: Int) = if (n == 1) "1 día" else "$n días"

private fun imagenDe(moneda: Moneda): Int = when (moneda.dias) {
    1 -> R.drawable.papel_higienico
    2 -> R.drawable.papel_cocina
    3 -> R.drawable.folio
    5 -> R.drawable.carton
    7 -> R.drawable.cartulina
    10 -> R.drawable.madera
    14 -> R.drawable.piedra
    18 -> R.drawable.plastico
    21 -> R.drawable.hierro
    25 -> R.drawable.aluminio
    30 -> R.drawable.cobre
    40 -> R.drawable.plata
    50 -> R.drawable.oro
    60 -> R.drawable.platino
    75 -> R.drawable.opalo
    90 -> R.drawable.zafiro
    120 -> R.drawable.esmeralda
    180 -> R.drawable.rubi
    365 -> R.drawable.diamante
    730 -> R.drawable.diamante_rosa
    1095 -> R.drawable.diamante_azul
    else -> R.drawable.diamante_rojo
}

@Composable
fun PantallaRacha(prefs: SharedPreferences) {
    var estado by remember { mutableStateOf(prefs.cargar()) }
    var hoy by remember { mutableStateOf(LocalDate.now()) }
    var confirmarSubida by rememberSaveable { mutableStateOf(false) }
    var confirmarReinicio by rememberSaveable { mutableStateOf(false) }
    var texto by rememberSaveable { mutableStateOf("") }

    // Detecta el cambio de día aunque la app siga abierta a las 00:00
    LaunchedEffect(Unit) {
        while (true) {
            hoy = LocalDate.now()
            delay(1000)
        }
    }

    fun actualizar(nuevo: Estado) {
        estado = nuevo
        prefs.guardar(nuevo)
    }

    val pendiente = estado.diaPendiente(hoy)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Marcador y hueco para la moneda
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Días de racha")
                Text("${estado.racha}", fontSize = 72.sp, fontWeight = FontWeight.Bold)
            }
            // Última moneda conseguida
            val moneda = estado.monedas.lastOrNull()
            if (moneda != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(imagenDe(moneda)),
                        contentDescription = "Moneda de ${moneda.nombre}",
                        modifier = Modifier.size(128.dp)
                    )
                    Text(moneda.nombre)
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(128.dp)
                        .border(BorderStroke(2.dp, MaterialTheme.colorScheme.outline), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("Sin moneda") }
            }
        }

        Button(
            onClick = { confirmarSubida = true },
            enabled = estado.puedeMarcar(hoy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (estado.ultimoDia == hoy) "Vuelve mañana" else "Subir racha")
        }

        OutlinedButton(
            onClick = { confirmarReinicio = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Reiniciar racha") }

        Apartado("Definir racha manualmente") {
            OutlinedTextField(
                value = texto,
                onValueChange = { nuevo -> texto = nuevo.filter { it.isDigit() }.take(5) },
                label = { Text("Días que llevas sobrio (contando hoy)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    texto.toIntOrNull()?.let { actualizar(estado.definir(it, LocalDate.now())) }
                    texto = ""
                },
                enabled = texto.isNotEmpty()
            ) { Text("Guardar") }
        }

        Apartado("Tus marcas") {
            Text("Mejor racha: ${dias(estado.mejor)}")
            Text("Última racha: ${dias(estado.ultima)}")
        }

        Apartado("Tus monedas") {
            if (estado.monedas.isEmpty()) Text("Todavía no tienes monedas.")
            estado.monedas.forEach {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(imagenDe(it)),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                    Text("${it.nombre} (${dias(it.dias)})")
                }
            }
        }
    }

    if (pendiente != null) {
        // No se puede cerrar sin responder; se repite por cada día pendiente
        AlertDialog(
            onDismissRequest = {},
            text = { Text("¿Venciste el hábito el día ${pendiente.format(FORMATO)}?") },
            confirmButton = {
                TextButton(onClick = { actualizar(estado.responder(LocalDate.now(), true)) }) {
                    Text("Sí")
                }
            },
            dismissButton = {
                TextButton(onClick = { actualizar(estado.responder(LocalDate.now(), false)) }) {
                    Text("No")
                }
            }
        )
    } else if (confirmarSubida) {
        Confirmacion(
            mensaje = "La racha se incrementará 1 día",
            alCancelar = { confirmarSubida = false },
            alAceptar = {
                actualizar(estado.marcarHoy(LocalDate.now()))
                confirmarSubida = false
            }
        )
    } else if (confirmarReinicio) {
        Confirmacion(
            mensaje = "El marcador de racha volverá a 0",
            alCancelar = { confirmarReinicio = false },
            alAceptar = {
                actualizar(estado.reiniciar(LocalDate.now()))
                confirmarReinicio = false
            }
        )
    }
}

@Composable
private fun Apartado(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

@Composable
private fun Confirmacion(mensaje: String, alCancelar: () -> Unit, alAceptar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCancelar,
        text = { Text(mensaje) },
        confirmButton = { TextButton(onClick = alAceptar) { Text("Aceptar") } },
        dismissButton = { TextButton(onClick = alCancelar) { Text("Cancelar") } }
    )
}
