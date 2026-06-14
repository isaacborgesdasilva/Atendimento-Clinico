<div align="center">

---

## 📋 Sobre o Projeto

Este projeto foi gerado pelo **Google AI Studio** e roda nativamente em dispositivos Android. Ele integra a API Gemini para oferecer funcionalidades de inteligência artificial diretamente no celular.

> 🔗 Visualize o app original no AI Studio: [Abrir no AI Studio](https://ai.studio/apps/a4fd3f6c-4789-4eba-b12e-041b523e82aa)

---

## ✨ Funcionalidades

- 🤖 Alimentado pela API Gemini do Google
- 📱 Experiência nativa no Android
- ⚡ Respostas de IA em tempo real
- 🔐 Gerenciamento seguro de chave de API via variáveis de ambiente

---

## 🛠️ Tecnologias Utilizadas

| Ferramenta | Finalidade |
|---|---|
| Android Studio | IDE e Ambiente de Build |
| Kotlin | Linguagem Principal |
| Gemini API | Backend de IA / LLM |
| Gradle (KTS) | Sistema de Build |

---

## ✅ Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- [Android Studio](https://developer.android.com/studio) (versão estável mais recente recomendada)
- Uma **chave de API do Gemini** válida — obtenha em [Google AI Studio](https://ai.google.dev)
- Android SDK configurado (API nível 24+ recomendado)
- Um emulador Android ou dispositivo físico para testes

---

## 🚀 Como Executar

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/nome-do-repositorio.git
cd nome-do-repositorio
```

### 2. Abra no Android Studio

- Inicie o **Android Studio**
- Selecione **Arquivo → Abrir** e escolha a pasta do projeto
- Aguarde o Android Studio sincronizar e resolver as dependências automaticamente

### 3. Configure sua chave de API

Crie um arquivo `.env` na raiz do projeto e adicione sua chave da API Gemini:

```env
GEMINI_API_KEY=sua_chave_aqui
```

> 📄 Consulte o arquivo `.env.example` como referência.

### 4. Corrija a configuração de assinatura

Abra o arquivo `app/build.gradle.kts` e **remova** a seguinte linha:

```kotlin
signingConfig = signingConfigs.getByName("debugConfig")
```

### 5. Execute o app

- Selecione seu dispositivo de destino (emulador ou físico)
- Clique em **Executar ▶** ou pressione `Shift + F10`

---

## 🔑 Variáveis de Ambiente

| Variável | Descrição | Obrigatório |
|---|---|---|
| `GEMINI_API_KEY` | Sua chave de API do Google Gemini | ✅ Sim |

---

## 📁 Estrutura do Projeto

```
📦 raiz-do-projeto/
 ┣ 📂 app/
 ┃ ┣ 📂 src/
 ┃ ┃ ┣ 📂 main/
 ┃ ┃ ┃ ┣ 📂 java/        # Arquivos Kotlin
 ┃ ┃ ┃ ┣ 📂 res/         # Layouts, imagens, strings
 ┃ ┃ ┃ ┗ 📄 AndroidManifest.xml
 ┃ ┗ 📄 build.gradle.kts
 ┣ 📄 .env                # Chave de API (não commitar)
 ┣ 📄 .env.example        # Modelo da chave de API
 ┗ 📄 README.md
```

---

## ⚠️ Avisos Importantes

- **Nunca faça commit** do arquivo `.env` nem exponha sua `GEMINI_API_KEY` em repositórios públicos. Adicione `.env` ao seu `.gitignore`.
- A linha `signingConfig = signingConfigs.getByName("debugConfig")` deve ser removida antes de rodar localmente, pois faz referência a uma configuração de assinatura disponível apenas no ambiente do AI Studio.

---

## 🤝 Como Contribuir

Contribuições são bem-vindas! Sinta-se à vontade para abrir issues ou enviar pull requests.

1. Faça um fork do repositório
2. Crie uma branch para sua feature: `git checkout -b feature/minha-feature`
3. Faça o commit das alterações: `git commit -m 'Adiciona minha feature'`
4. Envie para a branch: `git push origin feature/minha-feature`
5. Abra um Pull Request

---

## 📄 Licença

Este projeto está licenciado sob a [Licença MIT](LICENSE).

---

<div align="center">
  Feito com ❤️ usando <a href="https://ai.google.dev">Google AI Studio</a> e <a href="https://ai.google.dev/gemini-api">Gemini API</a>
</div>
