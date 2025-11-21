# Testes Automatizados - API PIX

Este projeto contém testes automatizados em Java com RestAssured para a API PIX.

## Pré-requisitos

- Java 11 ou superior
- Maven 3.6 ou superior
- API rodando em `http://localhost:3000`

## Estrutura do Projeto

```
src/test/java/com/example/
├── api/
│   ├── BaseTest.java                    # Classe base com configurações comuns
│   ├── TestAuthLogin.java              # Testes do endpoint /auth/login
│   ├── TestPixQrCodeCreate.java        # Testes do endpoint /pixQrCode/create
│   ├── TestPixQrCodeSimulatePayment.java  # Testes do endpoint /pixQrCode/simulate-payment
│   └── TestPixQrCodeCheck.java        # Testes do endpoint /pixQrCode/check
└── database/
    ├── DatabaseWrapper.java            # Wrapper simples para consultas SQL
    └── example/
        └── ExemploUsoDatabaseWrapper.java  # Exemplos de uso do DatabaseWrapper
```

## Como Executar os Testes

### Executar todos os testes:
```bash
mvn test
```

### Executar um teste específico:
```bash
mvn test -Dtest=TestAuthLogin
```

## Endpoints Testados

1. **POST /auth/login** - Autenticação e obtenção de token JWT
2. **POST /pixQrCode/create** - Criação de QRCode PIX
3. **POST /pixQrCode/simulate-payment** - Simulação de pagamento
4. **GET /pixQrCode/check** - Verificação de status do pagamento

## Credenciais Padrão

- Email: `admin@admin.com`
- Senha: `admin`

## Acesso ao Banco de Dados

O projeto inclui um `DatabaseWrapper` simples para executar consultas SQL diretamente no banco SQLite.

### Exemplos de Uso

```java
// Consulta simples - retorna lista de resultados
List<Map<String, Object>> usuarios = DatabaseWrapper.query(
    "SELECT * FROM users WHERE email = 'admin@admin.com'"
);

// Consulta que retorna apenas a primeira linha
Map<String, Object> qrCode = DatabaseWrapper.queryFirst(
    "SELECT * FROM pix_qr_codes WHERE status = 'PENDING' LIMIT 1"
);

// Consulta que retorna um único valor
Object count = DatabaseWrapper.querySingleValue(
    "SELECT COUNT(*) FROM pix_qr_codes WHERE status = 'PENDING'"
);

// Consulta com parâmetros preparados (mais seguro)
List<Map<String, Object>> resultados = (List<Map<String, Object>>) 
    DatabaseWrapper.executeWithParams(
        "SELECT * FROM users WHERE email = ?", 
        "admin@admin.com"
    );

// Executar UPDATE/DELETE
int linhasAfetadas = DatabaseWrapper.execute(
    "DELETE FROM pix_qr_codes WHERE id LIKE 'test-%'"
);

// Consulta com mapeamento para classe (retorna objetos tipados)
List<User> usuarios = DatabaseWrapper.query(
    "SELECT * FROM users WHERE email = 'admin@admin.com'",
    User.class
);

// Primeira linha com mapeamento
PixQRCode qrCode = DatabaseWrapper.queryFirst(
    "SELECT * FROM pix_qr_codes WHERE status = 'PENDING' LIMIT 1",
    PixQRCode.class
);

// Consulta com parâmetros + mapeamento
PixQRCode qrCode = DatabaseWrapper.queryFirstWithParams(
    "SELECT * FROM pix_qr_codes WHERE id = ?",
    PixQRCode.class,
    "pix_charabc123456789"
);
```

### Localização do Banco

O banco de dados SQLite está localizado em:
```
C:\Users\jeani\Documents\Development\SoftwareEngineer\oficinas\simple-api-pix-for-qas\db.sqlite
```

Para alterar o caminho, edite a constante `DB_PATH` na classe `DatabaseWrapper`.

