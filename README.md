# EventIF - Sistema de Gestão de Eventos Acadêmicos

Trabalho final da disciplina **Tópicos em Java para a Web** (IFCE - Campus Maracanaú).

- **Integrante:** Yuri Holanda de Albuquerque
- **Vídeo explicativo:** https://youtu.be/QGzPZ79X3fE

## Visão geral

Sistema web para divulgar eventos acadêmicos, receber inscrições em atividades, controlar presença e emitir certificados. Atende três perfis: **participante**, **organizador** e **administrador**.

## Tecnologias

Java 21, Spring Boot 3.5, Spring MVC com Thymeleaf, Spring Data JPA (Hibernate), Spring Security 6, MySQL 8.4, Maven e Docker.

## Pré-requisitos

**Com Docker (recomendado):** Docker Desktop (ou Docker Engine) com o Compose v2. Não é preciso ter Java, Maven nem MySQL instalados.

**Sem Docker:** Java 21, Maven 3.9+ e MySQL 8.x.

## Como executar com Docker

```bash
git clone [URL DO REPOSITÓRIO]
cd eventif
docker compose up --build
```

Aguarde a mensagem `Started EventifApplication` (o primeiro build leva alguns minutos) e acesse **http://localhost:8080**.

Para parar: `docker compose down`. Para apagar também o banco e recomeçar do zero: `docker compose down -v`.

Se as portas estiverem ocupadas, escolha outras:

```bash
APP_PORT=9090 DB_PORT=3310 docker compose up --build
```

(No PowerShell: `$env:APP_PORT=9090; $env:DB_PORT=3310; docker compose up --build`.)

## Como executar sem Docker

1. Crie o banco e o usuário no MySQL:

```sql
CREATE DATABASE eventif CHARACTER SET utf8mb4;
CREATE USER 'eventif'@'%' IDENTIFIED BY 'eventif123';
GRANT ALL PRIVILEGES ON eventif.* TO 'eventif'@'%';
```

2. Se o MySQL não estiver na porta 3306, ajuste a variável `DB_URL` (veja abaixo).
3. Na raiz do projeto, execute:

```bash
mvn spring-boot:run
```

4. Acesse **http://localhost:8080**.

## Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/eventif` | URL JDBC do banco |
| `DB_USER` | `eventif` | Usuário do banco |
| `DB_PASSWORD` | `eventif123` | Senha do banco |
| `TZ` | (do sistema) | Fuso horário; no Docker é `America/Fortaleza` |
| `APP_PORT` | `8080` | Porta da aplicação no Docker Compose |
| `DB_PORT` | `3307` | Porta do MySQL exposta no computador (Docker Compose) |

As senhas acima são apenas de desenvolvimento.

## Usuários de teste

| Perfil | Email | Senha |
|---|---|---|
| Administrador | admin@eventif.com | admin123 |
| Organizador | organizador@eventif.com | org123 |
| Participante | participante@eventif.com | part123 |

Na primeira execução, a aplicação também carrega 2 categorias e 2 eventos publicados com atividades de exemplo.

## Estrutura do projeto

```
src/main/java/br/edu/ifce/eventif
├── config       # SecurityConfig e DataLoader (dados iniciais)
├── controller   # camada web (sem regras de negócio)
├── dto          # formulários e objetos de apoio das telas
├── exception    # RegraNegocioException
├── model        # entidades JPA e enums
├── repository   # Spring Data JPA (consultas derivadas e paginadas)
├── security     # UsuarioDetailsService
└── service      # regras de negócio (RN01 a RN07) e controle de dono
src/main/resources
├── templates    # Thymeleaf (fragments/layout.html, admin, organizador, participante, eventos)
└── static/css   # eventif.css (tema claro/escuro)
```

## Onde estão os principais requisitos

- **Segurança:** `config/SecurityConfig` (regras por URL, login próprio, BCrypt) e `security/UsuarioDetailsService`.
- **Dono do registro (RS05/RS06):** `EventoService`, `AtividadeService`, `PresencaService` e `InscricaoService` comparam o usuário da sessão com o dono do registro e respondem 403.
- **Regras de negócio:** classes de `service` (RN02 em `EventoService`/`AtividadeService`; RN03 a RN06 em `InscricaoService`; RN07 em `CertificadoService`).
- **Consultas:** `EventoRepository` (`findByStatus` e consulta paginada).

## Extras

- **Implementados:** [NENHUM]
- **Não implementados:** EX01 (lista de espera), EX02 (horários sobrepostos), EX03 (certificado em PDF), EX04 (testes automatizados) [ajuste conforme o caso]

## Observações

- O Spring Boot 3.5.16 é a última versão da linha 3.x com suporte open source, conforme a exigência da especificação.
- Além das regras da especificação, o sistema impede: editar eventos encerrados, excluir atividades com inscritos e reduzir vagas abaixo do número de inscritos.