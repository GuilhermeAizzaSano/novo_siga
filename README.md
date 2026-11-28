# Novo SIGA — Recursos de Encontrabilidade em Projetos Web

> **Curso:** Tecnologia em Sistemas para Internet (FATEC Jales)  
> **Disciplina:** Projeto de Encontrabilidade  
> **Avaliação Final:** Implementação de Recursos de Encontrabilidade em Aplicação Web

---

## 1. Descrição do Projeto

O **Novo SIGA** é uma aplicação Web desenvolvida em **Spring Boot** com **Thymeleaf** e **PostgreSQL** voltada à gestão acadêmica e ao catálogo de produtos/pedidos institucionais (contendo cadastro de produtos com imagem e valor, além de módulo de pedidos com carrinho de itens, cálculo de subtotais e totalizador).

Para a **Avaliação Final de Projeto de Encontrabilidade**, todas as listagens do sistema (**Produtos, Alunos, Professores, Cursos, Disciplinas e Pedidos**) foram evoluídas de consultas estáticas (`findAll()`) para uma experiência completa de localização de registros, integrando **quatro recursos de encontrabilidade** (superando o mínimo de dois exigidos no enunciado):

1. **Campo de Pesquisa** (busca por palavras-chave em múltiplos atributos).
2. **Filtros de Pesquisa** (refinamento cumulativo específico por módulo).
3. **Sugestões de Busca / Autocomplete** (sugestões em tempo real enquanto o usuário digita).
4. **Sitemap — Mapa do Site** (página navegável `/sitemap` e feed padrão `/sitemap.xml` para motores de busca).

---

## 2. Integrantes da Equipe

- **Guilherme Aizza Sano**
- **Arthur Valerio Prado**
- **Repositório:** https://github.com/GuilhermeAizzaSano/novo_siga

---

## 3. Tecnologias Utilizadas

### Backend
- **Java 17** (incluindo `record` nativo para DTO imutável)
- **Spring Boot 3.4.3** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-thymeleaf`)
- **Hibernate 6 / Spring Data JPA** (`JpaSpecificationExecutor` + projeção JPQL)
- **PostgreSQL** (driver JDBC `org.postgresql:postgresql`)
- **Lombok** (entidades JPA)

### Frontend
- **Thymeleaf** (renderização server-side com layout compartilhado em `layout/base.html`)
- **Tailwind CSS** (CDN, tema dark institucional)
- **Phosphor Icons** (ícones vetoriais)
- **JavaScript Vanilla (ES6+)** (`Fetch API`, `AbortController`, manipulação segura do DOM, navegação por teclado)

### Testes e Qualidade
- **JUnit 5**
- **Mockito** (`ProdutoServiceTest`)
- **Spring MockMvc / `@WebMvcTest`** (`ProdutoControllerTest`)

---

## 4. Recursos de Encontrabilidade Implementados

### 4.1. Recurso 1 — Campo de Pesquisa por Palavras-Chave
- **Como funciona:** Na tela `/produtos/listar`, o usuário informa qualquer termo no campo de pesquisa (`termo`). Ao submeter (`GET /produtos/listar?termo=...`), o backend realiza uma consulta *case-insensitive* (`LOWER(...) LIKE '%termo%'`) simultaneamente nos campos **`descricao`**, **`marca`** e **`modelo`** da entidade `Produto`.
- **Contribuição para a encontrabilidade:** Permite localizar rapidamente um produto específico mesmo que o usuário lembre apenas parte do nome, da marca ou do código do modelo, mantendo a URL compartilhável com os parâmetros da busca e exibindo o contador dinâmico de resultados.

### 4.2. Recurso 3 — Filtros de Pesquisa (Marca e Faixa de Preço)
- **Como funciona:** Ao lado do campo de pesquisa, o catálogo oferece:
  - **Filtro por Marca (`marca`):** caixa de seleção populada dinamicamente com as marcas distintas reais cadastradas no banco (`SELECT DISTINCT p.marca ... ORDER BY p.marca ASC`).
  - **Filtro por Faixa de Preço (`minPreco` e `maxPreco`):** inputs numéricos para definir limite mínimo e/ou máximo em reais (`R$`).
  - **Combinação cumulativa e limpeza:** os filtros funcionam de forma combinada entre si e com o termo de pesquisa (`GET /produtos/listar?termo=note&marca=Dell&minPreco=2000&maxPreco=5000`), preservando os valores selecionados nos campos e exibindo o botão **Limpar** sempre que houver algum filtro ativo.
- **Contribuição para a encontrabilidade:** Atende usuários em navegação exploratória que possuem restrição de orçamento ou preferência por determinada marca, reduzindo a carga cognitiva sobre a tabela completa.

### 4.3. Recurso 8 — Sugestões de Busca (Autocomplete em Tempo Real)
- **Como funciona:** A partir de **2 caracteres digitados** no campo de pesquisa, o frontend aguarda um intervalo de `debounce` de **250ms** e consulta de forma assíncrona o endpoint REST dedicado `GET /produtos/sugestoes?termo=...`. O servidor retorna em JSON até **5 produtos** correspondentes (`ProdutoSugestaoDTO`), renderizados em um dropdown com **miniatura do produto** (ou ícone fallback), **descrição**, **marca/modelo** e **preço formatado em BRL**.
- **Interação:** Suporta seleção por clique (`mousedown`) ou teclado (`ArrowDown`, `ArrowUp`, `Enter`, `Escape`). Ao escolher uma sugestão, o campo é preenchido e a filtragem é executada imediatamente. Se nenhum item corresponder, o dropdown informa *"Nenhuma sugestão encontrada."*.
- **Contribuição para a encontrabilidade:** Antecipa resultados antes mesmo do recarregamento da página, reduz erros de digitação e acelera drasticamente o tempo até a localização do item desejado.

### 4.4. Recurso 10 — Sitemap (Mapa do Site HTML e XML)
- **Como funciona:** Disponibiliza a página `/sitemap` (acessível pelo menu lateral e pelo rodapé de todas as telas) exibindo todas as rotas do portal organizadas em três blocos (**Gestão Acadêmica**, **Catálogo e Pedidos** e **Relatórios e Portal**), além do endpoint `/sitemap.xml` no protocolo Sitemaps 0.9 (`application/xml`) para indexadores.
- **Contribuição para a encontrabilidade:** Oferece visão global imediata de toda a arquitetura de informação do sistema, facilitando a descoberta de páginas internas tanto por usuários humanos quanto por buscadores.

### 4.5. Cobertura em Todos os Módulos do Sistema
Além de **Produtos** (utilizado como exemplo principal nos slides de apresentação), o mesmo padrão de **Campo de Pesquisa + Filtros Dinâmicos + Sugestões de Busca (Autocomplete)** foi implementado em todas as entidades do sistema:

- **Produtos (`/produtos/listar` e `/produtos/sugestoes`):** pesquisa em `descricao`, `marca` e `modelo`; filtros por `marca` e faixa de preço (`minPreco`/`maxPreco`).
- **Alunos (`/alunos/listar` e `/alunos/sugestoes`):** pesquisa em `nomeAluno`, `cpfAluno` e `cidadeAluno`; filtros por `cursoId` e `estado` (UF); sugestões com miniatura via `/alunos/foto/{id}` sem trafegar `@Lob`.
- **Professores (`/professores/listar` e `/professores/sugestoes`):** pesquisa em `nomeProfessor`, `cpfProfessor` e `graduacaoProfessor`; filtro dinâmico por `graduacao`.
- **Cursos (`/cursos/listar` e `/cursos/sugestoes`):** pesquisa em `nomeCurso` e `descricaoCurso`; filtro por faixa de carga horária (`minCarga`/`maxCarga`).
- **Disciplinas (`/disciplinas/listar` e `/disciplinas/sugestoes`):** pesquisa em `nomeDisciplina` e `siglaDisciplina`; filtros por `cursoId`, `professorId` e carga horária (`minCarga`/`maxCarga`).
- **Pedidos (`/pedidos/listar` e `/pedidos/sugestoes`):** pesquisa por nome/CPF do aluno; filtros por período (`dataInicio`/`dataFim`) e faixa de valor (`minTotal`/`maxTotal`).

---

## 5. Justificativas de Design e Decisões Arquiteturais

Cada escolha técnica foi tomada visando **simplicidade, ausência de boilerplate, integridade com PostgreSQL e foco real em encontrabilidade**:

1. **Combo 1 + 3 + 8 sem migração destrutiva do banco:**
   - A entidade `Produto` já possuía `descricao`, `marca`, `modelo`, `valor` (`BigDecimal`) e `imagem` (`@Lob`). Escolher Pesquisa + Filtros + Sugestões entregou cobertura completa (busca direta, exploratória e assistida) aproveitando 100% do schema existente, sem risco de quebrar cadastros ou o módulo de Pedidos.
2. **`JpaSpecificationExecutor<Produto>` em vez de JPQL estática com `:param IS NULL`:**
   - No **Hibernate 6 + PostgreSQL**, passar parâmetros `null` em expressões como `(:termo IS NULL OR LOWER(p.descricao) LIKE ...)` provoca erros de inferência de tipo (`function lower(bytea) does not exist`).
   - Com `Specification<Produto>` montada dinamicamente em `ProdutoService.buscarComFiltros()`, o SQL gerado contém **apenas as cláusulas `WHERE` dos filtros efetivamente preenchidos**, garantindo consultas limpas, performáticas e fáceis de inspecionar nos logs SQL.
3. **Java `record ProdutoSugestaoDTO` com projeção JPQL direta:**
   - A entidade `Produto` armazena imagens como `@Lob byte[]`. Serializar a entidade diretamente no endpoint `/produtos/sugestoes` trafegaria megabytes desnecessários em cada tecla digitada.
   - A projeção `SELECT new com.novosiga.novosiga.dto.ProdutoSugestaoDTO(..., CASE WHEN p.imagem IS NOT NULL THEN true ELSE false END)` retorna apenas metadados leves e um booleano `temImagem`, utilizando `record` nativo do Java 17 (zero boilerplate de getters/construtores).
4. **`@Transactional(readOnly = true)` nas leituras do `ProdutoService`:**
   - Como `spring.jpa.open-in-view=false` está ativo em `application.properties` e `Produto.imagem` usa `@Lob` (Large Object / `oid` no PostgreSQL), manter transações read-only explícitas previne falhas de acesso a LOBs em modo `auto-commit`.
5. **Resiliência de UX e segurança no cliente e no servidor:**
   - **Faixa de preço invertida:** se o usuário informar `minPreco > maxPreco` (ex.: mínimo `500` e máximo `100`), o `ProdutoService` inverte automaticamente os limites para `[100, 500]` em vez de retornar uma tela vazia confusa. Valores negativos são descartados.
   - **Prevenção de race conditions e XSS:** o script do autocomplete usa `debounce` (250ms) + `AbortController` para descartar respostas obsoletas de requisições anteriores e constrói os elementos do dropdown exclusivamente com `document.createElement` e `textContent` (sem `innerHTML`).
   - **Empty state contextual:** a interface distingue explicitamente *"Nenhum produto cadastrado"* (base vazia) de *"Nenhum produto encontrado para os filtros aplicados"* (com link direto para limpar filtros).

---

## 6. Estrutura Principal dos Arquivos Envolvidos

```text
src/
├── main/
│   ├── java/com/novosiga/novosiga/
│   │   ├── dto/ProdutoSugestaoDTO.java          # Record leve para JSON do autocomplete
│   │   ├── entity/Produto.java                  # Entidade JPA (descricao, marca, modelo, valor, imagem)
│   │   ├── repository/ProdutoRepository.java    # JpaSpecificationExecutor + marcas distintas + projeção JPQL
│   │   ├── service/ProdutoService.java          # Regras de filtro dinâmico, inversão min/max e sugestões
│   │   └── controller/ProdutoController.java    # GET /produtos/listar e GET /produtos/sugestoes
│   └── resources/
│       ├── application.properties               # Configuração PostgreSQL, JPA e Thymeleaf
│       └── templates/produto/listarProdutos.html # Barra de pesquisa, filtros, dropdown autocomplete e tabela
└── test/
    └── java/com/novosiga/novosiga/
        ├── service/ProdutoServiceTest.java      # Testes unitários (Mockito) das regras de negócio
        └── controller/ProdutoControllerTest.java # Testes de slice MVC (@WebMvcTest) de rotas, JSON e HTML
```

---

## 7. Como Executar a Aplicação

### Pré-requisitos
- **Java JDK 17+** instalado (`java -version`)
- **PostgreSQL** rodando localmente na porta `5432`

### Passo 1: Criar o banco de dados no PostgreSQL
Crie o banco `db_novosiga` (as tabelas são criadas/atualizadas automaticamente pelo Hibernate via `spring.jpa.hibernate.ddl-auto=update`):

```sql
CREATE DATABASE db_novosiga;
```

Caso suas credenciais do PostgreSQL sejam diferentes do padrão (`postgres` / `123456`), ajuste o arquivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/db_novosiga
spring.datasource.username=postgres
spring.datasource.password=123456
```

### Passo 2: Iniciar o servidor Spring Boot
No diretório raiz do projeto, execute via Maven Wrapper:

- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw spring-boot:run
  ```

### Passo 3: Acessar no navegador
Ao iniciar o sistema pela primeira vez, um usuário administrador padrão é criado automaticamente no PostgreSQL (com senha criptografada via BCrypt):
- **Login:** `admin`
- **Senha:** `admin`

Principais rotas:
- **Tela de Login:** `http://localhost:8080/login`
- **Portal inicial:** `http://localhost:8080/novosiga`
- **Catálogo de Produtos (com Pesquisa, Filtros e Sugestões):** `http://localhost:8080/produtos/listar`
- **Cadastro de Produtos:** `http://localhost:8080/produtos/criar`
- **Endpoint REST de Sugestões (JSON):** `http://localhost:8080/produtos/sugestoes?termo=note`
- **Mapa do Site (HTML e XML):** `http://localhost:8080/sitemap` e `http://localhost:8080/sitemap.xml`

---

## 8. Executando os Testes Automatizados

Os testes unitários (`ProdutoServiceTest`) e os testes de camada Web/Thymeleaf (`ProdutoControllerTest`) utilizam mocks isolados e podem ser executados **sem precisar do PostgreSQL ativo**:

- **Windows (PowerShell):**
  ```powershell
  .\mvnw.cmd test "-Dtest=ProdutoServiceTest,ProdutoControllerTest,ModulosEncontrabilidadeControllerTest,NovoSigaControllerTest"
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw test -Dtest=ProdutoServiceTest,ProdutoControllerTest,ModulosEncontrabilidadeControllerTest,NovoSigaControllerTest
  ```

Resultado esperado: **15 testes executados, 0 falhas, 0 erros** (ou **16 testes** rodando `.\mvnw.cmd test` completo com o PostgreSQL ativo), validando:
- Corte de termos com menos de 2 caracteres e normalização/limite de 5 resultados nas sugestões.
- Listagem de marcas distintas.
- Inversão automática de `minPreco > maxPreco` na `Specification`.
- Rotas `GET /produtos/listar` (com e sem filtros), `GET /produtos/sugestoes` (JSON) e renderização HTML da barra de busca, filtros e empty state contextual.
