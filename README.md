# 📌 pix-key-api

API REST para gerenciamento de chaves Pix, construída com **Java 17** e **Spring Boot**, utilizando banco de dados em memória via H2.

---

## ⚙️ Tecnologias

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Validação com Bean Validation
- Banco de dados H2 (em memória)
- Swagger OpenAPI (Springdoc)
- Lombok
- JUnit 5

---

## 🚀 Funcionalidades

- 🔍 Busca de chaves Pix por ID ou tipo
- ✏️ Atualização de dados das chaves Pix
- 🗑️ Exclusão de chaves Pix existentes

---

## ▶️ Como executar

```bash
# 1. Clonar o repositório
git clone https://github.com/seu-usuario/pix-key-api.git
cd pix-key-api

# 2. Compilar e rodar
mvn clean install
mvn spring-boot:run