@file:Suppress("DEPRECATION")

package com.example.elasaude.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.elasaude.viewmodel.AppointmentsViewModel
import com.example.elasaude.viewmodel.AuthViewModel
import com.example.elasaude.viewmodel.ProfessionalsViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ScheduleScreen(
    navController: NavController,
    profIdStr: String,
    appointmentsVM: AppointmentsViewModel = viewModel(),
    authVM: AuthViewModel = viewModel(),
    professionalsVM: ProfessionalsViewModel = viewModel()
) {
    val profId = profIdStr.toIntOrNull() ?: return
    val professionals by professionalsVM.filteredProfessionals.collectAsState(initial = emptyList())
    val prof = professionals.find { it.id == profId }

    // Leitura dos agendamentos para verificação
    val allAppointments by appointmentsVM.appointments.collectAsState(initial = emptyList())

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    val nextDays = remember {
        (0..5).map { LocalDate.now().plusDays(it.toLong()) }
    }

    Column(modifier = Modifier.fillMaxSize().background(SoftGray)) {
        ElasSaudeTopBar(navController)

        Column(modifier = Modifier.padding(24.dp)) {
            Text("Agendar Consulta", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))

            // --- CARD DO PROFISSIONAL ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Seleção da imagem pelo ID
                    val imageRes = when(profId) {
                        1 -> R.drawable.prof_1
                        2 -> R.drawable.prof_2
                        3 -> R.drawable.prof_3
                        4 -> R.drawable.prof_4
                        else -> R.drawable.usuario_avatar
                    }

                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                    )

                    Spacer(Modifier.width(16.dp))

                    Column {
                        Text(prof?.nome ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(prof?.especialidade ?: "", color = PrimaryPink, fontWeight = FontWeight.Medium)
                        Text("CRM: ${prof?.crm ?: ""}", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Seletor de Datas
            Text("Selecione o Dia", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(nextDays) { date ->
                    val isSelected = date == selectedDate
                    val dayName = date.format(DateTimeFormatter.ofPattern("EEE", Locale("pt", "BR"))).replace(".", "")
                    val dayNumber = date.format(DateTimeFormatter.ofPattern("dd"))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) PrimaryPink else Color.White),
                        modifier = Modifier
                            .width(60.dp)
                            .height(70.dp)
                            .clickable { selectedDate = date }
                            .border(1.dp, if (isSelected) PrimaryPink else Color.LightGray, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(dayName.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = if (isSelected) Color.White else Color.Gray)
                            Text(dayNumber, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Grid de Horários
            val dataExibicao = selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            Text("Horários disponíveis para $dataExibicao", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(12.dp))

            val todosHorarios = listOf("08:00", "09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00", "17:00")

            val horariosDisponiveis = todosHorarios.filter { hora ->
                val dataHoraCheck = "$dataExibicao às $hora"
                val isOccupied = allAppointments.any { apt ->
                    apt.profissionalId == profId && apt.dataHora == dataHoraCheck && apt.status != "cancelado"
                }
                !isOccupied
            }

            if (horariosDisponiveis.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    Text("Agenda cheia para este dia.", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(horariosDisponiveis) { hora ->
                        OutlinedButton(
                            onClick = {
                                val user = authVM.loggedUser.value
                                if (user != null) {
                                    val dataSalvar = "$dataExibicao às $hora"
                                    appointmentsVM.createAppointment(user.id, profId, dataSalvar) { ok, _ ->
                                        if(ok) navController.navigate(Routes.APPOINTMENTS)
                                    }
                                } else {
                                    navController.navigate(Routes.LOGIN)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = PrimaryPink)
                        ) {
                            Text(hora)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                Text("Voltar")
            }
        }
    }
}