package com.example.promediofinaldelestudiante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.promediofinaldelestudiante.ui.theme.PromedioFinalDelEstudianteTheme
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PromedioFinalDelEstudianteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PromedioFinalScreen()
                }
            }
        }
    }
}

data class Estudiante(
    val nombre: String,
    val examenes: List<Double>,
    val laboratorios: List<Double>,
    val promedioFinal: Double,
    val estado: String
)

@Composable
fun PromedioFinalScreen() {
    var nombreEstudiante by remember { mutableStateOf("") }
    var examenes by remember { mutableStateOf(List(4) { "" }) }
    var laboratorios by remember { mutableStateOf(List(8) { "" }) }
    var notaSustitutoria by remember { mutableStateOf("") }
    var mostrarSustitutoria by remember { mutableStateOf(false) }
    var estudiantes by remember { mutableStateOf(listOf<Estudiante>()) }
    var mensajeResultado by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val decimalFormat = DecimalFormat("#.##")

    fun validarNota(nota: String): Double? {
        val valor = nota.toDoubleOrNull()
        return if (valor != null && valor >= 0.0 && valor <= 20.0) valor else null
    }

    fun calcularPromedio(): Double {
        val notasExamenes = examenes.mapNotNull { validarNota(it) }
        val notasLaboratorios = laboratorios.mapNotNull { validarNota(it) }

        if (notasExamenes.size < 4 || notasLaboratorios.size < 8) return 0.0

        var mejoresExamenes = notasExamenes.sortedDescending().take(3)

        if (mostrarSustitutoria && notaSustitutoria.isNotEmpty()) {
            val sustitucion = validarNota(notaSustitutoria)
            if (sustitucion != null) {
                val peorExamen = notasExamenes.minOrNull() ?: 0.0
                if (sustitucion > peorExamen) {
                    val nuevosExamenes = notasExamenes.toMutableList()
                    nuevosExamenes.remove(peorExamen)
                    nuevosExamenes.add(sustitucion)
                    mejoresExamenes = nuevosExamenes.sortedDescending().take(3)
                }
            }
        }

        val promedioTeoria = mejoresExamenes.average()
        val promedioLaboratorio = notasLaboratorios.average()

        return (promedioTeoria * 0.30) + (promedioLaboratorio * 0.70)
    }

    fun agregarEstudiante() {
        if (nombreEstudiante.isNotEmpty()) {
            val promedio = calcularPromedio()

            if (promedio > 0) {
                val estado = if (promedio >= 10.5) "APROBADO" else "DESAPROBADO"
                mensajeResultado = if (promedio >= 10.5) "APROBADO" else "DESAPROBADO"

                val notasExamenes = examenes.mapNotNull { validarNota(it) }
                val notasLaboratorios = laboratorios.mapNotNull { validarNota(it) }

                val nuevoEstudiante = Estudiante(
                    nombre = nombreEstudiante,
                    examenes = notasExamenes,
                    laboratorios = notasLaboratorios,
                    promedioFinal = promedio,
                    estado = estado
                )

                estudiantes = estudiantes + nuevoEstudiante

                if (promedio < 10.5) {
                    mostrarSustitutoria = true
                }
            }
        }
    }

    fun limpiarCampos() {
        nombreEstudiante = ""
        examenes = List(4) { "" }
        laboratorios = List(8) { "" }
        notaSustitutoria = ""
        mostrarSustitutoria = false
        mensajeResultado = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {

        Text(
            text = "Promedio Final del Estudiante",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF3F51B5))
                .padding(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Nombre del estudiante",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = nombreEstudiante,
            onValueChange = { nombreEstudiante = it },
            placeholder = { Text("Ingrese el nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Exámenes de Teoría (4 exámenes - se consideran los 3 mejores)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        examenes.forEachIndexed { index, nota ->
            OutlinedTextField(
                value = nota,
                onValueChange = {
                    examenes = examenes.toMutableList().apply { this[index] = it }
                },
                placeholder = { Text("Examen ${index + 1} (0-20)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Evaluaciones de Laboratorio (8 evaluaciones - todas se consideran)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        laboratorios.forEachIndexed { index, nota ->
            OutlinedTextField(
                value = nota,
                onValueChange = {
                    laboratorios = laboratorios.toMutableList().apply { this[index] = it }
                },
                placeholder = { Text("Laboratorio ${index + 1} (0-20)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                singleLine = true
            )
        }

        if (mostrarSustitutoria) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Examen Sustitutorio (reemplaza la nota más baja)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFFF5722),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = notaSustitutoria,
                onValueChange = { notaSustitutoria = it },
                placeholder = { Text("Nota sustitutorio (0-20)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { agregarEstudiante() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = "CALCULAR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { limpiarCampos() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5722)
                )
            ) {
                Text(
                    text = "LIMPIAR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (mensajeResultado.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (mensajeResultado == "APROBADO") Color(0xFFE8F5E8) else Color(0xFFFFEBEE)
                )
            ) {
                Text(
                    text = mensajeResultado,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (mensajeResultado == "APROBADO") Color(0xFF4CAF50) else Color(0xFFE53935),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        }

        if (estudiantes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ranking de Estudiantes",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val estudiantesOrdenados = estudiantes.sortedByDescending { it.promedioFinal }

            estudiantesOrdenados.forEachIndexed { index, estudiante ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${index + 1}. ${estudiante.nombre}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = estudiante.estado,
                                fontSize = 14.sp,
                                color = if (estudiante.estado == "APROBADO") Color(0xFF4CAF50) else Color(0xFFE53935),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Promedio Final: ${decimalFormat.format(estudiante.promedioFinal)}",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun PromedioFinalScreenPreview() {
    PromedioFinalDelEstudianteTheme {
        PromedioFinalScreen()
    }
}