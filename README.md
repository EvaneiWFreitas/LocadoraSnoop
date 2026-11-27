# 🎬 LOCADORA SNOOP

### Sistema Profissional de Gerenciamento de Locadora de Vídeos

## 📌 Sobre o projeto

O **Locadora Snoop** é um sistema de gerenciamento de locadora de vídeos, desenvolvido com o objetivo de oferecer uma solução moderna, organizada e eficiente para administrar todas as operações de uma locadora.

O sistema está sendo projetado para funcionar localmente em computadores com Windows, utilizando Java puro para processamento das regras de negócio e MySQL para armazenamento das informações.

A aplicação contará com um painel administrativo completo, gerenciamento de filmes, clientes, locações, devoluções, reservas, pagamentos, relatórios financeiros e um sistema próprio de licenciamento e bloqueio.

O projeto também está sendo preparado para possibilitar sua futura comercialização por meio de licenciamento ou aluguel do software.

## 🎯 Objetivos

- Modernizar a administração de locadoras de vídeos.
- Centralizar informações de clientes e filmes.
- Automatizar processos de locação e devolução.
- Controlar estoque e disponibilidade de exemplares.
- Gerenciar pagamentos, multas e movimentações financeiras.
- Oferecer relatórios administrativos.
- Implementar controle de usuários e permissões.
- Disponibilizar um sistema de licenciamento para utilização comercial.

## 🛠️ Tecnologias utilizadas

O projeto utiliza uma arquitetura baseada em Java puro, sem Maven e sem Spring Boot.

| Tecnologia | Finalidade |
|---|---|
| Java SE / JDK 17+ | Linguagem principal |
| JDBC | Comunicação com o banco de dados |
| MySQL | Banco de dados |
| MySQL Connector/J | Driver de conexão JDBC |
| HTML5 | Estrutura das páginas |
| CSS3 | Interface e identidade visual |
| JavaScript | Interatividade |
| Apache XAMPP | Ambiente local para o MySQL |

**Observação:** o Java será executado diretamente pela JVM. O Apache do XAMPP não será responsável por executar o backend Java.

## 📂 Estrutura do projeto

Diretório principal:

`C:\xampp\htdocs\LocadoraSnoop`

Estrutura planejada:

```text
LocadoraSnoop/
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── app/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── model/
│       │   ├── repository/
│       │   ├── service/
│       │   ├── security/
│       │   ├── licensing/
│       │   ├── database/
│       │   └── util/
│       │
│       └── resources/
│           ├── images/
│           ├── icons/
│           ├── html/
│           ├── css/
│           └── js/
│
├── lib/
│
├── database/
│   └── locadora_snoop.sql
│
├── storage/
│   ├── uploads/
│   └── backups/
│
├── logs/
│
├── config/
│
├── scripts/
│
├── instalar.bat
├── compilar.bat
├── iniciar.bat
│
└── README.md
```

*Observação: a estrutura poderá ser ajustada conforme a implementação definitiva.*

## 🚀 Funcionalidades do sistema

### 1. Painel administrativo

O painel administrativo deverá apresentar indicadores e informações importantes:

- Total de filmes cadastrados.
- Total de clientes.
- Filmes disponíveis.
- Filmes alugados.
- Locações em andamento.
- Locações atrasadas.
- Reservas pendentes.
- Faturamento diário.
- Faturamento mensal.
- Filmes mais alugados.
- Clientes mais ativos.

### 2. Gerenciamento de filmes

<<<<<<< HEAD
- Painel com indicadores e gráficos.
- Cadastro de filmes, gêneros, categorias e exemplares com controle de estoque.
- Cadastro de clientes com validação de CPF, e-mail e situação.
- Locações com transaction, desconto, pagamento opcional e comprovante.
- Devoluções com cálculo de atraso, multas e pagamento opcional.
- Reservas com confirmação, retirada e expiração automática.
- Financeiro com pagamentos, multas, despesas, caixa e movimentações.
- Usuários com BCrypt, perfis e permissões por módulo.
- Relatórios em tela, PDF e Excel.
- Licenciamento com ativação, renovação, histórico e integridade HMAC-SHA256.
- Backup e restauração via `mysqldump.exe` e `mysql.exe`.
- Configurações e logs de auditoria, com campo para escolher o logo exibido no dashboard. A imagem é copiada para `storage/logo` e registrada na chave `dashboard_logo`.
=======
- Cadastro de filmes.
- Edição e exclusão.
- Cadastro de categorias e gêneros.
- Sinopse e informações técnicas.
- Imagens e capas.
- Controle de exemplares.
- Controle de disponibilidade.
- Valores de locação.
- Pesquisa e filtros.
>>>>>>> ed64c2ee3768f57ed67227711818b8f8b9f31a76

### 3. Gerenciamento de clientes

- Cadastro completo.
- CPF e documentos.
- Endereço e contatos.
- Histórico de locações.
- Histórico financeiro.
- Controle de inadimplência.
- Bloqueio de clientes com pendências.

### 4. Sistema de locações

- Seleção de clientes.
- Seleção de filmes.
- Controle de disponibilidade.
- Cálculo automático dos valores.
- Definição de prazos.
- Aplicação de descontos autorizados.
- Registro de pagamentos.
- Emissão de comprovantes.

### 5. Sistema de devoluções

- Localização de locações.
- Registro de devoluções.
- Cálculo de atrasos.
- Cálculo de multas.
- Atualização automática do estoque.
- Histórico de devoluções.
- Emissão de comprovantes.

### 6. Sistema de reservas

- Reservas de filmes.
- Controle de disponibilidade.
- Confirmação de retirada.
- Cancelamento de reservas.
- Controle de prazos.

### 7. Módulo financeiro

- Controle de receitas.
- Controle de despesas.
- Registro de pagamentos.
- Controle de multas.
- Fechamento de caixa.
- Relatórios financeiros.

### 8. Gerenciamento de usuários

Perfis previstos:

- Administrador.
- Gerente.
- Atendente.

Cada perfil terá permissões específicas, controladas pelo sistema.

## 🔐 Sistema de licenciamento e bloqueio

Um dos recursos importantes da Locadora Snoop será seu módulo de licenciamento.

Ele permitirá preparar o software para futura comercialização por meio de contratos de aluguel ou licenças de utilização.

### Recursos previstos

- Ativação da licença.
- Configuração de períodos de utilização.
- Licença inicial de 30 dias.
- Renovação por períodos adicionais.
- Controle de vencimento.
- Alertas de vencimento.
- Histórico de renovações.
- Identificação da empresa licenciada.
- Bloqueio automático após o vencimento.
- Tela exclusiva de ativação e renovação.

### Funcionamento

1. O administrador ativa a licença.
2. O sistema registra a data inicial e o vencimento.
3. O sistema acompanha automaticamente o prazo.
4. Alertas são apresentados antes do vencimento.
5. Ao vencer, os módulos operacionais são bloqueados.
6. O proprietário poderá renovar a licença.
7. Após a renovação válida, o sistema será liberado novamente.

O projeto deverá permitir futura integração com um servidor externo de licenciamento.

**Importante:** a versão exclusivamente local possui limitações de segurança contra adulteração por usuários com acesso administrativo ao computador. Para comercialização, recomenda-se evoluir para validação remota de licenças.

## 🗄️ Banco de dados

Nome do banco:

`locadora_snoop`

Tabelas planejadas:

- usuarios
- permissoes
- clientes
- filmes
- categorias
- generos
- exemplares
- locacoes
- itens_locacao
- devolucoes
- reservas
- pagamentos
- multas
- despesas
- caixa
- licencas
- historico_licencas
- logs_sistema
- configuracoes

O banco deverá utilizar relacionamentos, chaves primárias, chaves estrangeiras, índices e transações para preservar a integridade dos dados.

## 💻 Requisitos para instalação

Para executar o sistema localmente, serão necessários:

- Windows 10 ou superior.
- JDK 17 ou superior.
- XAMPP instalado.
- MySQL em funcionamento.
- MySQL Connector/J.
- Navegador atualizado, caso seja utilizada a interface web.
- Espaço disponível para arquivos, imagens e backups.

## ⚙️ Instalação

### 1. Preparar o ambiente

Instale o JDK e o XAMPP.

Verifique a instalação do Java pelo terminal:

```bash
java -version
```

Verifique também o compilador:

```bash
javac -version
```

### 2. Iniciar o MySQL

Abra o painel de controle do XAMPP e inicie o serviço MySQL.

### 3. Criar o banco de dados

Acesse o phpMyAdmin:

```text
http://localhost/phpmyadmin
```

Crie o banco:

```sql
CREATE DATABASE locadora_snoop
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Execute o script SQL disponibilizado na pasta `database`, quando estiver implementado.

### 4. Configurar a conexão

Configure os parâmetros JDBC:

```text
Host: localhost
Porta: 3306
Banco: locadora_snoop
```

Configure o usuário e a senha do MySQL conforme o ambiente local.

### 5. Compilar o projeto

Execute:

```text
compilar.bat
```

### 6. Iniciar o sistema

Execute:

```text
iniciar.bat
```

Caso a interface web local seja utilizada, acesse o endereço configurado, por exemplo:

```text
http://localhost:8080
```

*Os comandos e o endereço definitivos dependerão da implementação do servidor Java.*

## 🔒 Segurança

O sistema deverá adotar boas práticas de desenvolvimento:

- Senhas armazenadas com hash seguro.
- Consultas parametrizadas com PreparedStatement.
- Controle de autenticação.
- Controle de permissões.
- Validação dos dados.
- Proteção contra SQL Injection.
- Registro de atividades.
- Tratamento de exceções.
- Backup e restauração do banco de dados.

## 📊 Relatórios

Relatórios previstos:

- Filmes cadastrados.
- Filmes disponíveis.
- Filmes alugados.
- Locações por período.
- Devoluções.
- Atrasos.
- Clientes cadastrados.
- Inadimplência.
- Faturamento.
- Despesas.
- Multas.
- Movimentações financeiras.

O sistema deverá permitir exportação de relatórios em PDF e Excel.

## 💾 Backup e restauração

O módulo de backup deverá permitir:

- Gerar cópias de segurança do banco.
- Selecionar diretório de destino.
- Consultar histórico de backups.
- Restaurar cópias anteriores.
- Registrar data e hora das operações.

## 🧪 Testes

Antes de considerar o sistema concluído, deverão ser testados:

- Conexão com MySQL.
- Autenticação.
- Cadastro e edição de clientes.
- Cadastro de filmes.
- Controle de estoque.
- Locações.
- Devoluções.
- Cálculo de multas.
- Pagamentos.
- Reservas.
- Relatórios.
- Backup e restauração.
- Permissões.
- Bloqueio e renovação de licença.

## 📌 Status do projeto

O projeto está em desenvolvimento.

As funcionalidades descritas representam o escopo planejado. Sua disponibilidade dependerá da conclusão da implementação e dos respectivos testes.

## 👨‍💻 Desenvolvedor

**Evanei Freitas William Nascimento**

Projeto: Locadora Snoop

Desenvolvimento: Java puro e MySQL.

Diretório: `C:\xampp\htdocs\LocadoraSnoop`

## 📜 Direitos de uso

A Locadora Snoop é um projeto de software com desenvolvimento próprio.

Os direitos de utilização, distribuição, comercialização e licenciamento deverão ser definidos pelo proprietário do software.

---

### 🎬 LOCADORA SNOOP
**Tecnologia, organização e eficiência para o gerenciamento de locadoras.**
