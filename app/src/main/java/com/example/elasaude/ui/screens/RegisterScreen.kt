package com.example.elasaude.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.elasaude.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(navController: NavController, authVM: AuthViewModel = viewModel()) {
    var nome by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var nascimento by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var senha2 by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Cadastrar paciente", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(20.dp))

        val modifierField = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        val shape = RoundedCornerShape(12.dp)

        OutlinedTextField(nome, { nome = it }, label = { Text("Nome completo") }, modifier = modifierField, shape = shape)
        OutlinedTextField(cpf, { cpf = it }, label = { Text("CPF") }, modifier = modifierField, shape = shape)
        OutlinedTextField(email, { email = it }, label = { Text("E-mail") }, modifier = modifierField, shape = shape)
        OutlinedTextField(telefone, { telefone = it }, label = { Text("Telefone") }, modifier = modifierField, shape = shape)

        OutlinedTextField(
            value = nascimento,
            onValueChange = { nascimento = it },
            label = { Text("Data de nascimento (DD/MM/AAAA)") },
            modifier = modifierField, shape = shape
        )

        OutlinedTextField(senha, { senha = it }, label = { Text("Senha") }, visualTransformation = PasswordVisualTransformation(), modifier = modifierField, shape = shape)
        OutlinedTextField(senha2, { senha2 = it }, label = { Text("Repita a Senha") }, visualTransformation = PasswordVisualTransformation(), modifier = modifierField, shape = shape)

        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                shape = shape
            ) { Text("Voltar") }

            Button(
                onClick = {
                    if (senha == senha2) {
                        authVM.registerUser(nome, email, cpf, telefone, nascimento, senha) { ok, _ ->
                            if (ok) navController.popBackStack()
                        }
                    }
                },
                shape = shape
            ) { Text("Cadastrar") }
        }
    }
}