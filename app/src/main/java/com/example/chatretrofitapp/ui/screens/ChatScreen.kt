package com.example.chatretrofitapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatretrofitapp.data.MensajeDTO
import com.example.chatretrofitapp.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.loadMensajes() }
    //errores en un snackbar
    LaunchedEffect(viewModel.error) {
        viewModel.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Chat - ${viewModel.currentUser?.nombre ?: ""}") },
                actions = {
                    // Botón para recuperar mensajes (GET)
                    IconButton(onClick = { viewModel.loadMensajes() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                    TextButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Text("Salir")
                    }
                }
            )
        },
        bottomBar = {
            // Entrada de texto y botón de enviar (POST)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Texto") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.sendMensaje(texto)
                        texto = ""
                    },
                    enabled = !viewModel.sending && texto.isNotBlank()
                ) {
                    Text("Enviar")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (viewModel.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                    items(viewModel.mensajes) { mensaje ->
                        MensajeCard(
                            mensaje = mensaje,
                            nombre = viewModel.nombreDe(mensaje),
                            esMio = viewModel.esMio(mensaje)
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MensajeCard(
    mensaje: MensajeDTO,
    nombre: String,
    esMio: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (esMio) Arrangement.End else Arrangement.Start
    ) {
        Card(modifier = Modifier.widthIn(max = 280.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(nombre, style = MaterialTheme.typography.titleMedium)
                Text(mensaje.mensaje)
            }
        }
    }
}