package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicApp(
    viewModel: ClinicViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(0) }
    val tabLabels = listOf("Pacientes", "Triagem", "Consultas", "Roster", "Analytics AI")
    val tabIcons = listOf(
        Icons.Default.Person,
        Icons.Default.Warning,
        Icons.Default.Favorite,
        Icons.Default.Info,
        Icons.Default.Refresh
    )

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 8.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu de Navegação",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                title = {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Atendimento Clínico AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Controle Integrado de Saúde",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Sessão Usuário",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    tabLabels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                            icon = {
                                Icon(
                                    imageVector = tabIcons[index],
                                    contentDescription = label
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentTab) {
                0 -> PatientsScreen(viewModel)
                1 -> TriageScreen(viewModel)
                2 -> ConsultationsScreen(viewModel)
                3 -> RosterScreen(viewModel)
                4 -> AnalyticsScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 1. SERVICES & CUSTOM CARD DECORATORS
// ==========================================

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ManchesterBadge(riskLabel: String) {
    val level = ManchesterTriage.parseFromLabel(riskLabel)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(level.color)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = level.label,
            color = level.textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

// ==========================================
// 2. PACIENTES SCREEN (PATI_TAB)
// ==========================================

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PatientsScreen(viewModel: ClinicViewModel) {
    val patients by viewModel.patients.collectAsState()
    val selectedPatientId by viewModel.selectedPatientId.collectAsState()
    val selectedPatient by viewModel.selectedPatient.collectAsState()
    val selectedTriages by viewModel.selectedPatientTriages.collectAsState()
    val selectedConsultations by viewModel.selectedPatientConsultations.collectAsState()

    val aiSummary by viewModel.patientSummary.collectAsState()
    val loadingSummary by viewModel.loadingSummary.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredPatients = patients.filter {
        it.nome.contains(searchQuery, ignoreCase = true) ||
        it.cpf.contains(searchQuery) ||
        it.numeroProntuario.contains(searchQuery, ignoreCase = true)
    }

    if (selectedPatientId != null && selectedPatient != null) {
        // --- DETAIL SCREEN ---
        val patient = selectedPatient!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.selectPatient(null) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = patient.nome,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Prontuário: ${patient.numeroProntuario} | Convênio: ${patient.convenio}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Clinical Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Informações Pessoais", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "CPF:", fontWeight = FontWeight.Bold)
                        Text(text = patient.cpf, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Nascimento:", fontWeight = FontWeight.Bold)
                        Text(text = patient.dataNascimento, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Tel/Contato:", fontWeight = FontWeight.Bold)
                        Text(text = patient.telefone, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Integration 1: AI Clinical Summary (Revisor Clínico)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "Resumo de Prontuário Inteligente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        if (!loadingSummary) {
                            Button(
                                onClick = { viewModel.generatePatientSummary(patient, selectedTriages, selectedConsultations) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Gerar com IA", fontSize = 12.sp)
                            }
                        }
                    }

                    if (loadingSummary) {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeWidth = 3.dp)
                        }
                    } else if (aiSummary.isNotEmpty()) {
                        Text(
                            text = aiSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        )
                    } else {
                        Text(
                            text = "Clique em 'Gerar com IA' para que o assistente Gemini examine o prontuário estruturado e gere um resumo clínico instantâneo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Triage list
            SectionHeader(title = "Controle de Triagens (${selectedTriages.size})", icon = Icons.Default.Warning)
            if (selectedTriages.isEmpty()) {
                Text(
                    text = "Nenhuma triagem clínica registrada no prontuário.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                selectedTriages.forEach { triage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = triage.dataHora, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                ManchesterBadge(riskLabel = triage.classificacaoRisco)
                            }
                            Text(
                                text = "Enfermeiro(a): ${triage.enfermeiroNome} | Coren: ${triage.coren ?: "N/D"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Pressão: ${triage.pressaoSistolica.toInt()}/${triage.pressaoDiastolica.toInt()} mmHg", fontSize = 12.sp)
                                    Text(text = "Temperatura: ${triage.temperatura} °C", fontSize = 12.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Peso: ${triage.peso} kg", fontSize = 12.sp)
                                    Text(text = "Altura: ${triage.altura} m", fontSize = 12.sp)
                                    Text(text = "IMC: ${triage.calcularIMC()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Consultations list
            SectionHeader(title = "Controle de Consultas (${selectedConsultations.size})", icon = Icons.Default.Favorite)
            if (selectedConsultations.isEmpty()) {
                Text(
                    text = "Nenhuma consulta médica consolidada no prontuário.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                selectedConsultations.forEach { consult ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = consult.dataHora, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "Atendido",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = "Responsável: Dr(a). ${consult.medicoNome} (${consult.crm ?: "CRM N/D"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Diagnóstico:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = consult.diagnostico, style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Conduta / Prescrição:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                text = consult.prescricao,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
        // --- MASTER LIST ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Diretório de Pacientes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(text = "Gerencie cadastros, triagens e prontuários", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                }
            }

            // Search Bar - Engineered to match the Geometric Balance pill search bar style
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                placeholder = { Text("Buscar por Nome, CPF ou Prontuário...", fontSize = 14.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Lupa", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            // Patient List
            if (filteredPatients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum paciente cadastrado encontrado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPatients) { p ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectPatient(p.id) },
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = p.nome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Reg: ${p.numeroProntuario} | Convenio: ${p.convenio}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "CPF: ${p.cpf}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Details",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CADASTRO DIALOG ---
    if (showAddDialog) {
        var nome by remember { mutableStateOf("") }
        var cpf by remember { mutableStateOf("") }
        var telefone by remember { mutableStateOf("") }
        var birthDate by remember { mutableStateOf("") }
        var convenio by remember { mutableStateOf("Particular") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registrar Novo Paciente (Recepção)", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome Completo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cpf,
                        onValueChange = { cpf = it },
                        label = { Text("CPF") },
                        placeholder = { Text("ex: 555.666.777-88") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = telefone,
                        onValueChange = { telefone = it },
                        label = { Text("Telefone") },
                        placeholder = { Text("ex: (84) 98800-1111") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it },
                        label = { Text("Data Nascimento") },
                        placeholder = { Text("ex: 30/04/1965") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = convenio,
                        onValueChange = { convenio = it },
                        label = { Text("Convênio Médico") },
                        placeholder = { Text("ex: Unimed, Particular, etc.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nome.isNotBlank() && cpf.isNotBlank()) {
                            viewModel.registerPatient(nome, cpf, telefone, birthDate, convenio) {
                                showAddDialog = false
                            }
                        }
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ==========================================
// 3. TRIAGEM SCREEN (TRIA_TAB)
// ==========================================

@Composable
fun TriageScreen(viewModel: ClinicViewModel) {
    val patients by viewModel.patients.collectAsState()
    val staffList by viewModel.staffList.collectAsState()
    val triages by viewModel.triages.collectAsState()

    var showTriageDialog by remember { mutableStateOf(false) }

    val nurses = staffList.filter { it.cargoType == "ENFERMEIRO" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Triagem de Risco", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = "Escala de Manchester simplificada baseada em sinais vitais", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            FloatingActionButton(
                onClick = { showTriageDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Triage")
            }
        }

        // Triage history list
        if (triages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhuma triagem clínica realizada hoje.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(triages) { t ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = t.pacienteNome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Prontuário: ${t.pacienteProntuario}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ManchesterBadge(riskLabel = t.classificacaoRisco)
                            }
                            
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Sinais Vitais", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = "PA: ${t.pressaoSistolica.toInt()}/${t.pressaoDiastolica.toInt()} mmHg")
                                    Text(text = "Temperatura: ${t.temperatura} °C")
                                }
                                Column {
                                    Text(text = "Duração / IMC", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = "Peso/Alt: ${t.peso} kg / ${t.altura} m")
                                    Text(text = "IMC: ${t.calcularIMC()}")
                                }
                            }
                            
                            Text(
                                text = "Avaliador(a): ${t.enfermeiroNome} | Coren: ${t.coren ?: "N/D"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTriageDialog) {
        var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
        var selectedNurse by remember { mutableStateOf<StaffEntity?>(null) }
        var systol by remember { mutableStateOf("") }
        var diastol by remember { mutableStateOf("") }
        var temp by remember { mutableStateOf("") }
        var weight by remember { mutableStateOf("") }
        var height by remember { mutableStateOf("") }
        
        var patientDropdownExpanded by remember { mutableStateOf(false) }
        var nurseDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showTriageDialog = false },
            title = { Text("Registrar Ficha de Triagem de Risco", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    
                    // Patient Selection
                    Text("1. Selecione o Paciente", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { patientDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(selectedPatient?.nome ?: "Selecionar Paciente da Recepção...")
                        }
                        DropdownMenu(
                            expanded = patientDropdownExpanded,
                            onDismissRequest = { patientDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.85f).height(200.dp)
                        ) {
                            patients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.nome} (${p.numeroProntuario})") },
                                    onClick = {
                                        selectedPatient = p
                                        patientDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Nurse Selection
                    Text("2. Selecione o Enfermeiro Triador", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { nurseDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(selectedNurse?.nome ?: "Selecionar Enfermeiro triador...")
                        }
                        DropdownMenu(
                            expanded = nurseDropdownExpanded,
                            onDismissRequest = { nurseDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            nurses.forEach { n ->
                                DropdownMenuItem(
                                    text = { Text("${n.nome} (${n.coren ?: "COREN N/D"})") },
                                    onClick = {
                                        selectedNurse = n
                                        nurseDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Divider()

                    // Signs Inputs
                    Text("3. Parâmetros Biométricos & Sinais", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = systol,
                            onValueChange = { systol = it },
                            label = { Text("Sistólica") },
                            placeholder = { Text("mmHg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = diastol,
                            onValueChange = { diastol = it },
                            label = { Text("Diastólica") },
                            placeholder = { Text("mmHg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = temp,
                        onValueChange = { temp = it },
                        label = { Text("Temperatura Corporal (°C)") },
                        placeholder = { Text("ex: 37.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Peso (kg)") },
                            placeholder = { Text("ex: 72") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("Altura (m)") },
                            placeholder = { Text("ex: 1.75") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Pre-calculating Manchester classification directly
                    val sVal = systol.toDoubleOrNull() ?: 0.0
                    val dVal = diastol.toDoubleOrNull() ?: 0.0
                    val tVal = temp.toDoubleOrNull() ?: 0.0
                    val wVal = weight.toDoubleOrNull() ?: 0.0
                    val hVal = height.toDoubleOrNull() ?: 0.0

                    if (sVal > 0 && dVal > 0 && tVal > 0) {
                        val computedLevel = ManchesterTriage.classificarRisco(sVal, dVal, tVal, wVal, hVal)
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = computedLevel.color)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Classificação de Risco Prévia:",
                                    color = computedLevel.textColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${computedLevel.label} (${computedLevel.description})",
                                    color = computedLevel.textColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Aguarde: ${computedLevel.waitTimeText}",
                                    color = computedLevel.textColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pat = selectedPatient
                        val nur = selectedNurse
                        val s = systol.toDoubleOrNull()
                        val d = diastol.toDoubleOrNull()
                        val t = temp.toDoubleOrNull()
                        val w = weight.toDoubleOrNull() ?: 70.0
                        val h = height.toDoubleOrNull() ?: 1.70

                        if (pat != null && nur != null && s != null && d != null && t != null) {
                            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            val currentStr = sdf.format(Date())
                            
                            viewModel.registerTriage(pat.id, nur.id, currentStr, s, d, t, w, h) {
                                showTriageDialog = false
                            }
                        }
                    }
                ) {
                    Text("Salvar Triage")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTriageDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ==========================================
// 4. CONSULTAS SCREEN (CONS_TAB)
// ==========================================

@Composable
fun ConsultationsScreen(viewModel: ClinicViewModel) {
    val patients by viewModel.patients.collectAsState()
    val staffList by viewModel.staffList.collectAsState()
    val triages by viewModel.triages.collectAsState()
    val consultations by viewModel.consultations.collectAsState()

    var showConsultDialog by remember { mutableStateOf(false) }

    val doctors = staffList.filter { it.cargoType == "MEDICO" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Consultas Médicas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = "Roteiro de Atendimento Médico e Prescrições", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            FloatingActionButton(
                onClick = { showConsultDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Nova Consulta")
            }
        }

        if (consultations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhuma consulta médica de prontuário eletrônico feita hoje.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(consultations) { c ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = c.pacienteNome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Prontuário: ${c.pacienteProntuario}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = c.dataHora,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            
                            Text(text = "Diagnóstico Registrado:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = c.diagnostico, style = MaterialTheme.typography.bodyMedium)
                            
                            Text(text = "Conduta / Prescrição Clínica:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = c.prescricao,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp
                                )
                            }
                            
                            Text(
                                text = "Atendido por: Dr(a). ${c.medicoNome} | ${c.crm ?: "CRM N/D"} - ${c.especialidade ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConsultDialog) {
        var selectedPatient by remember { mutableStateOf<PatientEntity?>(null) }
        var selectedDoctor by remember { mutableStateOf<StaffEntity?>(null) }
        var diagnostico by remember { mutableStateOf("") }
        var prescricao by remember { mutableStateOf("") }
        var sintomasInput by remember { mutableStateOf("") }

        val aiSuggestion by viewModel.clinicalSuggestion.collectAsState()
        val loadingSuggestion by viewModel.loadingSuggestion.collectAsState()

        var patientDropdownExpanded by remember { mutableStateOf(false) }
        var doctorDropdownExpanded by remember { mutableStateOf(false) }

        // Find most recent triage of selected patient
        val matchingTriage = selectedPatient?.let { patient ->
            triages.firstOrNull { it.pacienteId == patient.id }
        }

        AlertDialog(
            onDismissRequest = {
                viewModel.clearClinicalSuggestion()
                showConsultDialog = false
            },
            title = { Text("Registrar Consulta Médica", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    
                    // Patient Selection
                    Text("1. Selecione o Paciente", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { patientDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(selectedPatient?.nome ?: "Selecionar Paciente...")
                        }
                        DropdownMenu(
                            expanded = patientDropdownExpanded,
                            onDismissRequest = { patientDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.85f).height(200.dp)
                        ) {
                            patients.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.nome} (${p.numeroProntuario})") },
                                    onClick = {
                                        selectedPatient = p
                                        patientDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Info triage attached
                    if (matchingTriage != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseOnSurface)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Ficha de Triagem acoplada", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                                    ManchesterBadge(riskLabel = matchingTriage.classificacaoRisco)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Sinais: Temp: ${matchingTriage.temperatura}°C | PA: ${matchingTriage.pressaoSistolica.toInt()}/${matchingTriage.pressaoDiastolica.toInt()} mmHg | IMC: ${matchingTriage.calcularIMC()}",
                                    fontSize = 11.sp
                                )
                            }
                        }
                    } else if (selectedPatient != null) {
                        Text(
                            "Atenção: Paciente não tem ficha de triagem registrada hoje. Triagem prévia recomendável.",
                            color = Color(0xFFD32F2F),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Doctor Selection
                    Text("2. Médico Assistente", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { doctorDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(selectedDoctor?.nome ?: "Selecionar Médico responsável...")
                        }
                        DropdownMenu(
                            expanded = doctorDropdownExpanded,
                            onDismissRequest = { doctorDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            doctors.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text("${d.nome} (${d.especialidade ?: "Geral"})") },
                                    onClick = {
                                        selectedDoctor = d
                                        doctorDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Divider()

                    // Integration 2: GEMINI CONSULTATION HELPER
                    Text("3. Diagnóstico Automático Assistido por IA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = sintomasInput,
                        onValueChange = { sintomasInput = it },
                        label = { Text("Descreva sintomas observados") },
                        placeholder = { Text("ex: cefaleia forte, febre há 3 dias com tosse produtiva...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (matchingTriage != null && sintomasInput.isNotBlank()) {
                                    viewModel.generateClinicalSuggestion(sintomasInput, matchingTriage)
                                }
                            },
                            enabled = matchingTriage != null && sintomasInput.isNotBlank() && !loadingSuggestion,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (loadingSuggestion) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Otimizar e Sugerir com IA", fontSize = 12.sp)
                            }
                        }
                    }

                    if (aiSuggestion.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Assistente Clínico Gemini:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                Text(
                                    text = aiSuggestion,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                                Button(
                                    onClick = {
                                        diagnostico = "Hipótese de: " + sintomasInput
                                        prescricao = aiSuggestion.take(1000) // copy content
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("Copiar Parecer para Diagnóstico/Prescrição", fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Divider()

                    // Standard Fields
                    Text("4. Registros Clínicos Consolidados", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedTextField(
                        value = diagnostico,
                        onValueChange = { diagnostico = it },
                        label = { Text("Diagnóstico / Conclusão") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prescricao,
                        onValueChange = { prescricao = it },
                        label = { Text("Prescrição Médica e Dose") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pat = selectedPatient
                        val doc = selectedDoctor
                        if (pat != null && doc != null && diagnostico.isNotBlank() && prescricao.isNotBlank()) {
                            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            val currentStr = sdf.format(Date())
                            
                            viewModel.registerConsultation(pat.id, doc.id, currentStr, diagnostico, prescricao) {
                                viewModel.clearClinicalSuggestion()
                                showConsultDialog = false
                            }
                        }
                    }
                ) {
                    Text("Concluir Atendimento")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.clearClinicalSuggestion()
                        showConsultDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ==========================================
// 5. ESCALONAMENTO DE PROFISSIONAIS (ROST_TAB)
// ==========================================

@Composable
fun RosterScreen(viewModel: ClinicViewModel) {
    val staffList by viewModel.staffList.collectAsState()
    var showAddStaffDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Corpo Clínico & Equipe", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(text = "Roster de colaboradores e profissionais de saúde", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            FloatingActionButton(
                onClick = { showAddStaffDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Staff")
            }
        }

        // Polymorphic Employee Cards list
        if (staffList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhum colaborador registrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(staffList) { f ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = f.nome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Matrícula: ${f.matricula} | Setor: ${f.setor}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when (f.cargoType) {
                                                "MEDICO" -> MaterialTheme.colorScheme.primaryContainer
                                                "ENFERMEIRO" -> MaterialTheme.colorScheme.secondaryContainer
                                                else -> MaterialTheme.colorScheme.tertiaryContainer
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = f.cargoType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = when (f.cargoType) {
                                            "MEDICO" -> MaterialTheme.colorScheme.onPrimaryContainer
                                            "ENFERMEIRO" -> MaterialTheme.colorScheme.onSecondaryContainer
                                            else -> MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            
                            // Demostrando herança múltipla / polimorfismo do modelo original:
                            when (f.cargoType) {
                                "MEDICO" -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(text = "CRM: ${f.crm ?: "CRM N/D"} | Área: ${f.especialidade ?: "Geral"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                "ENFERMEIRO" -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Text(text = "COREN: ${f.coren ?: "COREN N/D"} | Turno: ${f.turno ?: "Geral"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                "RECEPCIONISTA" -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                                        Text(text = "Turno Cadastrado: ${f.turno ?: "Integral"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Remuneração CLT: R$ ${String.format(Locale.US, "%,.2f", f.salario)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Nasc: ${f.dataNascimento}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStaffDialog) {
        var nome by remember { mutableStateOf("") }
        var cpf by remember { mutableStateOf("") }
        var telefone by remember { mutableStateOf("") }
        var nasc by remember { mutableStateOf("") }
        var matricula by remember { mutableStateOf("") }
        var salarioText by remember { mutableStateOf("") }
        var setor by remember { mutableStateOf("") }
        var cargoSelected by remember { mutableStateOf("RECEPCIONISTA") } // RECEPCIONISTA, ENFERMEIRO, MEDICO
        
        var crm by remember { mutableStateOf("") }
        var especialidade by remember { mutableStateOf("") }
        var coren by remember { mutableStateOf("") }
        var turno by remember { mutableStateOf("Manhã") }

        AlertDialog(
            onDismissRequest = { showAddStaffDialog = false },
            title = { Text("Cadastrar Colaborador Hospitalar", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    
                    // Segmented Cargo Select
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("RECEPCIONISTA", "ENFERMEIRO", "MEDICO").forEach { cargo ->
                            Button(
                                onClick = { cargoSelected = cargo },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (cargoSelected == cargo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (cargoSelected == cargo) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(cargo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome Completo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cpf,
                        onValueChange = { cpf = it },
                        label = { Text("CPF") },
                        placeholder = { Text("ex: 222.333.444-55") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = telefone,
                        onValueChange = { telefone = it },
                        label = { Text("Telefone") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nasc,
                        onValueChange = { nasc = it },
                        label = { Text("Data Nascimento (dd/mm/aaaa)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = matricula,
                        onValueChange = { matricula = it },
                        label = { Text("Nova Matrícula") },
                        placeholder = { Text("ex: ENF-001, MED-001") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = salarioText,
                        onValueChange = { salarioText = it },
                        label = { Text("Salário CLT") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = setor,
                        onValueChange = { setor = it },
                        label = { Text("Setor de Atuação") },
                        placeholder = { Text("ex: Pediatria, Triagem, Cardiologia") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Specific polymorphic fields view
                    when (cargoSelected) {
                        "MEDICO" -> {
                            OutlinedTextField(
                                value = crm,
                                onValueChange = { crm = it },
                                label = { Text("Número do CRM") },
                                placeholder = { Text("CRM-RN 12345") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = especialidade,
                                onValueChange = { especialidade = it },
                                label = { Text("Especialidade Médica") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "ENFERMEIRO" -> {
                            OutlinedTextField(
                                value = coren,
                                onValueChange = { coren = it },
                                label = { Text("COREN-RN") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = turno,
                                onValueChange = { turno = it },
                                label = { Text("Turno (Manhã / Tarde / Noite)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "RECEPCIONISTA" -> {
                            OutlinedTextField(
                                value = turno,
                                onValueChange = { turno = it },
                                label = { Text("Turno (Manhã / Tarde / Noite)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val salVal = salarioText.toDoubleOrNull() ?: 1500.0
                        if (nome.isNotBlank() && cpf.isNotBlank() && matricula.isNotBlank()) {
                            viewModel.registerStaff(
                                nome, cpf, telefone, nasc, matricula, salVal, setor, cargoSelected,
                                crm, especialidade, coren, turno
                            ) {
                                showAddStaffDialog = false
                            }
                        }
                    }
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStaffDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ==========================================
// 6. ANALYTICS & STATS SCREEN (ANALY_TAB)
// ==========================================

@Composable
fun AnalyticsScreen(viewModel: ClinicViewModel) {
    val patients by viewModel.patients.collectAsState()
    val staffList by viewModel.staffList.collectAsState()
    val triages by viewModel.triages.collectAsState()
    val consultations by viewModel.consultations.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(text = "Unidade de Saúde AI Analytics", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(text = "Relatório consolidado e auditoria sistêmica", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Operational counter cards grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pacientes", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Text("${patients.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Corpo Clínico", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                    Text("${staffList.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Triagens", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.tertiary)
                    Text("${triages.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Consultas", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${consultations.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Triage distribution chart emulation
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Distribuição de Urgência (Manchester)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                val levelGroup = triages.groupBy { it.classificacaoRisco }
                
                ManchesterTriage.RiskLevel.entries.forEach { risk ->
                    val ct = levelGroup[risk.name]?.size ?: 0
                    val percent = if (triages.isNotEmpty()) ct.toFloat() / triages.size else 0f
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(risk.color)
                                .padding(vertical = 4.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(risk.label, color = risk.textColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                        
                        LinearProgressIndicator(
                            progress = { percent },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape),
                            color = risk.color,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                        )
                        
                        Text("$ct", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Consolidated system audit output console (matching Main.java output report!)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.5f)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151515))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Terminal do Sistema (Histórico)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
                
                Divider(color = Color(0xFF4CAF50).copy(alpha = 0.4f))
                
                val consoleLogs = remember(triages, consultations) {
                    val logs = mutableListOf<String>()
                    logs.add("========== INICIALIZAÇÃO SISTEMA ==========")
                    logs.add("Sistema de Atendimento Unimed iniciado com sucesso.")
                    logs.add("Carregado: ${staffList.size} colaboradores clínicos.")
                    logs.add("Carregado: ${patients.size} prontuários de pacientes.")
                    
                    if (triages.isNotEmpty() || consultations.isNotEmpty()) {
                        logs.add("\n========== LOGS EVENTOS CLÍNICOS ==========")
                        triages.forEach { t ->
                            logs.add("[TRIAGEM REALIZADA] Paciente ${t.pacienteNome} | Avaliador: ${t.enfermeiroNome} [COREN: ${t.coren ?: "N/D"}] | Risco: ${t.classificacaoRisco}")
                        }
                        consultations.forEach { c ->
                            logs.add("[CONSULTA REGISTRADA] Paciente ${c.pacienteNome} | Médico: Dr. ${c.medicoNome} [CRM: ${c.crm ?: "N/D"}] | Diagnóstico: ${c.diagnostico}")
                        }
                    }
                    
                    logs.add("\n================ AUDITORIA FINAL ================")
                    logs.add("Sist_Vaz: Total Consultas: ${ConsultationEntity::class.simpleName ?: "Consulta"} registradas = ${consultations.size}")
                    logs.add("Sistema ativo. Até logo!")
                    logs
                }

                consoleLogs.forEach { logLine ->
                    Text(
                        text = logLine,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color(0xFFE0E0E0),
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
