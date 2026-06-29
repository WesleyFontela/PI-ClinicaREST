# ClinicaREST

Sistema web de gestão de consultas médicas desenvolvido em Java com Spring Boot, Spring MVC/REST, JPA, MySQL e front-end em HTML, CSS e JavaScript.

## Funcionalidades

- Login de usuários por perfil
- Cadastro de pacientes
- Cadastro de médicos
- Agendamento de consultas
- Atualização de status de consultas
- Relatórios por paciente, médico, status e período
- Controle de acesso por perfil:
  - Administrador
  - Recepcionista
  - Médico

## Tecnologias utilizadas

- Java 26
- Spring Boot 4
- Spring Web / Spring REST
- Spring Data JPA
- Bean Validation
- MySQL
- jQuery
- Bootstrap 5
- Maven
- JUnit 4 + Mockito

## Perfis de acesso

### Administrador
- Acesso completo ao sistema
- Pode cadastrar, editar e excluir pacientes, médicos e consultas
- Pode acessar relatórios gerais

### Recepcionista
- Pode cadastrar pacientes e médicos
- Pode agendar consultas
- Pode editar registros
- Pode acessar relatórios gerais
- Não pode excluir dados sensíveis definitivamente

### Médico
- Acessa somente a tela de relatórios
- Visualiza apenas suas próprias consultas
- Pode atualizar o status das consultas
- Não pode cadastrar ou excluir pacientes/médicos

## Como executar o projeto

1. Configurar o banco de dados MySQL.
2. Criar o banco `clinicarest_db`.
3. Executar o script SQL de criação e carga inicial das tabelas.
4. Ajustar as credenciais do banco em `src/main/resources/application.properties`.
5. Executar o projeto no NetBeans ou com Maven.

## Login de teste

- **Admin**: login `admin` / senha `123`
- **Recepcionista**: login `recep` / senha `123`
- **Médico**: login `ana`, `carlos` ou `roberto` / senha `123`

## Testes

O projeto possui testes unitários com JUnit4 e Mockito, cobrindo:
- LoginService
- LoginController
- PacienteRestController
- MedicoRestController
- ConsultaRestController
- ConsultaService
- RelatorioService

## Estrutura principal

- `src/main/java` → backend Spring Boot
- `src/main/resources/static` → front-end
- `src/test/java` → testes unitários

## Observações

- O projeto foi desenvolvido como atividade acadêmica.
- O front-end consome a API REST do backend.
- As permissões são controladas pela aplicação conforme o perfil do usuário.