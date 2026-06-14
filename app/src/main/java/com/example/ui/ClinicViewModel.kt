package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ClinicViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ClinicDatabase.getDatabase(application)
    private val repository = ClinicRepository(database.clinicDao())

    // UI flows from database
    val patients: StateFlow<List<PatientEntity>> = repository.patients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staffList: StateFlow<List<StaffEntity>> = repository.staffList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val triages: StateFlow<List<TriageWithDetails>> = repository.triages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consultations: StateFlow<List<ConsultationWithDetails>> = repository.consultations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // State for selected items or details
    private val _selectedPatientId = MutableStateFlow<Int?>(null)
    val selectedPatientId: StateFlow<Int?> = _selectedPatientId.asStateFlow()

    // Flow for current selected patient entity
    val selectedPatient: StateFlow<PatientEntity?> = _selectedPatientId
        .flatMapLatest { id ->
            if (id == null) flowOf<PatientEntity?>(null)
            else flow { emit(repository.getPatientById(id)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Flow of triage assessments for the selected patient
    val selectedPatientTriages: StateFlow<List<TriageWithDetails>> = _selectedPatientId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getTriagesForPatient(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flow of medical consultations for the selected patient
    val selectedPatientConsultations: StateFlow<List<ConsultationWithDetails>> = _selectedPatientId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getConsultationsForPatient(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI states
    private val _clinicalSuggestion = MutableStateFlow("")
    val clinicalSuggestion: StateFlow<String> = _clinicalSuggestion.asStateFlow()

    private val _loadingSuggestion = MutableStateFlow(false)
    val loadingSuggestion: StateFlow<Boolean> = _loadingSuggestion.asStateFlow()

    private val _patientSummary = MutableStateFlow("")
    val patientSummary: StateFlow<String> = _patientSummary.asStateFlow()

    private val _loadingSummary = MutableStateFlow(false)
    val loadingSummary: StateFlow<Boolean> = _loadingSummary.asStateFlow()

    init {
        // Run seed check when ViewModel is first created
        viewModelScope.launch {
            repository.checkForSeedData()
        }
    }

    fun selectPatient(patientId: Int?) {
        _selectedPatientId.value = patientId
        // Reset patient-specific AI summaries
        _patientSummary.value = ""
    }

    // --- Insert Operations ---
    
    fun registerPatient(
        nome: String,
        cpf: String,
        telefone: String,
        dataNascimento: String,
        convenio: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val count = patients.value.size + 1
            val formattedProntuario = "PRONT-${count.toString().padStart(4, '0')}"
            
            repository.insertPatient(
                PatientEntity(
                    nome = nome,
                    cpf = cpf,
                    telefone = telefone,
                    dataNascimento = dataNascimento,
                    numeroProntuario = formattedProntuario,
                    convenio = convenio
                )
            )
            onSuccess()
        }
    }

    fun registerStaff(
        nome: String,
        cpf: String,
        telefone: String,
        dataNascimento: String,
        matricula: String,
        salario: Double,
        setor: String,
        cargoType: String,
        crm: String? = null,
        especialidade: String? = null,
        coren: String? = null,
        turno: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.insertStaff(
                StaffEntity(
                    nome = nome,
                    cpf = cpf,
                    telefone = telefone,
                    dataNascimento = dataNascimento,
                    matricula = matricula.uppercase(),
                    salario = salario,
                    setor = setor,
                    cargoType = cargoType,
                    crm = if (cargoType == "MEDICO") crm else null,
                    especialidade = if (cargoType == "MEDICO") especialidade else null,
                    coren = if (cargoType == "ENFERMEIRO") coren else null,
                    turno = if (cargoType != "MEDICO") turno else null
                )
            )
            onSuccess()
        }
    }

    fun registerTriage(
        pacienteId: Int,
        enfermeiroId: Int,
        dataHora: String,
        pressaoSistolica: Double,
        pressaoDiastolica: Double,
        temperatura: Double,
        peso: Double,
        altura: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val level = ManchesterTriage.classificarRisco(
                pressaoSistolica,
                pressaoDiastolica,
                temperatura,
                peso,
                altura
            )
            
            repository.insertTriage(
                TriageEntity(
                    pacienteId = pacienteId,
                    enfermeiroId = enfermeiroId,
                    dataHora = dataHora,
                    pressaoSistolica = pressaoSistolica,
                    pressaoDiastolica = pressaoDiastolica,
                    temperatura = temperatura,
                    peso = peso,
                    altura = altura,
                    classificacaoRisco = level.name
                )
            )
            onSuccess()
        }
    }

    fun registerConsultation(
        pacienteId: Int,
        medicoId: Int,
        dataHora: String,
        diagnostico: String,
        prescricao: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.insertConsultation(
                ConsultationEntity(
                    pacienteId = pacienteId,
                    medicoId = medicoId,
                    dataHora = dataHora,
                    diagnostico = diagnostico,
                    prescricao = prescricao
                )
            )
            onSuccess()
        }
    }

    // --- AI Operations using Gemini ---

    fun generateClinicalSuggestion(
        sintomas: String,
        triage: TriageWithDetails
    ) {
        viewModelScope.launch {
            _loadingSuggestion.value = true
            _clinicalSuggestion.value = ""
            
            // Get mini history formatting for prompt
            val patientHist = selectedPatientTriages.value
                .filter { it.triageId != triage.triageId }
                .take(3)
                .joinToString("\n") { t ->
                    "- ${t.dataHora}: PA ${t.pressaoSistolica.toInt()}/${t.pressaoDiastolica.toInt()} mmHg, Temp ${t.temperatura}°C, Risco: ${t.classificacaoRisco}"
                }
                .ifEmpty { "Sem outras triagens recentes." }

            val result = GeminiClient.getClinicalSuggestion(
                sintomas = sintomas,
                pressaoSistolica = triage.pressaoSistolica,
                pressaoDiastolica = triage.pressaoDiastolica,
                temperatura = triage.temperatura,
                imc = triage.calcularIMC(),
                riscoManchester = triage.classificacaoRisco,
                historicoTriagens = patientHist
            )
            _clinicalSuggestion.value = result
            _loadingSuggestion.value = false
        }
    }

    fun clearClinicalSuggestion() {
        _clinicalSuggestion.value = ""
    }

    fun generatePatientSummary(
        patient: PatientEntity,
        triages: List<TriageWithDetails>,
        consultas: List<ConsultationWithDetails>
    ) {
        viewModelScope.launch {
            _loadingSummary.value = true
            _patientSummary.value = ""
            
            val result = GeminiClient.getPatientSummary(
                nomePaciente = patient.nome,
                convenio = patient.convenio,
                prontuario = patient.numeroProntuario,
                dataNascimento = patient.dataNascimento,
                triagens = triages,
                consultas = consultas
            )
            _patientSummary.value = result
            _loadingSummary.value = false
        }
    }
}
