package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClinicRepository(private val dao: ClinicDao) {

    val patients: Flow<List<PatientEntity>> = dao.getAllPatients()
    val staffList: Flow<List<StaffEntity>> = dao.getAllStaff()
    val triages: Flow<List<TriageWithDetails>> = dao.getAllTriages()
    val consultations: Flow<List<ConsultationWithDetails>> = dao.getAllConsultations()

    fun getPatientByCpfFlow(cpf: String): Flow<PatientEntity?> = dao.getPatientByCpfFlow(cpf)
    
    suspend fun getPatientById(id: Int): PatientEntity? = withContext(Dispatchers.IO) {
        dao.getPatientById(id)
    }

    suspend fun getPatientByCpf(cpf: String): PatientEntity? = withContext(Dispatchers.IO) {
        dao.getPatientByCpf(cpf)
    }

    fun getTriagesForPatient(patientId: Int): Flow<List<TriageWithDetails>> =
        dao.getTriagesForPatient(patientId)

    fun getConsultationsForPatient(patientId: Int): Flow<List<ConsultationWithDetails>> =
        dao.getConsultationsForPatient(patientId)

    suspend fun insertPatient(patient: PatientEntity): Long = withContext(Dispatchers.IO) {
        dao.insertPatient(patient)
    }

    suspend fun insertStaff(staff: StaffEntity): Long = withContext(Dispatchers.IO) {
        dao.insertStaff(staff)
    }

    suspend fun insertTriage(triage: TriageEntity): Long = withContext(Dispatchers.IO) {
        dao.insertTriage(triage)
    }

    suspend fun insertConsultation(consultation: ConsultationEntity): Long = withContext(Dispatchers.IO) {
        dao.insertConsultation(consultation)
    }

    suspend fun getStaffById(id: Int): StaffEntity? = withContext(Dispatchers.IO) {
        dao.getStaffById(id)
    }

    suspend fun getStaffByMatricula(matricula: String): StaffEntity? = withContext(Dispatchers.IO) {
        dao.getStaffByMatricula(matricula)
    }

    suspend fun getStaffByCargo(cargoType: String): List<StaffEntity> = withContext(Dispatchers.IO) {
        dao.getStaffByCargoType(cargoType)
    }

    // Checking and seeding if database is empty on app startup
    suspend fun checkForSeedData() = withContext(Dispatchers.IO) {
        val existingStaffList = dao.getAllStaff().firstOrNull() ?: emptyList()
        val existingPatients = dao.getAllPatients().firstOrNull() ?: emptyList()
        
        if (existingStaffList.isEmpty() && existingPatients.isEmpty()) {
            // Seed staff members
            val recepId = dao.insertStaff(
                StaffEntity(
                    nome = "Ana Lima",
                    cpf = "111.222.333-44",
                    telefone = "(84) 99001-0001",
                    dataNascimento = "15/03/1990",
                    matricula = "REC-001",
                    salario = 2500.0,
                    setor = "Recepção",
                    cargoType = "RECEPCIONISTA",
                    turno = "Manhã"
                )
            )

            val enfId = dao.insertStaff(
                StaffEntity(
                    nome = "Carlos Souza",
                    cpf = "222.333.444-55",
                    telefone = "(84) 99001-0002",
                    dataNascimento = "20/07/1988",
                    matricula = "ENF-001",
                    salario = 4200.0,
                    setor = "Triagem",
                    cargoType = "ENFERMEIRO",
                    coren = "COREN-RN 123456",
                    turno = "Manhã"
                )
            )

            val med1Id = dao.insertStaff(
                StaffEntity(
                    nome = "Dra. Beatriz Nunes",
                    cpf = "333.444.555-66",
                    telefone = "(84) 99001-0003",
                    dataNascimento = "05/11/1980",
                    matricula = "MED-001",
                    salario = 12000.0,
                    setor = "Clínica Geral",
                    cargoType = "MEDICO",
                    crm = "CRM-RN 54321",
                    especialidade = "Clínica Geral"
                )
            )

            val med2Id = dao.insertStaff(
                StaffEntity(
                    nome = "Dr. Fernando Costa",
                    cpf = "444.555.666-77",
                    telefone = "(84) 99001-0004",
                    dataNascimento = "12/01/1975",
                    matricula = "MED-002",
                    salario = 15000.0,
                    setor = "Cardiologia",
                    cargoType = "MEDICO",
                    crm = "CRM-RN 98765",
                    especialidade = "Cardiologia"
                )
            )

            // Seed patients
            val p1Id = dao.insertPatient(
                PatientEntity(
                    nome = "João Pedro Alves",
                    cpf = "555.666.777-88",
                    telefone = "(84) 98800-1111",
                    dataNascimento = "30/04/1965",
                    numeroProntuario = "PRONT-0001",
                    convenio = "Unimed"
                )
            ).toInt()

            val p2Id = dao.insertPatient(
                PatientEntity(
                    nome = "Maria das Graças",
                    cpf = "666.777.888-99",
                    telefone = "(84) 98800-2222",
                    dataNascimento = "14/09/1978",
                    numeroProntuario = "PRONT-0002",
                    convenio = "Particular"
                )
            ).toInt()

            val p3Id = dao.insertPatient(
                PatientEntity(
                    nome = "Lucas Ferreira",
                    cpf = "777.888.999-00",
                    telefone = "(84) 98800-3333",
                    dataNascimento = "22/02/1995",
                    numeroProntuario = "PRONT-0003",
                    convenio = "Unimed"
                )
            ).toInt()

            // Seed Triages and Consultations corresponding to the demo script
            dao.insertTriage(
                TriageEntity(
                    pacienteId = p1Id,
                    enfermeiroId = enfId.toInt(),
                    dataHora = "04/06/2026 08:15",
                    pressaoSistolica = 175.0,
                    pressaoDiastolica = 105.0,
                    temperatura = 39.8,
                    peso = 82.0,
                    altura = 1.72,
                    classificacaoRisco = "LARANJA"
                )
            )

            dao.insertConsultation(
                ConsultationEntity(
                    pacienteId = p1Id,
                    medicoId = med1Id.toInt(),
                    dataHora = "04/06/2026 09:00",
                    diagnostico = "Hipertensão arterial sistêmica + síndrome gripal",
                    prescricao = "Losartana 50mg 1x/dia. Dipirona 500mg se febre. Repouso 3 dias."
                )
            )

            dao.insertTriage(
                TriageEntity(
                    pacienteId = p2Id,
                    enfermeiroId = enfId.toInt(),
                    dataHora = "04/06/2026 08:30",
                    pressaoSistolica = 120.0,
                    pressaoDiastolica = 80.0,
                    temperatura = 36.6,
                    peso = 65.0,
                    altura = 1.65,
                    classificacaoRisco = "AZUL"
                )
            )

            dao.insertConsultation(
                ConsultationEntity(
                    pacienteId = p2Id,
                    medicoId = med1Id.toInt(),
                    dataHora = "04/06/2026 09:30",
                    diagnostico = "Check-up de rotina. Paciente sem queixas.",
                    prescricao = "Manter hábitos saudáveis. Retorno em 6 meses."
                )
            )

            dao.insertTriage(
                TriageEntity(
                    pacienteId = p3Id,
                    enfermeiroId = enfId.toInt(),
                    dataHora = "04/06/2026 08:45",
                    pressaoSistolica = 138.0,
                    pressaoDiastolica = 88.0,
                    temperatura = 39.2,
                    peso = 70.0,
                    altura = 1.78,
                    classificacaoRisco = "AMARELO"
                )
            )

            dao.insertConsultation(
                ConsultationEntity(
                    pacienteId = p3Id,
                    medicoId = med2Id.toInt(),
                    dataHora = "04/06/2026 10:00",
                    diagnostico = "Taquicardia paroxística supraventricular",
                    prescricao = "Encaminhar para ECG. Atenolol 25mg 1x/dia. Retorno em 15 dias."
                )
            )
        }
    }
}
