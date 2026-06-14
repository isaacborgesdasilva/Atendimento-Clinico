package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Wrapper class for complete triage info including patient and nurse names
data class TriageWithDetails(
    val triageId: Int,
    val pacienteId: Int,
    val pacienteNome: String,
    val pacienteProntuario: String,
    val enfermeiroId: Int,
    val enfermeiroNome: String,
    val coren: String?,
    val dataHora: String,
    val pressaoSistolica: Double,
    val pressaoDiastolica: Double,
    val temperatura: Double,
    val peso: Double,
    val altura: Double,
    val classificacaoRisco: String
) {
    fun calcularIMC(): Double {
        if (altura <= 0) return 0.0
        val imc = peso / (altura * altura)
        return Math.round(imc * 100.0) / 100.0
    }
}

// Wrapper class for complete consultation info including patient and doctor names
data class ConsultationWithDetails(
    val consultationId: Int,
    val pacienteId: Int,
    val pacienteNome: String,
    val pacienteProntuario: String,
    val medicoId: Int,
    val medicoNome: String,
    val crm: String?,
    val especialidade: String?,
    val dataHora: String,
    val diagnostico: String,
    val prescricao: String
)

@Dao
interface ClinicDao {

    // Patients
    @Query("SELECT * FROM patients ORDER BY nome ASC")
    fun getAllPatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    suspend fun getPatientById(id: Int): PatientEntity?

    @Query("SELECT * FROM patients WHERE cpf = :cpf LIMIT 1")
    suspend fun getPatientByCpf(cpf: String): PatientEntity?

    @Query("SELECT * FROM patients WHERE cpf = :cpf LIMIT 1")
    fun getPatientByCpfFlow(cpf: String): Flow<PatientEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity): Long

    // Staff / Employees
    @Query("SELECT * FROM staff ORDER BY nome ASC")
    fun getAllStaff(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM staff WHERE id = :id LIMIT 1")
    suspend fun getStaffById(id: Int): StaffEntity?

    @Query("SELECT * FROM staff WHERE matricula = :matricula LIMIT 1")
    suspend fun getStaffByMatricula(matricula: String): StaffEntity?

    @Query("SELECT * FROM staff WHERE cargoType = :cargoType ORDER BY nome ASC")
    suspend fun getStaffByCargoType(cargoType: String): List<StaffEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: StaffEntity): Long

    // Triages
    @Query("""
        SELECT 
            t.id as triageId,
            t.pacienteId as pacienteId,
            p.nome as pacienteNome,
            p.numeroProntuario as pacienteProntuario,
            t.enfermeiroId as enfermeiroId,
            s.nome as enfermeiroNome,
            s.coren as coren,
            t.dataHora as dataHora,
            t.pressaoSistolica as pressaoSistolica,
            t.pressaoDiastolica as pressaoDiastolica,
            t.temperatura as temperatura,
            t.peso as peso,
            t.altura as altura,
            t.classificacaoRisco as classificacaoRisco
        FROM triagens t
        INNER JOIN patients p ON t.pacienteId = p.id
        INNER JOIN staff s ON t.enfermeiroId = s.id
        ORDER BY t.id DESC
    """)
    fun getAllTriages(): Flow<List<TriageWithDetails>>

    @Query("""
        SELECT 
            t.id as triageId,
            t.pacienteId as pacienteId,
            p.nome as pacienteNome,
            p.numeroProntuario as pacienteProntuario,
            t.enfermeiroId as enfermeiroId,
            s.nome as enfermeiroNome,
            s.coren as coren,
            t.dataHora as dataHora,
            t.pressaoSistolica as pressaoSistolica,
            t.pressaoDiastolica as pressaoDiastolica,
            t.temperatura as temperatura,
            t.peso as peso,
            t.altura as altura,
            t.classificacaoRisco as classificacaoRisco
        FROM triagens t
        INNER JOIN patients p ON t.pacienteId = p.id
        INNER JOIN staff s ON t.enfermeiroId = s.id
        WHERE t.pacienteId = :patientId
        ORDER BY t.id DESC
    """)
    fun getTriagesForPatient(patientId: Int): Flow<List<TriageWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTriage(triage: TriageEntity): Long

    // Consultations
    @Query("""
        SELECT 
            c.id as consultationId,
            c.pacienteId as pacienteId,
            p.nome as pacienteNome,
            p.numeroProntuario as pacienteProntuario,
            c.medicoId as medicoId,
            s.nome as medicoNome,
            s.crm as crm,
            s.especialidade as especialidade,
            c.dataHora as dataHora,
            c.diagnostico as diagnostico,
            c.prescricao as prescricao
        FROM consultas c
        INNER JOIN patients p ON c.pacienteId = p.id
        INNER JOIN staff s ON c.medicoId = s.id
        ORDER BY c.id DESC
    """)
    fun getAllConsultations(): Flow<List<ConsultationWithDetails>>

    @Query("""
        SELECT 
            c.id as consultationId,
            c.pacienteId as pacienteId,
            p.nome as pacienteNome,
            p.numeroProntuario as pacienteProntuario,
            c.medicoId as medicoId,
            s.nome as medicoNome,
            s.crm as crm,
            s.especialidade as especialidade,
            c.dataHora as dataHora,
            c.diagnostico as diagnostico,
            c.prescricao as prescricao
        FROM consultas c
        INNER JOIN patients p ON c.pacienteId = p.id
        INNER JOIN staff s ON c.medicoId = s.id
        WHERE c.pacienteId = :patientId
        ORDER BY c.id DESC
    """)
    fun getConsultationsForPatient(patientId: Int): Flow<List<ConsultationWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: ConsultationEntity): Long
}
