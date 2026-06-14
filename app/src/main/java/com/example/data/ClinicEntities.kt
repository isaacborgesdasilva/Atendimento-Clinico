package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "patients",
    indices = [Index(value = ["cpf"], unique = true)]
)
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val cpf: String,
    val telefone: String,
    val dataNascimento: String,
    val numeroProntuario: String,
    val convenio: String
)

@Entity(
    tableName = "staff",
    indices = [Index(value = ["cpf"], unique = true), Index(value = ["matricula"], unique = true)]
)
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val cpf: String,
    val telefone: String,
    val dataNascimento: String,
    val matricula: String,
    val salario: Double,
    val setor: String,
    val cargoType: String, // "RECEPCIONISTA", "ENFERMEIRO", "MEDICO"
    val crm: String? = null,           // for MEDICO
    val especialidade: String? = null, // for MEDICO
    val coren: String? = null,         // for ENFERMEIRO
    val turno: String? = null          // for RECEPCIONISTA or ENFERMEIRO
)

@Entity(
    tableName = "triagens",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["pacienteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StaffEntity::class,
            parentColumns = ["id"],
            childColumns = ["enfermeiroId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["pacienteId"]), Index(value = ["enfermeiroId"])]
)
data class TriageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pacienteId: Int,
    val enfermeiroId: Int,
    val dataHora: String,
    val pressaoSistolica: Double,
    val pressaoDiastolica: Double,
    val temperatura: Double,
    val peso: Double,
    val altura: Double,
    val classificacaoRisco: String // calculated using Manchester protocol
) {
    fun calcularIMC(): Double {
        if (altura <= 0) return 0.0
        val imc = peso / (altura * altura)
        return Math.round(imc * 100.0) / 100.0
    }
}

@Entity(
    tableName = "consultas",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["pacienteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StaffEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicoId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["pacienteId"]), Index(value = ["medicoId"])]
)
data class ConsultationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pacienteId: Int,
    val medicoId: Int,
    val dataHora: String,
    val diagnostico: String,
    val prescricao: String
)
