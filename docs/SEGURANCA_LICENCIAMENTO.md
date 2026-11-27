# Segurança e licenciamento

## Autenticação

- Senhas são armazenadas somente como hash BCrypt.
- O login administrador inicial é `Evanei Freitas`; a senha inicial está armazenada apenas como hash BCrypt no script de instalação e deve ser alterada no primeiro acesso.
- Usuários bloqueados não conseguem entrar.
- Cada login, falha de login, logout e alteração de senha gera log de auditoria.

## Permissões

- Perfis: `ADMINISTRADOR`, `GERENTE` e `ATENDENTE`.
- Permissões por módulo são gravadas na tabela `permissoes`.
- Cada operação sensível usa `Session.require(modulo)`.
- Somente administradores podem ativar/renovar licença, criar usuários, alterar configurações e restaurar backups.

## Banco de dados

- Todas as consultas com parâmetros usam `PreparedStatement`.
- Locações, devoluções, pagamentos, multas e renovações usam transação com rollback.
- O script `database/locadora_snoop.sql` cria o banco e os registros mínimos reais: usuário administrador, configurações e licença pendente.

## Licenciamento offline

A licença fica na tabela `licencas`. Os campos de estado são protegidos por HMAC-SHA256 calculado sobre dados cadastrais, validade, dias contratados e status:

```text
hash = HMAC-SHA256(license.secret, id|proprietario|empresa|codigo|ativacao|vencimento|dias|status)
```

A chave está em `config/app.properties`. Alterações manuais nos campos protegidos sem recalcular o hash são detectadas e bloqueiam renovação e alteração administrativa.

Renovação:

- se a licença está ativa e a validade não passou: `nova validade = validade anterior + dias`;
- se vencida: `nova validade = hoje + dias`.

Toda ativação, renovação, alteração administrativa, vencimento automático e divergência de integridade é registrada em `historico_licencas` e `logs_sistema`. Um snapshot JSON é gravado em `storage/backups`.

## Validação remota

O projeto suporta consulta opcional a um servidor externo em `license.remote.url`. Por padrão, `license.remote.enabled=false` e o sistema funciona offline.

Quando habilitada, a consulta é apenas uma verificação complementar: a decisão local continua dependendo do banco e do hash HMAC. Falha de rede não concede acesso extra.

## Limitações do modelo local

Este é um licenciamento offline instalado no mesmo computador do sistema. Portanto:

- qualquer pessoa com acesso administrativo ao Windows e aos arquivos do projeto pode alterar `config/app.properties`, o banco MySQL e o código Java;
- o segredo HMAC local não protege contra um administrador do próprio servidor;
- o hash detecta alterações acidentais ou simples adulterações manuais, não impede reengenharia;
- histórico e snapshots podem ser apagados por alguém com acesso total ao banco e ao disco;
- a validação remota, quando usada, depende de serviço externo e de conectividade.

Para um cenário comercial com exigência antifraude real, seria necessário: executar validação em servidor controlado pelo fornecedor, ofuscar/proteger o cliente, assinar atualizações, controlar chave em hardware ou serviço remoto, auditar fora do alcance do administrador local e exigir autenticação forte no servidor de licenças.

## Backup e restauração

- Backups completos usam `mysqldump.exe` com arquivo temporário de credenciais.
- Restauração usa `mysql.exe` e substitui o banco atual.
- O arquivo temporário é excluído ao final.
- Cada operação é registrada em `backup_historico` e `logs_sistema`.

Antes de restaurar em produção, gere um backup atual e confirme a origem do arquivo.

## Recomendações operacionais

- Trocar a senha inicial do administrador.
- Não compartilhar a conta administradora.
- Manter `config/app.properties` com permissões restritas do Windows.
- Fazer backups periódicos e testar restauração em ambiente separado.
- Revisar `logs_sistema` regularmente.
- Usar banco separado para testes.
