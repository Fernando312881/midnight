# 🌙 Midnight Hub

**Midnight Hub** é uma plataforma robusta e elegante desenvolvida para Freelancers e Agências que desejam profissionalizar a entrega de projetos (Handover). Centralize acessos, datas de vencimento e links úteis em um dashboard personalizado para cada cliente.

---

## 🚀 Funcionalidades Principais

- **Dashboard de Handover:** Crie painéis exclusivos com slugs dinâmicos (ex: `midnight.com/cliente-exemplo`).
- **Gestão de Serviços:** Cadastre logins, senhas, provedores e links de plataformas (Hospedagem, DNS, E-mail, etc).
- **Sistema de Planos:**
  - **Standard (Grátis):** Até 5 dashboards, recursos essenciais.
  - **Pro (R$15/mês):** Até 15 dashboards, inclusão de datas de vencimento e suporte.
  - **Pro+ (R$30/mês):** Dashboards ilimitados, suporte prioritário e DNS customizado.
- **Status em Tempo Real:** Defina dashboards como `ONLINE` ou `MANUTENÇÃO`. Dashboards que excedem o limite do plano são automaticamente marcados como `BLOQUEADO`.
- **Segurança de Dados:** 
  - Senhas criptografadas com BCrypt.
  - Proteção contra ataques CSRF.
  - Confirmação de exclusão em duas etapas (clique + nome do cliente).
- **Interface Moderna:** Design Dark Mode construído com Bootstrap 5 e fonte Inter.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java 17+
- **Framework:** Spring Boot 3.x
- **Template Engine:** Thymeleaf
- **Segurança:** Spring Security
- **Banco de Dados:** MySQL
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5

---

## ⚙️ Configuração Local

Para rodar este projeto localmente, siga os passos abaixo:

### 1. Requisitos
- JDK 17 ou superior instalado.
- Maven instalado.
- Banco de dados MySQL.

### 2. Variáveis de Ambiente
Por questões de segurança, as credenciais do banco de dados não estão no código. Configure as seguintes variáveis de ambiente no seu sistema ou na sua IDE:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `DB_URL` | URL de conexão JDBC | `jdbc:mysql://localhost:3306/midnight` |
| `DB_USER` | Usuário do banco | `root` |
| `DB_PASSWORD` | Senha do banco | `sua_senha_aqui` |

### 3. Rodando a Aplicação
```bash
mvn spring-boot:run
```
Acesse em: `http://localhost:8080`

---

## 📁 Estrutura do Projeto

- `src/main/java/com/midnighthub/controller`: Lógica das rotas e navegação.
- `src/main/java/com/midnighthub/entity`: Modelos de dados (Usuário, Dash, Serviço).
- `src/main/resources/templates`: Páginas HTML com Thymeleaf.
- `src/main/resources/application.properties`: Configurações do Spring.

---

## 📄 Licença

Este projeto é de uso privado. Todos os direitos reservados.

---
*Desenvolvido com foco em elegância e eficiência.*
