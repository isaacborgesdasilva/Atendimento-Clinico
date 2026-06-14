package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GeminiRequest(
    val contents: List<Content>
) {
    data class Content(
        val parts: List<Part>
    )
    data class Part(
        val text: String
    )
}

data class GeminiResponse(
    val candidates: List<Candidate>?
) {
    data class Candidate(
        val content: Content?
    )
    data class Content(
        val parts: List<Part>?
    )
    data class Part(
        val text: String?
    )

    fun getResultText(): String? {
        return candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
    }
}

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    suspend fun getClinicalSuggestion(
        sintomas: String,
        pressaoSistolica: Double,
        pressaoDiastolica: Double,
        temperatura: Double,
        imc: Double,
        riscoManchester: String,
        historicoTriagens: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Chave de API do Gemini não configurada (insira no painel de Secrets)."
        }

        val prompt = """
            Você é um assistente médico especialista de suporte à decisão clínica.
            Analise os dados de triagem do paciente abaixo para fornecer uma hipótese diagnóstica, conduta recomendada e avisos clínicos essenciais em português.
            
            DADOS DE TRIAGEM ATUAL:
            - Sintomas relatados: $sintomas
            - Sinais Vitais:
                * Pressão Arterial: ${pressaoSistolica.toInt()}/${pressaoDiastolica.toInt()} mmHg
                * Temperatura: $temperatura °C
                * IMC: $imc
            - Classificação de Risco (Manchester): $riscoManchester
            
            HISTÓRICO RECENTE:
            $historicoTriagens Exiba breve histórico de triagens do paciente se houver.
            
            REQUISITOS DE SAÍDA:
            Forneça a saída estruturada nas seguintes seções:
            1. **Hipótese Diagnóstica Primária e Diferenciais** (baseado estritamente na Escala de Manchester e nos sinais anotados)
            2. **Conduta Clínica Proposta** (estabilização, exames recomendados, isolamento se contagioso, etc.)
            3. **Prescrição Sugerida (Rascunho)** (sugira medicamentos e posologia habitual apenas para auxílio, enfatizando a necessidade de validação pelo médico)
            4. **Alerta de Sinais de Alarme** (situações que exigiriam encaminhamento imediato para emergência)
            
            ADVERTÊNCIA: Adicione no início que esta é uma hipótese gerada por inteligência artificial e deve ser validada por um profissional de saúde habilitado. Use formatação limpa em markdown para fácil leitura.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiRequest.Content(
                    parts = listOf(
                        GeminiRequest.Part(text = prompt)
                    )
                )
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.getResultText() ?: "Não foi possível obter resposta da Inteligência Artificial."
        } catch (e: Exception) {
            "Erro ao consultar o assistente Gemini: ${e.localizedMessage ?: e.message}"
        }
    }

    suspend fun getPatientSummary(
        nomePaciente: String,
        convenio: String,
        prontuario: String,
        dataNascimento: String,
        triagens: List<TriageWithDetails>,
        consultas: List<ConsultationWithDetails>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Chave de API do Gemini não configurada."
        }

        val triagensStr = triagens.joinToString("\n") { t ->
            "- ${t.dataHora}: PA ${t.pressaoSistolica.toInt()}/${t.pressaoDiastolica.toInt()}, Temp ${t.temperatura}°C, Risco: ${t.classificacaoRisco} (Enf. ${t.enfermeiroNome})"
        }

        val consultasStr = consultas.joinToString("\n") { c ->
            "- ${c.dataHora}: Diagnóstico: ${c.diagnostico} | Prescrição: ${c.prescricao} (Dr. ${c.medicoNome})"
        }

        val prompt = """
            Você é um médico de família analisando o prontuário de um paciente. 
            Escreva um resumo executivo clínico em português (máximo de 3 parágrafos) do paciente abaixo para ajudar a equipe a ter um panorama rápido antes do atendimento.
            
            DADOS DO PACIENTE:
            - Nome: $nomePaciente
            - Prontuário: $prontuario
            - Convênio: $convenio
            - Data de Nascimento: $dataNascimento
            
            TRIAGENS HISTÓRICAS:
            $triagensStr
            
            CONSULTAS HISTÓRICAS:
            $consultasStr
            
            Escreva de forma objetiva, clínica e empática sob a perspectiva de um prontuário eletrônico. Saliente tendências de saúde (ex: se o paciente apresenta quadro de hipertensão recorrente ou sintomas sazonais) e recomendações de acompanhamento preventivo.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiRequest.Content(
                    parts = listOf(
                        GeminiRequest.Part(text = prompt)
                    )
                )
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.getResultText() ?: "Sem resumo disponível."
        } catch (e: Exception) {
            "Erro ao gerar resumo clínico: ${e.localizedMessage ?: e.message}"
        }
    }
}
