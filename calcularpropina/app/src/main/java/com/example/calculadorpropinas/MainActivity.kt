package com.example.calculadorpropinas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import com.example.calculadorpropinas.ui.theme.CalculadorpropinasTheme
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculadorpropinasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TipCalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun TipCalculatorScreen() {
    var billAmount by remember { mutableStateOf("") }
    var selectedTipPercentage by remember { mutableStateOf(10) }
    var numberOfPeople by remember { mutableStateOf("1") }
    var tipAmount by remember { mutableStateOf(0.0) }
    var totalAmount by remember { mutableStateOf(0.0) }
    var amountPerPerson by remember { mutableStateOf(0.0) }
    var showResults by remember { mutableStateOf(false) }

    val tipPercentages = listOf(5, 10, 15, 20)
    val decimalFormat = DecimalFormat("#.##")
    val scrollState = rememberScrollState()

    fun calculateTip() {
        val bill = billAmount.toDoubleOrNull() ?: 0.0
        val people = numberOfPeople.toIntOrNull() ?: 1

        if (bill > 0 && people > 0) {
            tipAmount = bill * (selectedTipPercentage / 100.0)
            totalAmount = bill + tipAmount
            amountPerPerson = totalAmount / people
            showResults = true
        } else {
            showResults = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Calculadora de Propinas y Cuentas Compartidas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2196F3))
                .padding(16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Monto total de la cuenta",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = billAmount,
            onValueChange = {
                billAmount = it
                showResults = false
            },
            placeholder = { Text("Ingrese el monto total") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            prefix = { Text("S/ ") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Seleccione el porcentaje de propina",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column {
            tipPercentages.chunked(2).forEach { rowPercentages ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowPercentages.forEach { percentage ->
                        Row(
                            modifier = Modifier
                                .selectable(
                                    selected = selectedTipPercentage == percentage,
                                    onClick = {
                                        selectedTipPercentage = percentage
                                        showResults = false
                                    }
                                )
                                .padding(8.dp)
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTipPercentage == percentage,
                                onClick = {
                                    selectedTipPercentage = percentage
                                    showResults = false
                                }
                            )
                            Text(
                                text = "$percentage%",
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Número de personas que compartirán la cuenta",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = numberOfPeople,
            onValueChange = {
                numberOfPeople = it
                showResults = false
            },
            placeholder = { Text("Número de personas") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { calculateTip() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50)
            )
        ) {
            Text(
                text = "CALCULAR",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (showResults) {
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF8F9FA)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "RESULTADOS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2196F3),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ResultRow("Monto de la propina:", "S/ ${decimalFormat.format(tipAmount)}")
                    ResultRow("Total a pagar:", "S/ ${decimalFormat.format(totalAmount)}")
                    ResultRow("Monto por persona:", "S/ ${decimalFormat.format(amountPerPerson)}")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4CAF50)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TipCalculatorScreenPreview() {
    CalculadorpropinasTheme {
        TipCalculatorScreen()
    }
}