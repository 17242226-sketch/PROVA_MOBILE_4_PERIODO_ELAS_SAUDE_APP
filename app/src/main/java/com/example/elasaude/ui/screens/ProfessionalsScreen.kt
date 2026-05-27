package com.example.elasaude.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.elasaude.ui.components.ElasSaudeTopBar
import com.example.elasaude.ui.theme.PrimaryPink
import com.example.elasaude.ui.theme.SoftGray
import com.example.elasaude.viewmodel.ProfessionalsViewModel

@Composable
fun ProfessionalsScreen(
    navController: NavController,
    profVM: ProfessionalsViewModel = viewModel()
) {
    val list by profVM.filteredProfessionals.collectAsState()
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(SoftGray)) {

        ElasSaudeTopBar(navController)

        Column(modifier = Modifier.padding(16.dp)) {

            // Cabeçalho
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Encontre um profissional",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { navController.navigate(Routes.APPOINTMENTS) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Meus Agendamentos", fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Busca
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    profVM.search(it)
                },
                placeholder = { Text("Buscar por nome ou especialidade") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // --- IMAGEM DO PROFISSIONAL ---
                            // Seleciona a imagem baseada no ID do médico
                            val imageRes = when(item.id) {
                                1 -> R.drawable.prof_1
                                2 -> R.drawable.prof_2
                                3 -> R.drawable.prof_3
                                4 -> R.drawable.prof_4
                                else -> R.drawable.usuario_avatar
                            }

                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = "Foto ${item.nome}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.nome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(item.especialidade, color = PrimaryPink, fontSize = 14.sp)
                                Text("CRM: ${item.crm}", color = Color.Gray, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { navController.navigate("schedule/${item.id}") },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Agendar")
                            }
                        }
                    }
                }
            }
        }
    }
}