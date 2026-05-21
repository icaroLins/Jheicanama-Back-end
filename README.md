<div align="center">
# 💼 Jheicanama — Back-End
 
> Plataforma web de freelancers desenvolvida como projeto acadêmico, onde usuários podem atuar como **contratantes** ou **candidatos** — contratantes criam vagas e candidatos se candidatam. Construída com a metodologia ágil **Scrum** e arquitetura **REST Full API**.
 
[![Java](https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](https://swagger.io/)
 
</div>
---
 
## 📋 Sobre o Projeto
 
**Jheicanama** é uma plataforma web no estilo marketplace de freelancers, desenvolvida em equipe durante a graduação. O sistema permite que usuários se cadastrem em dois perfis distintos:
 
- 🏢 **Contratante** — cria e gerencia vagas de emprego/serviço
- 👤 **Candidato** — visualiza vagas disponíveis e se candidata às oportunidades
O back-end expõe uma **API RESTful** robusta, com autenticação por perfil, tratamento de erros padronizado, documentação interativa via Swagger e suíte de testes cobrindo cenários de sucesso e de falha.
 
---
 
## 🛠️ Tecnologias Utilizadas
 
| Camada | Tecnologia |
|--------|-----------|
| Linguagem | Java 21 |
| Framework | Spring Boot |
| Banco de Dados | PostgreSQL |
| Containerização | Docker |
| Documentação | Swagger / OpenAPI |
| Testes | JUnit + Spring Test |
 
---
 
## ⚙️ Funcionalidades
 
- **Cadastro de usuários** com dois perfis: Contratante e Candidato
- **Gestão de vagas** — contratantes criam, editam e encerram vagas
- **Candidaturas** — candidatos se inscrevem em vagas abertas
- **API REST Full** seguindo as convenções HTTP (GET, POST, PUT, DELETE)
- **Tratamento de erros** centralizado com respostas padronizadas em JSON
- **Documentação interativa** disponível via Swagger UI
- **Testes automatizados** cobrindo cenários de sucesso e de erro
- **Banco de dados PostgreSQL** rodando em container Docker
---
 
## 🏗️ Arquitetura
 
```
src/
├── main/
│   └── java/
│       └── com/jheicanama/
│           ├── controller/       # Endpoints da API
│           ├── service/          # Regras de negócio
│           ├── repository/       # Acesso ao banco de dados
│           ├── model/            # Entidades (Usuário, Vaga, Candidatura...)
│           ├── dto/              # Objetos de transferência de dados
│           ├── exception/        # Tratamento de erros
│           └── config/           # Configurações (Swagger, CORS etc.)
└── test/
    └── java/
        └── com/jheicanama/
            ├── controller/       # Testes dos endpoints
            └── service/          # Testes das regras de negócio
```
 
---
 
## 🐳 Pré-requisitos
 
Antes de rodar o projeto, certifique-se de ter instalado:
 
- [Java 21](https://adoptium.net/)
- [Maven](https://maven.apache.org/)
- [Docker](https://www.docker.com/) e [Docker Compose](https://docs.docker.com/compose/)
---
 
## 🚀 Como Executar
 
### 1. Clone o repositório
 
```bash
git clone https://github.com/icaroLins/Jheicanama-Back-end.git
cd jheicanama-backend
```
 
### 2. Suba o banco de dados com Docker
 
```bash
docker-compose up -d
```
 
O PostgreSQL estará disponível em `localhost:5432`.
 
### 3. Execute a aplicação
 
```bash
./mvnw spring-boot:run
```
 
A API estará disponível em `http://localhost:8080`.
 
---
 
## 📄 Variáveis de Ambiente
 
Configure as seguintes variáveis no `application.properties`:
 
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/jheicanama
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
```
 
---
 
## 📚 Documentação da API
 
Com a aplicação em execução, acesse a documentação interativa pelo Swagger UI:
 
```
http://localhost:8080/swagger-ui.html
```
 
Todos os endpoints estão documentados com os parâmetros esperados, exemplos de requisição e resposta, e podem ser testados diretamente pelo navegador.
 
---
 
## 🧪 Testes
 
A suíte de testes cobre tanto os **cenários de sucesso** quanto os **cenários de erro**, verificando se os status HTTP e as mensagens retornadas estão de acordo com o esperado.
 
Para rodar todos os testes:
 
```bash
./mvnw test
```
 
Exemplos do que é testado:
 
- ✅ Criação bem-sucedida de uma vaga (status `201 Created`)
- ✅ Candidatura realizada com sucesso (status `200 OK`)
- ❌ Vaga não encontrada (status `404 Not Found` com mensagem de erro)
- ❌ Dados inválidos na requisição (status `400 Bad Request` com detalhes)
- ❌ Candidato tentando criar vaga (status `403 Forbidden`)
- ❌ Violação de regra de negócio (status `422 Unprocessable Entity`)
---
 
## 🔒 Tratamento de Erros
 
A API retorna erros de forma padronizada, facilitando o consumo pelo front-end:
 
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Vaga não encontrada com id: 42",
  "timestamp": "2024-06-01T10:30:00"
}
```
 
---
 
## 👥 Equipe
 
| Nome | Papel |
|------|-------|
| Natalia | Gerente de Projeto |
| Cassandra | Scrum Master |
| Jheffiny | Documentador |
| Julia | Documentador |
| Maria | Desenvolvedor Front-End |
| Ícaro | Desenvolvedor Back-End |
 
🖥️ [Repositório do Front-End](#) *(https://github.com/icaroLins/FrontJheicanama.git)* - Front em atualização!
 
---
 
## 📌 Metodologia
 
O desenvolvimento seguiu a metodologia **Scrum**, com:
 
- ⏱️ Sprints de **15 minutos**
- Sprint Planning e Sprint Review ao início e fim de cada sprint
- Backlog priorizado pela Gerente de Projeto
- Scrum Master garantindo o processo e removendo impedimentos
- Entregas incrementais a cada sprint
---
 
## 📌 Status do Projeto
 
> 🎓 Projeto acadêmico — concluído.
 
---
 
<div align="center">
  Feito com ☕ e Java 21 pela equipe <strong>Jheicanama</strong>
</div>
