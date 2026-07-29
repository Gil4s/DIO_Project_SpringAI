# DIO Spring AI - API de Orçamento Inteligente (Budgeting API)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.0--M4-blue.svg)](https://spring.io/projects/spring-ai)
[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Projeto desenvolvido como desafio final do módulo Spring AI da trilha de Spring Boot da Digital Innovation One (DIO).

---

## Sobre o Projeto

A API de Orçamento Inteligente é uma aplicação Java desenvolvida com Spring Boot e Spring AI que permite a gestão de transações financeiras utilizando comandos de voz e requisições REST.

A API realiza o seguinte fluxo de processamento de áudio:
1. Recebe áudios enviados pelo cliente (.m4a, .mp3, .wav);
2. Transcreve o áudio para texto em português utilizando o modelo OpenAI Whisper-1;
3. Interpreta a intenção do usuário utilizando o modelo GPT-4o-mini;
4. Executa ações reais na aplicação via Tool Calling (registrar transação, listar por categoria, gerar resumo financeiro);
5. Persiste os dados em banco MySQL respeitando a arquitetura de domínio;
6. Gera uma resposta em voz (áudio MP3) para o usuário através do modelo OpenAI Text-to-Speech (TTS).

---

## Arquitetura e Organização do Código

O projeto segue os princípios de Domain-Driven Design (DDD) e Clean Architecture, dividindo responsabilidades estritamente em camadas:

```
src/main/java/dio/budgeting/
├── domain/                          # Regras de Negócio e Contratos
│   ├── Transaction.java             # Entidade de domínio com validações estritas
│   ├── TransactionId.java           # Strong-typed Identifier (UUID)
│   ├── Category.java                # Enum com 10 categorias financeiras
│   ├── TransactionRepository.java   # Contrato de repositório
│   └── InvalidTransactionException.java # Exceção de domínio
│
├── application/                     # Casos de Uso (Use Cases & AI Tools)
│   ├── PersistTransactionUseCase.java         # Tool: persist-transaction
│   ├── ListTransactionsByCategoryUseCase.java # Tool: list-transactions-by-category
│   ├── GetFinancialSummaryUseCase.java        # Tool: get-financial-summary
│   ├── input/
│   │   └── PersistTransactionInput.java
│   └── output/
│       ├── TransactionOutput.java
│       └── FinancialSummaryOutput.java
│
└── infrastructure/                  # Adaptadores de Entrada/Saída
    ├── http/                        # Controllers HTTP & DTOs
    │   ├── TransactionController.java
    │   ├── GlobalExceptionHandler.java  # Tratamento global de exceções
    │   ├── request/TransactionRequest.java
    │   └── response/
    │       ├── TransactionResponse.java
    │       ├── SummaryResponse.java
    │       └── ErrorResponse.java
    └── persistence/                 # Persistência JPA / MySQL
        ├── entity/TransactionEntity.java
        └── repository/
            ├── TransactionEntityRepository.java
            └── JpaTransactionRepository.java
```

---

## Evoluções Implementadas

Partindo do projeto base disponibilizado nas aulas, foram implementadas 4 grandes melhorias:

### 1. Expansão do Leque de Categorias (de 3 para 10)
No projeto base existiam apenas 3 categorias (GROCERIES, PHARMA, AUTO). Foram adicionadas novas categorias cobrindo as principais áreas de orçamento pessoal:
- FOOD (Restaurantes, delivery)
- ENTERTAINMENT (Lazer, cinema, streaming)
- EDUCATION (Cursos, livros, escola)
- HEALTH (Consultas, exames, convênio)
- TRANSPORT (Uber, táxi, transporte público)
- HOUSING (Aluguel, contas da casa)
- OTHER (Gastos gerais)

### 2. Validações de Domínio e Tratamento Global de Erros
- Validações estritas na entidade Transaction:
  - Descrição não pode ser nula nem vazia.
  - Valor deve ser estritamente maior que zero (amount > 0).
  - Limite máximo de segurança por transação (R$ 10.000,00).
- Auditabilidade: Adicionado campo createdAt com timestamp da transação.
- GlobalExceptionHandler: Captura exceções de domínio e argumentos inválidos, retornando respostas HTTP padronizadas com status 400 Bad Request e corpo ErrorResponse.

### 3. Novos Endpoints REST
- GET /transactions: Retorna o histórico de todas as transações registradas.
- GET /transactions/summary: Retorna o balanço completo agrupado por categoria e o total geral gasto.

### 4. Nova Tool Calling de IA (get-financial-summary)
Foi criada a ferramenta @Tool(name = "get-financial-summary") que permite à IA calcular o resumo financeiro dinamicamente quando o usuário pergunta por voz ou texto: "Quanto eu já gastei no total?" ou "Qual é o meu balanço de gastos?".

---

## Tecnologias Utilizadas

- Java 25: Recursos modernos da linguagem (Records, Pattern Matching, Sealed Types).
- Spring Boot 4.0.5: Framework base para API REST e injeção de dependências.
- Spring AI 2.0.0-M4: Abstração para modelos LLM, Speech-to-Text, Text-to-Speech e Tool Calling declarativo via @Tool.
- OpenAI APIs:
  - gpt-4o-mini: Processamento de linguagem natural e orquestração de Tools.
  - whisper-1: Transcrição precisa de voz em português brasileiro.
  - gpt-4o-mini-tts / nova: Síntese de voz em áudio MP3.
- Spring Data JPA & Hibernate: ORM para mapeamento objeto-relacional.
- MySQL 9.6: Banco de dados relacional (via Docker Compose).
- JUnit 5 & AssertJ & Mockito: Suíte de testes unitários e de integração.

---

## Como Executar a Aplicação

### Pré-requisitos
- JDK 25 instalado
- Docker e Docker Compose ativados
- Chave de API da OpenAI (OPENAI_API_KEY)

### Passo 1: Configurar a chave da API OpenAI
No terminal (Linux/macOS):
```bash
export OPENAI_API_KEY="sk-proj-sua-chave-aqui"
```
No PowerShell (Windows):
```powershell
$env:OPENAI_API_KEY="sk-proj-sua-chave-aqui"
```

### Passo 2: Subir o Banco de Dados (MySQL)
```bash
docker compose up -d
```

### Passo 3: Executar a Aplicação
```bash
./gradlew bootRun
```
A API estará acessível em http://localhost:8080.

---

## Como Testar o Fluxo Principal

### 1. Criar Transação via REST (POST /transactions)
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Almoço no restaurante",
    "category": "FOOD",
    "amount": 4500
  }'
```
Obs: O valor (amount) deve ser enviado em centavos (4500 = R$ 45,00).

### 2. Consultar Resumo Financeiro (GET /transactions/summary)
```bash
curl -X GET http://localhost:8080/transactions/summary
```
Exemplo de Resposta:
```json
{
  "totalByCategory": {
    "FOOD": 45.0,
    "GROCERIES": 120.5
  },
  "grandTotal": 165.5,
  "totalTransactions": 2
}
```

### 3. Testar Validação de Erro (POST /transactions com valor zerado)
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Teste inválido",
    "category": "OTHER",
    "amount": 0
  }'
```
Resposta (HTTP 400):
```json
{
  "error": "BAD_REQUEST",
  "message": "O valor da transação deve ser maior que zero.",
  "status": 400,
  "timestamp": "2026-07-28T22:20:00"
}
```

### 4. Processar Comando de Voz com IA (POST /transactions/ai)
Envie um arquivo de áudio (.m4a, .mp3) dizendo por exemplo: "Gastei 80 reais no mercado hoje".

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@caminho/para/seu_audio.mp3" \
  --output resposta_assistent.mp3
```
A API irá:
1. Transcrever a fala;
2. Chamar a tool persist-transaction cadastrando R$ 80,00 na categoria GROCERIES;
3. Retornar um arquivo de áudio resposta_assistent.mp3 confirmando a transação gravada.

### 5. Executar os Testes Automáticos
```bash
./gradlew test
```

---

## Aprendizados Durante o Desafio

- Integração Spring AI + DDD: Aprendi a conectar modelos de IA com aplicações Java corporativas sem violar as camadas de domínio. A IA atua como uma interface de entrada (assim como os controllers REST), chamando os Use Cases já existentes através de @Tool.
- Tool Calling (Function Calling): Compreendi como os LLMs conseguem tomar decisões estruturadas e executar código real determinístico no backend.
- Processamento Multimodal: Experiência prática unindo transcrição de voz (Whisper), raciocínio textual (GPT-4o-mini) e síntese de voz (TTS) em um único fluxo reativo de API.
- Desenvolvimento Orientado a Domínio: A importância de manter validações no núcleo da aplicação (nas entidades do Domain Layer) para garantir a consistência dos dados independente de quem chama o sistema (seja um usuário via REST ou um modelo de IA).

---

## Autor

Desenvolvido por Guilherme para o desafio de projeto Spring AI na Digital Innovation One (DIO).

- Repositório da Trilha DIO: [dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track)
- Projeto Base: 05-spring-ai por Expert Poiani.
