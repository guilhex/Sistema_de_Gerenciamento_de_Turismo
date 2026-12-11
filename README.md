<div align="center">

# 🧭 Sistema de Gerenciamento de Turismo

Aplicação de console em Java para cadastro de usuários e gerenciamento de reservas do Parque Nacional Cavernas do Peruaçu.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![H2](https://img.shields.io/badge/Banco-H2-1E88E5)
![JUnit](https://img.shields.io/badge/Testes-JUnit%205-25A162?logo=junit5&logoColor=white)

</div>

## ✨ Recursos

- Cadastro de usuários com validação de e-mail e senha.
- Login com senhas protegidas por PBKDF2.
- Criação, consulta e cancelamento de reservas pelo usuário.
- Criação e confirmação de reservas e consulta geral pela administração.
- Validação da quantidade de visitantes e do pacote escolhido.
- Consulta de informações e contatos do parque.
- Importação dos cadastros e reservas do formato de arquivos da versão anterior.

## 🗄️ Banco de dados e segurança

O sistema usa H2 em modo embutido. Os dados ficam no arquivo `data/turismo.mv.db`; não é necessário instalar ou iniciar um servidor de banco de dados. Usuários e reservas ficam em tabelas relacionadas, com IDs gerados pelo banco e e-mail único.

Na primeira execução, se os diretórios legados `clientes/cadastro/` e `clientes/reservas/` existirem, o sistema importa seus registros e preserva os IDs. As senhas antigas em texto puro são atualizadas para PBKDF2 depois do primeiro login bem-sucedido.

A senha fixa do administrador foi removida. Configure a variável de ambiente `TURISMO_ADMIN_PASSWORD` para habilitar o acesso administrativo. Sem ela, essa área permanece desativada.

Os bancos locais, dados legados, arquivos `.env` e chaves/certificados estão excluídos do Git pelo `.gitignore`. Não coloque senhas reais ou dados pessoais no código, no README ou em arquivos versionados.

PowerShell:

```powershell
$env:TURISMO_ADMIN_PASSWORD = "defina-uma-senha-forte"
```

Linux/macOS:

```bash
export TURISMO_ADMIN_PASSWORD='defina-uma-senha-forte'
```

## 🧱 Organização

O código separa interface de terminal, regras de negócio, modelos, persistência e segurança:

```text
src/main/java/br/edu/turismo/
├── cli/          # menus e entrada/saída do terminal
├── model/        # modelos de usuário e reserva
├── repository/   # contratos, persistência H2 e importação legada
├── security/     # hash e verificação de senhas
├── service/      # regras de negócio
└── Main.java     # inicialização da aplicação

src/test/java/br/edu/turismo/
├── repository/   # testes de persistência
├── security/     # testes de proteção de senha
└── service/      # testes das regras de negócio
```

**Tecnologias:** Java 17, Maven, H2, JDBC e JUnit 5.

## 🚀 Como executar

Requisitos: JDK 17 ou superior e Maven 3.9 ou superior.

Na raiz do projeto:

```bash
mvn clean package
java -jar target/gerenciador-turismo-1.0.0.jar
```

Para armazenar o banco em outro diretório, informe-o como argumento:

```bash
java -jar target/gerenciador-turismo-1.0.0.jar ./dados
```

## 🧪 Testes

```bash
mvn test
```

Os testes cobrem autenticação e hash de senhas, regras de reserva, persistência no H2 e compatibilidade com cadastros legados.
