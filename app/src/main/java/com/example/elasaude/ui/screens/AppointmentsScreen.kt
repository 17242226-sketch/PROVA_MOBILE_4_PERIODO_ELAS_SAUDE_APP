package com.example.elasaude.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.elasaude.ui.Routes
import com.example.elasaude.ui.components.ElasSaudeTopBar
import com.example.elasaude.ui.theme.PrimaryPink
import com.example.elasaude.ui.theme.SoftGray
import com.example.elasaude.viewmodel.AppointmentsViewModel
import com.example.elasaude.viewmodel.AuthViewModel
import com.example.elasaude.viewmodel.ProfessionalsViewModel

@Composable
fun AppointmentsScreen(
    navController: NavController,
    appointmentsVM: AppointmentsViewModel = viewModel(),
    authVM: AuthViewModel = viewModel(),
    profVM: ProfessionalsViewModel = viewModel()
) {
    val appointments by appointmentsVM.appointments.collectAsState(initial = emptyList())
    val user by authVM.loggedUser.collectAsState(initial = null)
    val professionals by profVM.filteredProfessionals.collectAsState(initial = emptyList())

    val meus = appointments.filter { it.usuarioId == user?.id }

    Column(modifier = Modifier.fillMaxSize().background(SoftGray)) {
        ElasSaudeTopBar(navController)

        Column(modifier = Modifier.padding(16.dp)) {

            // --- CABEÇALHO ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Meus Agendamentos", fontSize = 22.sp, fontWeight = FontWeight.Bold)

                Button(
                    onClick = { navController.navigate(Routes.PROFESSIONALS) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Novo +", fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (meus.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Você ainda não tem agendamentos.", color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { navController.navigate(Routes.PROFESSIONALS) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Encontrar um Profissional")
                    }
                }
            } else {
                // Lista de Agendamentos
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(meus) { ag ->
                        val prof = professionals.find { it.id == ag.profissionalId }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(prof?.nome ?: "—", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(ag.dataHora, color = PrimaryPink)
                                Spacer(Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Status: ${ag.status}", color = Color.Gray)

                                    Button(
                                        onClick = { appointmentsVM.cancelAppointment(ag.id) {} },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(36.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text("Cancelar", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}