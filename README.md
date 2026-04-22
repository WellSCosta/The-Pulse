# ⚡ The Pulse - Event-Driven Notification System

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/apache_kafka-%23231F20.svg?style=for-the-badge&logo=apache-kafka&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/postgresql-%23316192.svg?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/docker-%230db7ed.svg?style=for-the-badge&logo=docker&logoColor=white)

**The Pulse** é um sistema de notificações distribuído construído com base na **Arquitetura Orientada a Eventos (EDA)**. Projetado para suportar alta volumetria e garantir a entrega de mensagens utilizando filas de processamento assíncrono.

## 🚀 Principais Features
- **Processamento Assíncrono:** Produtor e Consumidor completamente desacoplados através do **Apache Kafka**.
- **Resiliência e Tolerância a Falhas:** Configuração avançada de retentativas com *Exponential Backoff* e fallback inteligente utilizando **Dead Letter Queue (DLQ)** para mensagens envenenadas (Poison Pills).
- **Rastreabilidade (Tracing):** Injeção de `correlationId` nos *headers* das mensagens Kafka para rastreamento de ponta a ponta.
- **Validação e Padronização:** API protegida com validação de Bean (JSR 380) e Global Exception Handler (Retornos claros de falha).
- **Persistência Confiável:** Banco de dados PostgreSQL com versionamento e controle automático de esquemas utilizando o **Flyway**.
- **Testes Automatizados:** Ampla cobertura de testes de unidade com JUnit 5 e Mockito, executáveis sem dependência externa.

## 🏗️ Arquitetura

O sistema é dividido em três módulos principais (Multi-Module Maven):
1. **Common:** Biblioteca compartilhada de DTOs e eventos (utilizando Java 21 Records).
2. **Producer Service (Publisher):** API REST que recebe a intenção de notificação, valida o payload e publica no tópico do Kafka utilizando o *Spring Cloud Stream (`StreamBridge`)*.
3. **Consumer Service (Subscriber):** Serviço *worker* programado em estilo funcional (`java.util.function.Consumer`) que lê do Kafka, processa a regra de negócios e persiste o log no PostgreSQL.

```mermaid
graph LR
    Client([Client]) -- HTTP POST --> Producer[Producer Service]
    Producer -- NotificationEvent --> Kafka((Apache Kafka))
    Kafka -- Consume --> Consumer[Consumer Service]
    Consumer -- Save --> DB[(PostgreSQL)]
    
    Consumer -. Fails 3x .-> DLQ((DLQ Topic))
```

## 🛠️ Tecnologias Utilizadas
- **Linguagem:** Java 21
- **Framework:** Spring Boot 3.2.x
- **Mensageria:** Spring Cloud Stream + Apache Kafka
- **Banco de Dados:** PostgreSQL 16
- **Migrations:** Flyway
- **Documentação:** Swagger (OpenAPI 3)
- **Testes:** JUnit 5, Mockito, Spring Boot Test
- **Infraestrutura:** Docker e Docker Compose

---

## 🚦 Como Rodar o Projeto

### Pré-requisitos
- [Java 21+](https://jdk.java.net/21/)
- [Apache Maven](https://maven.apache.org/)
- [Docker & Docker Compose](https://www.docker.com/)

### 1. Subir a Infraestrutura (Kafka, Zookeeper, Banco de Dados)
Na raiz do projeto (`the-pulse`), suba os containers do Docker:
```bash
docker-compose up -d
```
> *Aguarde alguns segundos até que o Kafka e o Postgres estejam prontos.*

### 2. Compilar os Projetos e Instalar Biblioteca Comum
Ainda na raiz, faça o build completo de todos os módulos (também executa os testes automatizados):
```bash
mvn clean install
```

### 3. Rodar os Microserviços
Você precisará de dois terminais separados (um para cada serviço).

**Terminal 1 (Producer):**
```bash
cd producer-service
mvn spring-boot:run
```

**Terminal 2 (Consumer):**
```bash
cd consumer-service
mvn spring-boot:run
```

---

## 📖 Documentação da API e Uso

Com o **Producer Service** rodando, acesse a interface interativa do Swagger no seu navegador:

🔗 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

### Exemplo de Requisição (cURL)
Você também pode disparar um teste enviando um POST diretamente para o Producer:

```bash
curl -X 'POST' \
  'http://localhost:8080/v1/notifications' \
  -H 'accept: */*' \
  -H 'Content-Type: application/json' \
  -d '{
  "correlationId": "b1a13431-7e8c-4f7f-8d91-3816fa8a892b",
  "type": "EMAIL",
  "recipient": "user@exemplo.com.br",
  "message": "Bem-vindo ao The Pulse!",
  "metadata": {
    "templateId": "welcome_template_01"
  }
}'
```

Se ocorrer sucesso, a API retornará o status `202 ACCEPTED` e, quase instantaneamente, você verá os logs no console do **Consumer Service** indicando que a mensagem foi processada e salva no banco de dados.

---
*Projeto desenvolvido por [Wellington Costa](https://www.linkedin.com/in/wellcosta-dev/)*
