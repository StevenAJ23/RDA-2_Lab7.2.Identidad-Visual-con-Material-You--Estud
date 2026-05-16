package com.example.programacionmovil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.programacionmovil.ui.theme.ProgramacionMovilTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProgramacionMovilTheme {
                SafePassScreen()
            }
        }
    }
}

data class Asistente(
    val nombre: String,
    val edad: Int?,
    val tipoEntrada: String
)

sealed class RegistroState {
    data object Idle : RegistroState()
    data class Success(val asistente: Asistente, val mensaje: String) : RegistroState()
    data class Error(val mensaje: String) : RegistroState()
}

fun Int.esMayorDeEdad(): Boolean = this >= 18

fun realizarRegistro(
    nom: String,
    ed: String,
    tipo: String,
    validarPrioridad: (String) -> String,
    onResult: (RegistroState) -> Unit
) {
    run {
        val nombreLimpio = nom.trim().takeIf { it.isNotEmpty() }

        if (nombreLimpio == null) {
            onResult(RegistroState.Error("El nombre es obligatorio."))
            return@run
        }

        val edadConvertida = ed.toIntOrNull()

        if (edadConvertida == null) {
            onResult(RegistroState.Error("Ingresa un valor numérico válido en la edad."))
        } else {
            if (!edadConvertida.esMayorDeEdad()) {
                onResult(RegistroState.Error("Acceso denegado: El asistente debe ser mayor de 18 años."))
            } else {
                val asistenteValido = Asistente(nombreLimpio, edadConvertida, tipo)
                val mensajePrioridad = validarPrioridad(tipo)
                onResult(RegistroState.Success(asistenteValido, mensajePrioridad))
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SafePassScreen() {
    var nombre by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var tipoEntrada by remember { mutableStateOf("General") }
    var menuExpandido by remember { mutableStateOf(false) }
    val opcionesEntrada = listOf("General", "VIP", "Cortesía")
    var estado by remember { mutableStateOf<RegistroState>(RegistroState.Idle) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SafePass 2026 - Identidad",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { },
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            Text(
                "Registro de asistentes",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Asistente") },
                isError = nombre.isBlank(),
                supportingText = {
                    if (nombre.isBlank()) Text("El nombre es obligatorio")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = edad,
                onValueChange = { edad = it },
                label = { Text("Edad") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = menuExpandido,
                onExpandedChange = { menuExpandido = !menuExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = tipoEntrada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Entrada") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = menuExpandido
                        )
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    opcionesEntrada.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                tipoEntrada = opcion
                                menuExpandido = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }

            Button(
                onClick = {
                    realizarRegistro(
                        nombre,
                        edad,
                        tipoEntrada,
                        { t ->
                            if (t.uppercase() == "VIP") {
                                "Prioridad Alta"
                            } else {
                                "Prioridad Estándar"
                            }
                        }
                    ) { estado = it }
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Registrar")
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (val s = estado) {
                is RegistroState.Idle -> Text("Ingrese los datos del asistente.")

                is RegistroState.Success -> Text(
                    "✅ Éxito: ${s.asistente.nombre} - ${s.mensaje}",
                    color = MaterialTheme.colorScheme.primary
                )

                is RegistroState.Error -> Text(
                    "❌ Error: ${s.mensaje}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}