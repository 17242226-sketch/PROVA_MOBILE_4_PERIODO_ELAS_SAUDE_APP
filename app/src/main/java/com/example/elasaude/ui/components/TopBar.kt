package com.example.elasaude.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.elasaude.R
import com.example.elasaude.ui.Routes
import com.example.elasaude.viewmodel.AuthViewModel

@Composable
fun ElasSaudeTopBar(
    navController: NavController,
    authVM: AuthViewModel = viewModel()
) {
    var menuExpanded by remember { mutableStateOf(false) }

    // Observa o usuário logado
    val loggedUser by authVM.loggedUser.collectAsState(initial = null)

    Surface(
        shadowElevation = 4.dp,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // --- LOGO ---
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo Elas Saúde",
                modifier = Modifier.height(32.dp)
            )

            // --- ÁREA DO USUÁRIO ---
            Box {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                        .clickable { menuExpanded = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (loggedUser != null) {
                        Image(
                            painter = painterResource(id = R.drawable.usuario_avatar),
                            contentDescription = "Foto de Perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // SE DESLOGADO: Mostra o ícone padrão
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Menu Suspenso
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    // Exibe o nome do usuário se estiver logado
                    if (loggedUser != null) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Olá, ${loggedUser?.nome}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Paciente", fontSize = 12.sp, color = Color.Gray)
                                }
                            },
                            onClick = { menuExpanded = false },
                            enabled = false
                        )
                        HorizontalDivider()
                    }

                    DropdownMenuItem(
                        text = { Text("Encontre um profissional") },
                        onClick = {
                            menuExpanded = false
                            navController.navigate(Routes.PROFESSIONALS)
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Meus agendamentos") },
                        onClick = {
                            menuExpanded = false
                            navController.navigate(Routes.APPOINTMENTS)
                        }
                    )

                    HorizontalDivider()

                    DropdownMenuItem(
                        text = { Text("Sair", color = Color.Red) },
                        onClick = {
                            menuExpanded = false
                            authVM.logout {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}