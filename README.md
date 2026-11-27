# LOCADORA SNOOP

Sistema administrativo de locadora desenvolvido em **Java SE 17+**, com interface **Swing**, persistência em **MySQL/XAMPP** e dependências locais em `lib`.

## Requisitos

- JDK 17 ou superior com `java` e `javac` no `PATH`.
- XAMPP com MySQL/MariaDB em execução.
- MySQL acessível com usuário `root` sem senha, ou ajustar `db.user` e `db.password` em `config/app.properties`.
- O projeto deve permanecer em `C:\xampp\htdocs\LocadoraSnoop`.

Não há Maven, Gradle, Spring, PHP ou Node.js. Todo o build é feito com `javac`.

## Estrutura

- `src/main/java`: código-fonte Java.
- `lib`: bibliotecas locais: JDBC MySQL, BCrypt, FlatLaf, OpenPDF, Apache POI.
- `database/locadora_snoop.sql`: criação do banco, estrutura, configurações iniciais, usuário administrador e licença pendente.
- `config/app.properties`: conexão, tema, parâmetros de negócio, diretórios e chave de integridade da licença.
- `storage/uploads`: arquivos enviados.
- `storage/backups`: backups completos e snapshots da licença.
- `logs`: registros de auditoria.
- `tests/src`: testes de integração em Java puro.
- `docs`: documentação de segurança e licenciamento.

## Instalação

1. Inicie o MySQL no painel do XAMPP.
2. Execute `instalar.bat`.
3. O script cria o banco `locadora_snoop` apenas se ele ainda não existir.
4. Execute `iniciar.bat` para compilar automaticamente se necessário e abrir o sistema.

Login administrador inicial:

```text
usuário: Evanei Freitas
```

A senha inicial está gravada apenas como hash BCrypt em `database/locadora_snoop.sql`.

Altere a senha do administrador após o primeiro acesso.

## Execução

- `instalar.bat`: valida pré-requisitos, cria diretórios e instala o banco se necessário.
- `compilar.bat`: compila todos os fontes para `build/classes`.
- `iniciar.bat`: inicia a interface Swing.
- `testar.bat`: compila e executa os testes de integração.

Se o MySQL não estiver ativo, a aplicação exibe uma mensagem antes de abrir a tela de licenciamento.

## Módulos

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

## Licenciamento

Na primeira execução existe apenas a licença pendente `SNOOP-PENDENTE`. Antes do login, a tela de licenciamento exige login de um usuário `ADMINISTRADOR` para ativar ou renovar.

A renovação soma os dias informados à validade anterior enquanto a licença estiver ativa. Se estiver vencida, a contagem começa na data atual.

O modo é `OFFLINE` por padrão. A validação remota pode ser ativada em `config/app.properties`, mas não é necessária para operar localmente. Limitações desse modelo estão em `docs/SEGURANCA_LICENCIAMENTO.md`.

## Configuração

Principais chaves de `config/app.properties`:

```properties
db.url=jdbc:mysql://127.0.0.1:3306/locadora_snoop?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true&characterEncoding=utf8&connectTimeout=5000
db.user=root
db.password=
db.mysql.bin=C:/xampp/mysql/bin
app.multa.diaria=2.00
app.reserva.prazo_dias=2
app.backup.dir=storage/backups
app.upload.dir=storage/uploads
license.secret=SnoopLocal2026!IntegrityKey
license.remote.enabled=false
```

Após alterar `license.secret`, os dados da licença devem ser preservados ou o hash de integridade será considerado divergente.

## Testes

`testar.bat` executa testes reais contra o banco `locadora_snoop`. Os testes criam registros únicos com sufixo de execução e validam:

- conexão e login;
- clientes e filmes;
- exemplares e estoque;
- locação, devolução e multa;
- reserva;
- financeiro e caixa;
- relatórios;
- backup;
- usuários, permissões e bloqueio;
- licença, renovação e bloqueio por vencimento.

Use um banco de desenvolvimento para testes. A restauração de backup não é executada automaticamente pelos testes para evitar substituição de dados.

## Solução de problemas

- `Não foi possível conectar ao MySQL`: inicie o MySQL no XAMPP e confirme usuário/senha em `config/app.properties`.
- `javac não encontrado`: instale o JDK e adicione `%JAVA_HOME%\bin` ao `PATH`.
- `Falha no mysqldump`: confirme `db.mysql.bin` e as permissões do usuário MySQL.
- `Licença vencida ou inativa`: entre na tela de licenciamento com um administrador e ative ou renove.
- `Permissão negada`: ajuste as permissões do usuário no módulo Usuários.
