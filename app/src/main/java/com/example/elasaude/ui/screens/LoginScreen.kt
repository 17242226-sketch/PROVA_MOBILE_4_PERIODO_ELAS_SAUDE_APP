package com.example.elasaude.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.elasaude.R
import com.example.elasaude.ui.Routes
import com.example.elasaude.ui.theme.PrimaryPink
import com.example.elasaude.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    authVM: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    val logged by authVM.loggedUser.collectAsState(initial = null)

    // Estados para o Alerta de Erro
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Efeito para navegar se já estiver logado
    LaunchedEffect(logged) {
        if (logged != null) {
            navController.navigate(Routes.PROFESSIONALS) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- LOGO ---
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo Elas Saúde",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .height(160.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            text = "Cuidando da saúde da mulher",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text("Entrar", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(16.dp))

        // Campos de Texto
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it },
            label = { Text("Senha") },
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        // Botão Principal
        Button(
            onClick = {
                authVM.login(email, senha) { ok, msg ->
                    if (!ok) {
                        errorMessage = msg
                        showErrorDialog = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink)
        ) {
            Text("Entrar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Esqueceu a senha?",
            color = PrimaryPink,
            modifier = Modifier.clickable { navController.navigate(Routes.RECOVER) }
        )

        Spacer(Modifier.height(24.dp))

        Row {
            Text("Ainda não tem conta? ")
            Text(
                "Cadastre-se",
                color = PrimaryPink,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate(Routes.REGISTER) }
            )
        }
    }

    // --- JANELA DE AVISO (Dialog) ---
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = {
                Text(text = "Atenção", fontWeight = FontWeight.Bold, color = PrimaryPink)
            },
            text = {
                Text(text = errorMessage)
            },
            confirmButton = {
                Button(
                    onClick = { showErrorDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}