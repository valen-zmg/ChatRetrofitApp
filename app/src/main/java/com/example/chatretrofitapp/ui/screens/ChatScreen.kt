package com.example.chatretrofitapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatretrofitapp.data.MensajeDTO
import com.example.chatretrofitapp.ui.theme.BubbleMineDark
import com.example.chatretrofitapp.ui.theme.BubbleMineLight
import com.example.chatretrofitapp.ui.theme.BubbleOtherDark
import com.example.chatretrofitapp.ui.theme.BubbleOtherLight
import com.example.chatretrofitapp.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Carga inicial de mensajes
    LaunchedEffect(Unit) { viewModel.loadMensajes() }

    // Muestra errores en un snackbar
    LaunchedEffect(viewModel.error) {
        viewModel.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    // Baja al último mensaje cuando cambia la lista
    LaunchedEffect(viewModel.mensajes.size) {
        if (viewModel.mensajes.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.mensajes.lastIndex)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Chat · ${viewModel.currentUser?.nombre ?: ""}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Botón para recuperar mensajes (GET)
                    IconButton(onClick = { viewModel.loadMensajes() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                    TextButton(
                        onClick = {
                            viewModel.logout()
                            onLogout()
                        }
                    ) {
                        Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        },
        bottomBar = {
            // Entrada de texto y botón de enviar (POST)
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = texto,
                        onValueChange = { texto = it },
                        placeholder = { Text("Texto") },
                        modifier = Modifier.weight(1f),
                        maxLines = 3
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            viewModel.sendMensaje(texto)
                            texto = ""
                        },
                        enabled = !viewModel.sending && texto.isNotBlank()
                    ) {
                        if (viewModel.sending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(viewModel.mensajes, key = { it.id }) { mensaje ->
                    MensajeBurbuja(
                        mensaje = mensaje,
                        nombre = viewModel.nombreDe(mensaje),
                        esMio = viewModel.esMio(mensaje)
                    )
                }
            }

            if (viewModel.loading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun MensajeBurbuja(
    mensaje: MensajeDTO,
    nombre: String,
    esMio: Boolean
) {
    val dark = isSystemInDarkTheme()
    val color = if (esMio) {
        if (dark) BubbleMineDark else BubbleMineLight
    } else {
        if (dark) BubbleOtherDark else BubbleOtherLight
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        // Tuyos a la derecha, de los demás a la izquierda
        horizontalArrangement = if (esMio) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(color, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "$nombre dice:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = mensaje.mensaje,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}