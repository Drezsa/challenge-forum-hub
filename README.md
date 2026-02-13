# FórumHub API

API REST desenvolvida em Java com Spring Boot para gerenciamento de tópicos de fórum.

## 🚀 Tecnologias utilizadas

- Java 17
- Spring Boot
- Spring Security
- JWT (Autenticação Stateless)
- MySQL
- Flyway
- Maven
- Lombok

---

## 🔐 Autenticação

A API utiliza autenticação via JWT.

### 🔑 Gerar Token

**POST**

- http://localhost:8080/login

---

**Body:**

```json
{
  "login": "admin",
  "senha": "123456"
}
```
**Resposta:**

``` JSON
{
  "token": "JWT_AQUI"
}
```
---

## 📌 Endpoints protegidos

Após gerar o token, envie no header:

- Authorization: Bearer SEU_TOKEN

**Endpoints:**

- GET /topicos

- POST /topicos

- PUT /topicos/{id}

- DELETE /topicos/{id}

---

## 🗄️ Banco de Dados

Utiliza MySQL com controle de versão via Flyway.

**Migrations localizadas em:**

`src/main/resources/db/migration`

---

## ▶️ Como executar o projeto

1. Configure o MySQL

2. Ajuste o application.properties

3. Execute:

`mvn spring-boot:run`

--- 

## 👨‍💻 Autor

Projeto desenvolvido como desafio Backend FórumHub - Alura.