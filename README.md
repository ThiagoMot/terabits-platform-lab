# Barbearia Terabits — Plataforma Fullstack

Sistema fullstack de barbearia com cadastro e autenticação de usuários (com hash de senha via **BCrypt**), CRUD completo de agendamento de cortes de cabelo, front-end estilizado em CSS próprio servido via **Nginx**, API em **Java 21 + Spring Boot 3.4.3**, persistência em **PostgreSQL 17**, orquestração com **Docker Compose**, infraestrutura com **Terraform** e pipeline de segurança/build no **GitHub Actions**.

## Funcionalidades

- **Cadastro de Usuário (`POST /api/auth/cadastro`):** Registra clientes com validação de campos, unicidade de e-mail e criptografia de senha com `BCryptPasswordEncoder`.
- **Login de Usuário (`POST /api/auth/login`):** Autentica credenciais comparando a senha informada com o hash BCrypt armazenado no banco.
- **CRUD de Agendamento de Cortes (`GET`, `POST`, `PUT`, `DELETE` em `/api/agendamentos`):** Permite agendar serviços (ex.: *Corte Social*, *Degradê / Navalhado*, *Barba Completa*, *Combo Corte + Barba*), escolher o barbeiro, definir data e hora, editar horário/serviço/status (`AGENDADO`, `CONCLUIDO`, `CANCELADO`) e excluir agendamentos.
- **Interface Estilizada em CSS (`style.css`):** Layout responsivo com tema escuro, abas de login/cadastro, cartões de agendamento e selos de status.

## Stack Tecnológica

- **Back-end:** Java 21, Spring Boot 3.4.3, Spring Data JPA, Spring Security Crypto (`BCryptPasswordEncoder`)
- **Banco de Dados:** PostgreSQL 17 (`postgres:17-alpine`)
- **Front-end:** HTML5, CSS3 (`style.css`), JavaScript puro servido por **Nginx**
- **Infraestrutura e CI/CD:** Docker, Docker Compose, Terraform (`infra/`), GitHub Actions (`.github/workflows/ci-security.yml`)

## Estrutura do Projeto

```text
terabits-platform-lab/
├── .github/workflows/       # Pipeline de CI e segurança (SAST/SCA/Trivy)
├── backend/                 # API Spring Boot (Auth + Agendamentos)
│   └── src/
│       ├── main/java/com/terabits/crud/
│       │   ├── config/      # SecurityConfig (BCrypt)
│       │   ├── controller/  # AuthController e AgendamentoController
│       │   ├── model/       # Usuario, Agendamento e StatusAgendamento
│       │   └── repository/  # UsuarioRepository e AgendamentoRepository
│       └── test/java/       # Testes unitários e de integração
├── frontend/                # Interface web (index.html, style.css, Dockerfile)
├── infra/                   # Configurações de infraestrutura (Terraform)
├── docker-compose.yml       # Orquestração dos serviços (db, backend, frontend)
└── README.md
```

## Como Executar Localmente

1. Na raiz do projeto, suba os containers (use `-v` caso precise recriar o volume do banco):

   ```bash
   docker compose up --build
   ```

2. Acesse a aplicação no navegador em **`http://localhost`**.
3. Vá na aba **Criar Conta**, cadastre um cliente, faça login e gerencie os agendamentos de cortes de cabelo.

## Principais Rotas da API

- `POST /api/auth/cadastro` — Cadastra novo usuário com senha criptografada em BCrypt
- `POST /api/auth/login` — Realiza login validando e-mail e senha
- `GET /api/agendamentos/usuario/{usuarioId}` — Lista os agendamentos de um usuário
- `POST /api/agendamentos` — Cria um novo agendamento
- `PUT /api/agendamentos/{id}` — Atualiza dados ou status do agendamento
- `DELETE /api/agendamentos/{id}` — Exclui um agendamento

## Entrega e Pipeline

Após o `git push` para a branch `main`, acompanhe a execução da pipeline de testes, segurança e build na aba **Actions** do repositório no GitHub.