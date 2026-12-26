@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.circuitcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.circuitcalc.ui.theme.CircuitCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CircuitCalcTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CircuitCalcApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// ---------- Menu ----------

@Composable
fun CircuitCalcApp(modifier: Modifier = Modifier) {
    var screen by remember { mutableStateOf("Ohm's Law") }

    Column(modifier = modifier.padding(16.dp)) {
        Row {
            listOf("Ohm's Law", "Power", "Resistors").forEach { option ->
                FilterChip(
                    selected = screen == option,
                    onClick = { screen = option },
                    label = { Text(option) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        when (screen) {
            "Ohm's Law" -> OhmsLawScreen()
            "Power" -> PowerScreen()
            else -> ResistorsScreen()
        }
    }
}

// ---------- Slices 2 to 4: Ohm's law ----------

@Composable
fun OhmsLawScreen() {
    var mode by remember { mutableStateOf("R") }
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var resistance by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column {
        Text("Solve for:")

        Row {
            listOf("V", "I", "R").forEach { option ->
                FilterChip(
                    selected = mode == option,
                    onClick = {
                        mode = option
                        result = ""
                    },
                    label = { Text(option) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        if (mode != "V") {
            OutlinedTextField(
                value = voltage,
                onValueChange = { voltage = it },
                label = { Text("Voltage (V)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        if (mode != "I") {
            OutlinedTextField(
                value = current,
                onValueChange = { current = it },
                label = { Text("Current (A)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        if (mode != "R") {
            OutlinedTextField(
                value = resistance,
                onValueChange = { resistance = it },
                label = { Text("Resistance (Ω)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        Button(onClick = {
            val v = voltage.toDoubleOrNull()
            val i = current.toDoubleOrNull()
            val r = resistance.toDoubleOrNull()

            result = when (mode) {
                "V" -> if (i == null || r == null) {
                    "Enter valid numbers"
                } else {
                    "V = ${i * r} V"
                }

                "I" -> if (v == null || r == null) {
                    "Enter valid numbers"
                } else if (r == 0.0) {
                    "Resistance can't be zero"
                } else {
                    "I = ${v / r} A"
                }

                else -> if (v == null || i == null) {
                    "Enter valid numbers"
                } else if (i == 0.0) {
                    "Current can't be zero"
                } else {
                    "R = ${v / i} Ω"
                }
            }
        }) {
            Text("Calculate $mode")
        }

        Text(result)
    }
}

// ---------- Slice 5: Power ----------

@Composable
fun PowerScreen() {
    var formula by remember { mutableStateOf("V & I") }
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    val (label1, label2) = when (formula) {
        "V & I" -> "Voltage (V)" to "Current (A)"
        "I & R" -> "Current (A)" to "Resistance (Ω)"
        else -> "Voltage (V)" to "Resistance (Ω)"
    }

    Column {
        Text("I know:")

        Row {
            listOf("V & I", "I & R", "V & R").forEach { option ->
                FilterChip(
                    selected = formula == option,
                    onClick = {
                        formula = option
                        first = ""
                        second = ""
                        result = ""
                    },
                    label = { Text(option) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        OutlinedTextField(
            value = first,
            onValueChange = { first = it },
            label = { Text(label1) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        OutlinedTextField(
            value = second,
            onValueChange = { second = it },
            label = { Text(label2) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Button(onClick = {
            val a = first.toDoubleOrNull()
            val b = second.toDoubleOrNull()

            result = if (a == null || b == null) {
                "Enter valid numbers"
            } else when (formula) {
                "V & I" -> "P = ${a * b} W"
                "I & R" -> "P = ${a * a * b} W"
                else -> if (b == 0.0) "Resistance can't be zero" else "P = ${a * a / b} W"
            }
        }) {
            Text("Calculate P")
        }

        Text(result)
    }
}

// ---------- Slice 6: Resistors ----------

@Composable
fun ResistorsScreen() {
    var type by remember { mutableStateOf("Series") }
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column {
        Row {
            listOf("Series", "Parallel").forEach { option ->
                FilterChip(
                    selected = type == option,
                    onClick = {
                        type = option
                        result = ""
                    },
                    label = { Text(option) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Resistances in Ω, e.g. 10, 20, 30") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        Button(onClick = {
            val values = input.split(",").map { it.trim().toDoubleOrNull() }

            if (values.any { it == null || it <= 0.0 }) {
                result = "Enter positive numbers separated by commas"
            } else {
                val nums = values.filterNotNull()
                result = if (type == "Series") {
                    "R total = ${nums.sum()} Ω"
                } else {
                    "R total = ${1 / nums.sumOf { 1 / it }} Ω"
                }
            }
        }) {
            Text("Calculate total")
        }

        Text(result)
    }
}

@Preview(showBackground = true)
@Composable
fun CircuitCalcPreview() {
    CircuitCalcTheme {
        CircuitCalcApp()
    }
}