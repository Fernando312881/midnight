# 🌙 Midnight Hub

**Midnight Hub** é uma plataforma inovadora de Micro-SaaS (Software as a Service) desenvolvida especificamente para Freelancers, Desenvolvedores Autônomos e Agências Web. O sistema simplifica e profissionaliza o processo de **Handover** (entrega de projetos), centralizando em um único ecossistema seguro os dados de infraestrutura, provedores e vencimentos dos clientes, eliminando planilhas estáticas e a perda de prazos.

---

## 🔒 Regra de Ouro & Segurança

O Midnight Hub adota o princípio de **Zero Trust para Credenciais Externas**. O sistema foi arquitetado para funcionar estritamente como um **mapa de ativos digitais**, e **NÃO como um cofre de senhas**.
- **Não armazenamos** senhas ou chaves de acesso dos serviços dos clientes (Hospedagem, DNS, E-mails, etc.). Centralizamos apenas dados de governança (provedor, e-mail de cadastro, custos e vencimentos).
- A única senha armazenada e persistida no banco de dados é a credencial de acesso do próprio usuário à plataforma, fortemente criptografada utilizando o algoritmo de hash **BCrypt**.

---

## 🚀 Funcionalidades Principais

- **Dashboard de Handover (White-Label):** Gere painéis dinâmicos e elegantes por meio de slugs customizáveis (ex: `midnighthub.educacao.ws/p/nome-do-cliente`).
- **Gestão de Ativos Automatizada:** Vinculação inteligente de provedores com renderização de ícones automatizada via JavaScript.
- **Mapeamento de Custos e Prazos:** Monitoramento visual de datas de vencimento de contratos e serviços web.
- **Filtros e Regras Rígidas no Banco (Camada de Persistência):** Integridade de dados garantida direto no MySQL (ex: Provedor 'registro br' bloqueia o escopo estritamente para 'registro de dominio').

---

## 💼 Estrutura de Planos de Assinatura

O Midnight Hub monetiza por meio de planos modulares baseados na capacidade de gerenciamento do usuário:

| Plano | Recursos Inclusos | Público-Alvo |
| :--- | :--- | :--- |
| **Standard (Grátis)** | Até 2 Dashboards • Limite de 50 produtos/serviços • 1 Usuário único. | Desenvolvedores Iniciantes |
| **Pro (R$15/mês)** | Até 15 Dashboards • Serviços Ilimitados • Alertas Semanais por E-mail. | Freelancers Ativos |
| **Pro+ (R$30/mês)** | Dashboards Ilimitados • Alertas Diários por E-mail • Apontamento de DNS Customizado. | Pequenas Agências |
| **Enterprise (R$99/mês)** | **Múltiplos Sub-Dashboards** • Hierarquia de Acessos (Dono ➔ Gerente ➔ Funcionário) • Dashboard de Equipe • Interface 100% White-Label com Logo Customizada. | Agências Consolidadas |

---

## 🛠️ Tecnologias Utilizadas

O ecossistema foi construído sobre uma arquitetura limpa, veloz e de fácil manutenção:
- **Backend:** Node.js com Express.js (Arquitetura RESTful baseada em Middlewares e Controllers).
- **Frontend:** HTML5, CSS3 estruturado de forma isolada, JavaScript Vanilla (Manipulação de DOM e Fetch API) e **EJS (Embedded JavaScript templates)** para renderização dinâmica das views no servidor.
- **Banco de Dados:** MySQL (Rodando em ambiente de Nuvem DBaaS) com relacionamentos íntegros (`FOREIGN KEY` com políticas de `ON DELETE CASCADE`).

---

## 📁 Estrutura Arquitetural do Projeto

```text
├── src/
│   ├── config/          # Configuração de conexão com o MySQL (mysql2)
│   ├── controllers/     # Lógica de controle das rotas (Auth, Dashboards, Enterprise)
│   ├── middlewares/     # Interceptores de segurança (Validação de JWT, RBAC de planos)
│   ├── routes/          # Definições de Endpoints e Métodos HTTP (GET, POST, etc.)
│   └── app.js           # Inicialização e inicialização do servidor Express
├── views/               # Páginas e componentes renderizados pelo EJS (.ejs)
├── public/
│   ├── css/             # Estilização modular separada (principal.css e dashboards.css)
│   └── js/              # Scripts dinâmicos do lado do cliente (Favicons dinâmicos e Modais)
├── .env.example         # Exemplo das credenciais de ambiente obrigatórias
└── README.md