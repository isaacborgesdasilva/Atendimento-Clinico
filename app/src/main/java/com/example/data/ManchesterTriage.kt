package com.example.data

import androidx.compose.ui.graphics.Color

object ManchesterTriage {
    enum class RiskLevel(
        val label: String,
        val description: String,
        val waitTimeText: String,
        val color: Color,
        val textColor: Color = Color.White
    ) {
        VERMELHO(
            label = "VERMELHO",
            description = "Emergência (Atendimento imediato)",
            waitTimeText = "Imediato",
            color = Color(0xFFD32F2F) // Red M3
        ),
        LARANJA(
            label = "LARANJA",
            description = "Muito Urgente",
            waitTimeText = "Até 10 minutos",
            color = Color(0xFFF57C00) // Orange M3
        ),
        AMARELO(
            label = "AMARELO",
            description = "Urgente",
            waitTimeText = "Até 30 minutos",
            color = Color(0xFFFBC02D), // Yellow M3
            textColor = Color.Black
        ),
        VERDE(
            label = "VERDE",
            description = "Pouco Urgente",
            waitTimeText = "Até 60 minutos",
            color = Color(0xFF388E3C) // Green M3
        ),
        AZUL(
            label = "AZUL",
            description = "Não Urgente",
            waitTimeText = "Até 120 minutos",
            color = Color(0xFF1976D2) // Blue M3
        )
    }

    fun classificarRisco(
        pressaoSistolica: Double,
        pressaoDiastolica: Double,
        temperatura: Double,
        peso: Double,
        altura: Double
    ): RiskLevel {
        val temperaturaAlta = temperatura >= 39.0
        val temperaturaMuiAlta = temperatura >= 40.5
        val hipertensao = pressaoSistolica >= 180 || pressaoDiastolica >= 120
        val hipotensao = pressaoSistolica < 90
        val imc = if (altura > 0) peso / (altura * altura) else 22.0

        return when {
            temperaturaMuiAlta || hipertensao || hipotensao -> RiskLevel.VERMELHO
            temperaturaAlta && (pressaoSistolica >= 160 || pressaoDiastolica >= 100) -> RiskLevel.LARANJA
            temperaturaAlta || pressaoSistolica >= 140 -> RiskLevel.AMARELO
            imc < 18.5 || imc > 30.0 -> RiskLevel.VERDE
            else -> RiskLevel.AZUL
        }
    }
    
    fun parseFromLabel(label: String): RiskLevel {
        val uppercaseLabel = label.uppercase()
        return RiskLevel.entries.firstOrNull { uppercaseLabel.contains(it.name) } ?: RiskLevel.AZUL
    }
}
