# Projeto Prático — Catálogo de Energéticos (CLI + JDBC + MySQL) ⚡

## Orientações Gerais 🚨

1. **Respeite** os nomes de pacotes, classes, atributos e métodos definidos neste guia.
2. Todas as classes de modelo devem seguir as regras de **encapsulamento** (atributos privados + getters e setters).
3. Mantenha um **construtor vazio** nas classes de domínio (`Energetico` e `EnergeticoZero`).
4. Situações inválidas ou consultas sem resultado devem ser comunicadas através de **exceptions** customizadas.
5. **Nunca coloque SQL dentro da interface CLI** (`EnergeticoCli`). Toda comunicação com o banco deve passar por `EnergeticoService` → `EnergeticoRepository`.
6. Verifique sempre se o projeto compila sem erros (`mvn clean compile`) antes de finalizar cada etapa.

## Orientações Adicionais ⚠️

1. Utilize **Java 21** e **Maven** com a dependência `com.mysql:mysql-connector-j`.
2. Para manter o cadastro rápido e amigável no terminal, o menu CLI pede apenas os dados essenciais (**Marca, Sabor, Preço e se é Zero Açúcar**) e aplica valores padrão para os campos técnicos.
3. Siga as partes na ordem abaixo para construir ou revisar o projeto passo a passo!

---

## Case: Catálogo de Energéticos 🔋

Olá caro desenvolvedor,

Você foi contratado para desenvolver um sistema em linha de comando (**CLI**) que irá ajudar na gestão e consulta de um catálogo de **bebidas energéticas**, com foco inicial nas marcas **Baly**, **Dane-se**, **Monster** e **RedBull**, persistindo os dados em um banco **MySQL** via **JDBC**.

### Estrutura de Pacotes (`src/main/java/school/sptech`)

```text
school.sptech
├── Main.java
├── cli/
│   └── EnergeticoCli.java
├── config/
│   └── ConnectionFactory.java
├── exception/
│   ├── EnergeticoInvalidoException.java
│   └── EnergeticoNaoEncontradoException.java
├── model/
│   ├── Energetico.java
│   └── EnergeticoZero.java
├── repository/
│   └── EnergeticoRepository.java
└── service/
    └── EnergeticoService.java
```

### Diagrama de Classes 📊

```mermaid
classDiagram
    class Energetico {
        -Integer id
        -String marca
        -String sabor
        -int volumeMl
        -double cafeinaMg
        -double preco
        +Energetico()
        +Energetico(String, String, int, double, double)
        +Energetico(Integer, String, String, int, double, double)
        +calcularCafeinaPor100Ml() double
        +classificarEstimulante() String
        +getTipo() String
        +obterResumo() String
    }

    class EnergeticoZero {
        -String tipoAdocante
        -int caloriasPorLata
        +EnergeticoZero()
        +EnergeticoZero(String, String, int, double, double, String, int)
        +EnergeticoZero(Integer, String, String, int, double, double, String, int)
        +getTipo() String
        +obterResumo() String
    }

    class EnergeticoInvalidoException
    class EnergeticoNaoEncontradoException

    class ConnectionFactory {
        +getConnection()$ Connection
    }

    class EnergeticoRepository {
        +inserir(Energetico) Energetico
        +listarTodos() List~Energetico~
        +buscar(String, String) List~Energetico~
    }

    class EnergeticoService {
        -EnergeticoRepository repository
        +cadastrar(Energetico) Energetico
        +listarTodos() List~Energetico~
        +buscar(String, String) List~Energetico~
    }

    class EnergeticoCli {
        -EnergeticoService service
        -Scanner scanner
        +iniciar() void
    }

    Energetico <|-- EnergeticoZero : herança
    EnergeticoService --> EnergeticoRepository : utiliza
    EnergeticoService ..> EnergeticoInvalidoException : lança
    EnergeticoService ..> EnergeticoNaoEncontradoException : lança
    EnergeticoRepository ..> ConnectionFactory : obtém conexão
    EnergeticoRepository ..> Energetico : persiste / mapeia
    EnergeticoRepository ..> EnergeticoZero : instancia se ZERO
    EnergeticoCli --> EnergeticoService : consome
```

---

## Parte 1 — Exceções e Modelo de Domínio (POO) 🧱

### Exceptions (pacote `school.sptech.exception`)

Crie as exceptions conforme a tabela abaixo, ambas recebendo uma `String mensagem` no construtor:

| Exception | Tipo | Quando lançar |
|---|---|---|
| `EnergeticoInvalidoException` | **unchecked** (`RuntimeException`) | Quando algum atributo obrigatório ou número for inválido |
| `EnergeticoNaoEncontradoException` | **unchecked** (`RuntimeException`) | Quando uma busca no banco não retornar nenhum energético |

### Classe `Energetico` (pacote `school.sptech.model`)

Superclasse que representa um energético tradicional.

#### Atributos privados
- `Integer id`
- `String marca`
- `String sabor`
- `int volumeMl`
- `double cafeinaMg`
- `double preco`

#### Construtores
- `Energetico()` (vazio)
- `Energetico(String marca, String sabor, int volumeMl, double cafeinaMg, double preco)`
- `Energetico(Integer id, String marca, String sabor, int volumeMl, double cafeinaMg, double preco)`

> Dica: delegue a atribuição para os **setters** dentro dos construtores para garantir que as validações sempre sejam aplicadas!

#### Validações nos Setters
- `setId(Integer id)`: se não for `null`, deve ser `> 0`.
- `setMarca(String marca)` e `setSabor(String sabor)`: não podem ser `null` nem vazios (`trim().isEmpty()`).
- `setVolumeMl(int volumeMl)`: deve ser `> 0`.
- `setCafeinaMg(double cafeinaMg)`: não pode ser negativo (`< 0`).
- `setPreco(double preco)`: deve ser `> 0`.
- Em qualquer violação, lance `EnergeticoInvalidoException`.

#### Métodos de Domínio
- `double calcularCafeinaPor100Ml()`
  - Retorna `(cafeinaMg / volumeMl) * 100.0` (retorne `0.0` se `volumeMl <= 0` para evitar divisão por zero).
- `String classificarEstimulante()`
  - Baseado na concentração de cafeína por 100 ml:
    - `< 25.0` → `"Leve"`
    - `<= 35.0` → `"Moderado"`
    - `> 35.0` → `"Intenso"`
- `String getTipo()`
  - Retorna `"PADRAO"`.
- `String obterResumo()`
  - Retorna um texto formatado com marca, sabor, volume, cafeína, classificação estimulante e preço.

### Classe `EnergeticoZero` (pacote `school.sptech.model`)

Subclasse que herda de `Energetico` (`extends Energetico`) para representar bebidas zero açúcar.

#### Novos atributos privados
- `String tipoAdocante`
- `int caloriasPorLata`

#### Construtores
- `EnergeticoZero()` (chamando `super()`)
- `EnergeticoZero(String marca, String sabor, int volumeMl, double cafeinaMg, double preco, String tipoAdocante, int caloriasPorLata)`
- `EnergeticoZero(Integer id, String marca, String sabor, int volumeMl, double cafeinaMg, double preco, String tipoAdocante, int caloriasPorLata)`

> Ambos os construtores parametrizados devem chamar `super(...)` e validar os novos campos via setters (`tipoAdocante` não vazio e `caloriasPorLata >= 0`).

#### Métodos Sobrescritos (`@Override`)
- `@Override public String getTipo()` → retorna `"ZERO"`.
- `@Override public String obterResumo()` → chama `super.obterResumo()` e concatena os dados de adoçante e calorias por lata.

---

## Parte 2 — Banco de Dados MySQL e Persistência (JDBC) 🗄️

### Script SQL (`database/schema.sql`)

O arquivo [database/schema.sql](database/schema.sql) cria:
1. O banco `energeticos_db`.
2. A tabela `energeticos` suportando registros `'PADRAO'` e `'ZERO'` (`tipo_adocante` e `calorias_por_lata` opcionais/nulos para tradicionais).
3. Os **8 registros iniciais** das marcas **Baly**, **Dane-se**, **Monster** e **RedBull** (1 versão tradicional e 1 versão zero de cada).

Para executar o script no seu MySQL local:

```powershell
Get-Content -Raw "database\schema.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --default-character-set=utf8mb4
```

### Classe `ConnectionFactory` (pacote `school.sptech.config`)

- Centraliza `DEFAULT_URL`, `DEFAULT_USER` e `DEFAULT_PASSWORD`.
- Permite sobrescrever via variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`).
- Expõe `public static Connection getConnection() throws SQLException` para uso com `try-with-resources`.

### Classe `EnergeticoRepository` (pacote `school.sptech.repository`)

Implemente os métodos abaixo usando **`PreparedStatement`** e **`try-with-resources`**:

- `Energetico inserir(Energetico energetico)`
  - Verifica se `energetico instanceof EnergeticoZero`:
    - Se sim: grava `tipo = 'ZERO'`, `tipo_adocante` e `calorias_por_lata`.
    - Se não: grava `tipo = 'PADRAO'` e envia `NULL` (`ps.setNull(...)`) para as colunas exclusivas.
  - Recupera o `id` gerado via `Statement.RETURN_GENERATED_KEYS`.
- `List<Energetico> listarTodos()`
  - Retorna todos os registros ordenados por `id`.
- `List<Energetico> buscar(String termo, String tipoFiltro)`
  - Filtra por `LOWER(marca) LIKE ? OR LOWER(sabor) LIKE ?` quando houver termo, e por `tipo = ?` quando o filtro for `'PADRAO'` ou `'ZERO'`.
- Método auxiliar `mapearResultSet(ResultSet rs)`:
  - Lê a coluna `tipo`: se for `'ZERO'`, instancia **`EnergeticoZero`**; caso contrário, instancia **`Energetico`**.

---

## Parte 3 — Service, Menu CLI e Execução 💻

### Classe `EnergeticoService` (pacote `school.sptech.service`)

- `cadastrar(Energetico energetico)`: valida todos os campos obrigatórios (disparando `EnergeticoInvalidoException`) antes de chamar `repository.inserir(...)`.
- `listarTodos()`: delega ao repositório.
- `buscar(String termo, String tipoFiltro)`:
  - Converte `"TRADICIONAL"` → `"PADRAO"`, `"ZERO"` → `"ZERO"`, `"TODOS"` → sem filtro de tipo.
  - Caso a lista retornada seja vazia, lança `EnergeticoNaoEncontradoException`.

### Classe `EnergeticoCli` (pacote `school.sptech.cli`) e `Main`

Menu interativo no terminal com `Scanner`:
1. **Listar todos os energéticos** (exibição em tabela formatada no console).
2. **Consultar por marca ou termo** — atalhos prontos para **Baly**, **Dane-se**, **Monster**, **RedBull** ou busca livre por termo.
3. **Filtrar por tipo** (`TODOS`, `TRADICIONAL`, `ZERO`).
4. **Cadastrar novo energético (rápido)** — solicita apenas:
   - **Marca**
   - **Sabor**
   - **Preço (R$)**
   - **É Zero Açúcar? (S/N)**
   - Valores padrão aplicados automaticamente: `473 ml`, `150.0 mg` de cafeína (e para Zero: `"Sucralose"`, `0 kcal`).
0. **Sair**.

### Como Compilar e Rodar 🚀

Dentro da pasta `energeticos-app`:

```bash
# 1. Compilar o projeto
mvn clean compile

# 2. Rodar o sistema no terminal (CLI)
mvn exec:java
```

*(Também é possível executar a classe `school.sptech.Main` diretamente pelo botão Run do IntelliJ IDEA).*

---

## Code Snippets 💡

### 1. Polimorfismo ao mapear do banco (`instanceof` / verificação de tipo)

```java
if ("ZERO".equalsIgnoreCase(tipo)) {
    return new EnergeticoZero(id, marca, sabor, volumeMl, cafeinaMg, preco, tipoAdocante, caloriasPorLata);
}
return new Energetico(id, marca, sabor, volumeMl, cafeinaMg, preco);
```

### 2. Conexão segura com `try-with-resources`

```java
try (Connection conn = ConnectionFactory.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        lista.add(mapearResultSet(rs));
    }
}
```

### 3. Pattern variable com `EnergeticoZero`

```java
if (energetico instanceof EnergeticoZero zero) {
    System.out.println("Adoçante: " + zero.getTipoAdocante());
}
```

---

## Roteiro de Commits no GitHub 📝

Ao subir o projeto no seu repositório, faça commits pequenos e descritivos a cada etapa concluída:

```bash
git init
git add .gitignore pom.xml
git commit -m "Configura projeto Maven com Java 21 e driver MySQL"

git add src/main/java/school/sptech/exception src/main/java/school/sptech/model
git commit -m "Cria classes de modelo Energetico e EnergeticoZero e excecoes customizadas"

git add database/schema.sql src/main/java/school/sptech/config/ConnectionFactory.java
git commit -m "Cria script SQL do banco com as marcas iniciais e fabrica de conexao JDBC"

git add src/main/java/school/sptech/repository/EnergeticoRepository.java
git commit -m "Implementa persistencia JDBC com PreparedStatement para inserir, listar e buscar"

git add src/main/java/school/sptech/service/EnergeticoService.java src/main/java/school/sptech/cli/EnergeticoCli.java src/main/java/school/sptech/Main.java
git commit -m "Adiciona validacoes no service e menu CLI com consulta por marca e cadastro simples"

git add README.md
git commit -m "Adiciona documentacao do projeto, diagrama de classes e roteiro de execucao"
```
