# Conectar o frontend ao backend (Spring Boot) no IntelliJ

> **⚠️ Guia histórico — backend removido.**
> O backend Java antigo (controllers, models, repositories, services, JDBC/MySQL e a cópia legada `backend/WorkTable/`) foi excluído. Hoje o backend é apenas um esqueleto Spring Boot com `GET /teste` e `GET /api/status`.
> Este documento descreve a implementação antiga e serve como referência para reconstruir a API; os caminhos de arquivos citados abaixo **não existem mais**. Para subir o esqueleto atual, veja a seção **Backend** do `README.md`.

Guia passo a passo para ligar o frontend vanilla-JS ao backend Java/Spring Boot, usando como exemplo o fluxo **criar tarefa**.

> **Situação atual do projeto**
>
> - O backend só expõe `GET /teste` (`backend/src/main/java/org/example/worktable/controller/TestController.java`).
> - O frontend não faz nenhum `fetch`: as tarefas existem apenas na tela e somem ao recarregar.
> - Não há configuração de CORS. O frontend roda em `http://localhost:8000` e o backend em `http://localhost:8080`.
> - O banco é acessado por JDBC puro (`ConnectionFactory`), não por JPA.
> - O login (`/login`) ainda é apenas visual.

Fluxo final deste guia:

```text
index.html (localhost:8000)
   └─ box-factory.js  ->  criarTarefaPersistida()
          └─ api.js    ->  POST http://localhost:8080/tarefas
                                └─ TarefaController
                                     └─ ServiceTarefa
                                          └─ TarefaRepo (JDBC)
                                               └─ MySQL tarefa_db.TAREFAS
```

---

## 1. Suba o banco MySQL

O repositório ativo usa a tabela **`TAREFAS`** com as colunas **`NOME`** e **`NOTES`**:

```java
// backend/src/main/java/org/example/worktable/repository/tarefas/TarefaRepo.java
"INSERT INTO TAREFAS (NOME,NOTES) VALUES(?,?)"
```

1. Inicie o MySQL (porta `3306`).
2. Abra o MySQL Workbench, DBeaver ou o Database tool window do IntelliJ.
3. Verifique o que já existe antes de alterar qualquer coisa:

```sql
SHOW DATABASES;
USE tarefa_db;
SHOW TABLES;
SHOW COLUMNS FROM TAREFAS;
```

4. Se a tabela ainda não existir, crie uma compatível com o repositório:

```sql
CREATE DATABASE IF NOT EXISTS tarefa_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tarefa_db;

CREATE TABLE IF NOT EXISTS TAREFAS (
  box_id    BIGINT       NOT NULL AUTO_INCREMENT,
  NOME  VARCHAR(255) NOT NULL,
  NOTES TEXT         NULL,
  PRIMARY KEY (box_id)
);
```

> **Atenção:** o arquivo `backend/WorkTable/src/main/resources/db/migration/V1__Criar_Tabelas.sql` é de uma cópia antiga e usa `TAREFA`/`NOME_TAREFA`. Ele **não** está no classpath da aplicação ativa. Não rode essa migration sem antes conferir o schema real; o código Java atual espera `TAREFAS`/`NOME`/`NOTES`.

5. Confira as credenciais em `backend/src/main/java/org/example/connection/ConnectionFactory.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/tarefa_db";
private static final String USER = "root";
private static final String PASSWORD = "Matheus.melo58";
```

Se o seu MySQL usar outra senha/porta, ajuste aqui. (O ideal, mais para frente, é mover isso para `application.properties` ou variáveis de ambiente — a senha não deveria ficar no Git.)

---

## 2. Abra e rode o backend no IntelliJ

1. Abra no IntelliJ a pasta `backend` (ou abra a raiz do repositório e importe o Maven `backend/pom.xml`).
2. Confirme o JDK em **File > Project Structure > Project**:
   - SDK: **21**
   - Language level: **21**
3. Aguarde o Maven baixar as dependências.
4. Rode a classe:

```text
backend/src/main/java/org/example/worktable/WorkTableApplication.java
```

Clique na seta verde ao lado de `main` ou use a run configuration Spring Boot gerada pelo IntelliJ.

5. No console deve aparecer algo como:

```text
Tomcat started on port 8080
Started WorkTableApplication
```

Alternativa por terminal, dentro de `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

> No IntelliJ, o `spring-boot-devtools` (já está no `pom.xml`) costuma reiniciar a aplicação ao salvar arquivos Java. Mesmo assim, depois de criar o controller, confirme no console que o restart aconteceu.

---

## 3. Teste o endpoint que já existe

Com o backend rodando, abra no navegador:

```text
http://localhost:8080/teste
```

Resposta esperada:

```text
Spring Boot funcionando!
```

Se isso não funcionar, pare aqui e resolva a subida do backend antes de seguir.

---

## 4. Libere o CORS

Como o frontend é servido por outra origem (`localhost:8000`), o navegador vai bloquear o `POST` sem os cabeçalhos de CORS.

A forma mais simples é anotar o controller com `@CrossOrigin`. A configuração abaixo permite qualquer origem **sem cookies**; é adequada para este momento de desenvolvimento:

```java
@CrossOrigin(origins = "*")
```

> Se no futuro o login passar a usar cookies/credenciais, troque `"*"` por origens explícitas (`http://localhost:8000`, `http://127.0.0.1:8000`) e configure `allowCredentials`.

---

## 5. Crie o endpoint `POST /tarefas`

Crie o arquivo:

```text
backend/src/main/java/org/example/worktable/controller/TarefaController.java
```

Conteúdo:

```java
package org.example.worktable.controller;

import org.example.worktable.model.Tarefa;
import org.example.worktable.service.ServiceTarefa;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;

@RestController
@RequestMapping("/tarefas")
@CrossOrigin(origins = "*")
public class TarefaController {

    private final ServiceTarefa service;

    public TarefaController(ServiceTarefa service) {
        this.service = service;
    }

    // DTO de entrada: evita desserializar direto o model Task
    public record CriarTarefaRequest(String nome, String notes) {
    }

    // DTO de saída: devolve só o que o frontend precisa
    public record TarefaResponse(Long id, String nome, String notes) {
    }

    public record ErroResponse(String mensagem) {
    }

    @PostMapping
    public ResponseEntity<Object> criar(@RequestBody CriarTarefaRequest request) {
        try {
            Tarefa tarefa = service.createTarefa(request.nome(), request.notes());

            TarefaResponse resposta = new TarefaResponse(
                    tarefa.getId(),
                    tarefa.getNome(),
                    tarefa.getNotes()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(resposta);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ErroResponse(e.getMessage()));

        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErroResponse("Erro ao salvar a tarefa no banco."));
        }
    }
}
```

### Por que usar DTOs em vez de receber `Task` direto?

O model `Task` atual:

- tem construtor privado e só é criado pelo builder;
- não tem setters para `notes`, `date` nem `concluido`;
- tem um enum `Concluido` privado.

Isso atrapalha a desserialização do Jackson (`@RequestBody Tarefa`). Os records `CriarTarefaRequest`/`TarefaResponse` mantêm o model intacto e deixam o contrato da API explícito.

### Contrato da API

| Item | Valor |
|---|---|
| Método | `POST` |
| URL | `http://localhost:8080/tarefas` |
| Header | `Content-Type: application/json` |
| Corpo | `{"nome": "Revisar protótipo", "notes": ""}` |
| Sucesso | `201 Created` + `{"id": 1, "nome": "Revisar protótipo", "notes": ""}` |
| Erro de validação | `400 Bad Request` + `{"mensagem": "..."}` |
| Erro de banco | `500 Internal Server Error` + `{"mensagem": "..."}` |

---

## 6. Ajuste a validação de `notes` no service

Hoje `ServiceTarefa.createTarefa` rejeita `notes` vazio:

```java
// backend/src/main/java/org/example/worktable/service/ServiceTarefa.java
if (notes == null || notes.isBlank()) {
    throw new IllegalArgumentException("O notes da tarefa não pode ser vazio.");
}
```

Como o campo de criação do frontend só pede o título (a descrição é preenchida depois), envie `notes` vazio e **torne a descrição opcional**. Substitua o bloco acima por:

```java
if (notes == null) {
    notes = "";
}
```

Mantenha a validação do nome:

```java
if (nome == null || nome.isBlank()) {
    throw new IllegalArgumentException("O nome da tarefa não pode ser vazio.");
}
```

> Alternativa sem mexer no service: enviar `"notes": "Sem descrição"` no frontend. Funciona, mas polui o dado. Preferir deixar `notes` opcional.

---

## 7. Teste a API isoladamente

Antes de ligar o frontend, teste com o **HTTP Client do IntelliJ** (crie o arquivo `backend/http/tarefas.http`):

```http
### Health check
GET http://localhost:8080/teste

### Criar tarefa
POST http://localhost:8080/tarefas
Content-Type: application/json

{
  "nome": "Revisar protótipo",
  "notes": ""
}
```

Ou pelo PowerShell (mais confiável no Windows PowerShell 5.1, que costuma bagunçar aspas ao chamar `curl.exe`):

```powershell
$corpo = @{ nome = "Revisar protótipo"; notes = "" } | ConvertTo-Json

Invoke-RestMethod -Uri http://localhost:8080/tarefas `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body $corpo
```

> Se preferir `curl`, use `curl.exe` (e não apenas `curl`, que é alias de `Invoke-WebRequest`) e envie o JSON a partir de um arquivo para evitar problemas de aspas: `curl.exe -i -X POST http://localhost:8080/tarefas -H "Content-Type: application/json" --data-binary "@tarefa.json"`.

Resposta esperada:

```http
HTTP/1.1 201 Created
Content-Type: application/json

{"id":1,"nome":"Revisar protótipo","notes":""}
```

Confirme no banco:

```sql
SELECT * FROM TAREFAS;
```

Teste também o preflight de CORS:

```powershell
curl.exe -i -X OPTIONS http://localhost:8080/tarefas `
  -H "Origin: http://localhost:8000" `
  -H "Access-Control-Request-Method: POST" `
  -H "Access-Control-Request-Headers: content-type"
```

A resposta deve conter `Access-Control-Allow-Origin`.

---

## 8. Conecte o frontend

O fluxo de criação real da tela principal está em:

- `frontend/HTML_Pagina/Scripts/box-factory.js` → função `adicionarTarefa()`;
- `frontend/HTML_Pagina/Scripts/task-manager.js` → função `criarTarefa(titulo, lista)`.

A estratégia é **otimista**: a tarefa aparece na tela imediatamente e o `POST` é feito em seguida. Se o backend falhar, a tarefa continua visível, marcada como erro, e o motivo vai para o console.

### 8.1. Crie `Scripts/api.js`

Novo arquivo:

```text
frontend/HTML_Pagina/Scripts/api.js
```

```js
// Camada única de acesso ao backend.
const API_URL = 'http://localhost:8080';

async function apiFetch(caminho, opcoes = {}) {
    const resposta = await fetch(`${API_URL}${caminho}`, opcoes);

    if (!resposta.ok) {
        let mensagem = `Erro HTTP ${resposta.status}`;

        try {
            const corpo = await resposta.json();
            if (corpo && corpo.mensagem) mensagem = corpo.mensagem;
        } catch (_) {
            // resposta sem JSON: mantém a mensagem padrão
        }

        throw new Error(mensagem);
    }

    if (resposta.status === 204) return null;
    return resposta.json();
}

function criarTarefaNoBackend(nome, notes = '') {
    return apiFetch('/tarefas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome, notes })
    });
}
```

### 8.2. Carregue `api.js` antes de `task-manager.js`

Em `frontend/HTML_Pagina/index.html`, no final do arquivo:

```html
<script src="Scripts/api.js"></script>
<script src="Scripts/task-manager.js"></script>
<script src="Scripts/box-interactions.js"></script>
<script src="Scripts/box-factory.js"></script>
<script src="Scripts/auth-dialog.js"></script>
<script src="Scripts/folder-manager.js"></script>
```

> A ordem importa: os scripts são clássicos (não são módulos ES) e compartilham o escopo global. `box-factory.js` chama funções definidas em `task-manager.js`.

### 8.3. Faça `criarTarefa` devolver o `<li>`

Em `frontend/HTML_Pagina/Scripts/task-manager.js`, faça duas alterações na função `criarTarefa`:

```diff
 function criarTarefa(titulo, lista) {
     titulo = titulo.trim();
-    if (titulo === '') return;
+    if (titulo === '') return null;
 
     const tarefa = modeloTarefa.content.cloneNode(true);
     const li = tarefa.querySelector('li');
@@
 
     adicionarTarefaNaLista(tarefa, lista);
+    return li;
 }
```

As mudanças são:

- `return;` virou `return null;`;
- foi adicionado `return li;` no final (o `li` já existe no início da função).

### 8.4. Adicione a função que persiste

Ainda em `task-manager.js`, logo depois de `criarTarefa` (ou no final do arquivo):

```js
async function criarTarefaPersistida(titulo, lista, notes = '') {
    const li = criarTarefa(titulo, lista);
    if (!li) return null;

    try {
        const tarefaSalva = await criarTarefaNoBackend(titulo, notes);

        // Guarda o box_id do banco para futuras ações (editar, concluir, excluir)
        li.dataset.tarefaId = String(tarefaSalva.id);

        return tarefaSalva;
    } catch (erro) {
        li.classList.add('tarefaComErro');
        li.title = `Não foi possível salvar no servidor: ${erro.message}`;
        console.error('Erro ao criar tarefa no backend:', erro);
        return null;
    }
}
```

### 8.5. Atualize o ponto de criação em `box-factory.js`

Em `frontend/HTML_Pagina/Scripts/box-factory.js`, troque:

```js
function adicionarTarefa() {
    criarTarefa(inputTarefa.value, lista);
    inputTarefa.value = '';
}
```

por:

```js
async function adicionarTarefa() {
    const nome = inputTarefa.value.trim();
    if (!nome) return;

    inputTarefa.value = '';
    await criarTarefaPersistida(nome, lista, '');
}
```

O botão `.buttonCreateBox` e a tecla **Enter** já chamam essa função, então os dois caminhos passam a salvar no banco.

### 8.6. (Opcional) Atualize o fluxo antigo

Se você também usa a marcação com `#nomeTarefa`/`.buttonAdicionar` (presente em outras telas), ajuste `adicionarNaBoxOriginal` em `task-manager.js`:

```js
function adicionarNaBoxOriginal() {
    const titulo = nomeTarefa.value.trim();
    if (!titulo) return;

    nomeTarefa.value = '';
    criarTarefaPersistida(titulo, listaTarefa, '');
}
```

### 8.7. (Opcional) Destaque visual de erro

Em `frontend/HTML_Pagina/StyleLoginPage/task-list.css`:

```css
.tarefaComErro {
    outline: 2px solid #d33;
    outline-offset: 1px;
}
```

---

## 9. Teste o fluxo completo

1. Backend rodando (`http://localhost:8080`).
2. Em outro terminal:

```powershell
cd frontend\HTML_Pagina
python -m http.server 8000
```

3. Abra `http://localhost:8000` (não abra via `file://`; a origem `null` complica o CORS).
4. Crie uma box e adicione uma tarefa.
5. Abra o **DevTools > Network** e confirme:
   - requisição `POST /tarefas`;
   - status `201`;
   - resposta com `id`.
6. Confirme no banco:

```sql
SELECT * FROM TAREFAS ORDER BY box_id DESC;
```

7. Recarregue a página: a tarefa ainda **não** volta, porque ainda não existe um `GET`. Isso é o próximo passo.

---

## 10. Próximos passos recomendados

Depois do `POST`, a evolução natural é:

1. **Listar ao carregar** — criar `GET /tarefas` e, no `DOMContentLoaded`, chamar `criarTarefa(tarefa.nome, lista)` para cada item, preenchendo `li.dataset.tarefaId`.
2. **Excluir** — `DELETE /tarefas/{id}`; no `configurarRemocao`, chamar a API antes de `li.remove()`.
3. **Editar nome** — `PATCH /tarefas/{id}`; usar o `li.dataset.tarefaId` em `editarNomeTarefa`.
4. **Salvar descrição** — `PATCH /tarefas/{id}` com `notes` no `Enter`/`blur` do `.inputDescricao`.
5. **Concluir tarefa** — persistir `CONCLUIDO` no clique de `.buttonConcluido`.
6. **Usuário** — o `POST` atual não grava `ID_USER`; quando o login existir, incluir o usuário no insert (o model e a tabela já têm `ID_USER`).
7. **Configuração** — mover URL do banco/usuário/senha de `ConnectionFactory` para `application.properties`/variáveis de ambiente.
8. **Robustez** — trocar `e.printStackTrace()` por um logger e adicionar um `@RestControllerAdvice` global para erros.

Observação sobre o model `Task`: o builder define `date` e `concluido` em memória, mas o `INSERT` atual grava só `NOME` e `NOTES`. Quando quiser persistir data/conclusão, altere o SQL e o schema juntos.

---

## 11. Solução de problemas

| Sintoma | Causa provável | Correção |
|---|---|---|
| `404` em `/tarefas` | Controller não foi criado/compilado ou caminho diferente | Confirme o arquivo em `org.example.worktable.controller` (mesmo pacote base da aplicação) e reinicie o backend. |
| `405 Method Not Allowed` | Faltou `@PostMapping` ou você testou `GET` | Use `POST`; o controller acima só mapeia POST. |
| `400` com "O nome da tarefa não pode ser vazio" | Título em branco | O frontend já faz `trim()` e ignora vazio. Verifique o corpo enviado no DevTools. |
| `400` com "O notes da tarefa não pode ser vazio" | Passo 6 não aplicado | Torne `notes` opcional no `ServiceTarefa`. |
| `500` "Erro ao salvar a tarefa no banco" | MySQL parado, credenciais erradas, tabela/coluna ausente | Veja o stack trace no console do IntelliJ; confira `ConnectionFactory` e `SHOW COLUMNS FROM TAREFAS`. |
| `500` com "Field 'DATE' doesn't have a default value" | A tabela tem colunas `NOT NULL` sem default que o INSERT não envia | Deixe essas colunas `NULL`/com default ou ajuste o INSERT. |
| `403`/`CORS policy` no navegador | CORS não configurado, backend não reiniciado ou página aberta via `file://` | Use `@CrossOrigin`, reinicie e sirva o frontend por `http://localhost:8000`. |
| `Failed to fetch` | Backend não está rodando ou URL/porta errada | Confirme `http://localhost:8080/teste` e o `API_URL` em `api.js`. |
| Tarefa aparece, mas não salva | `POST` falhou e o erro foi só logado | Abra o console do DevTools, veja a mensagem e corrija; a tarefa fica com `.tarefaComErro`. |
| Duplicação de IDs no HTML | Clones do `<template id="modeloTarefa">` repetem `id="liTarefa"` | Convenção já usada no projeto: busque sempre a partir do `li` (`li.querySelector(...)`), nunca por `document.getElementById`. |
| Porta 8080 ocupada | Outra instância do backend | Feche a anterior ou mude `server.port` em `application.properties`. |
| Mudanças no Java não refletem | DevTools/restart não ocorreu | Pare e rode `WorkTableApplication` novamente. |

---

## Checklist rápido

- [ ] MySQL rodando com `tarefa_db` e a tabela `TAREFAS` (`ID`, `NOME`, `NOTES`).
- [ ] Credenciais de `ConnectionFactory` conferidas.
- [ ] Backend rodando em `http://localhost:8080` e `GET /teste` respondendo.
- [ ] `TarefaController` criado com `POST /tarefas` e `@CrossOrigin`.
- [ ] `ServiceTarefa` aceitando `notes` vazio.
- [ ] `POST /tarefas` testado via `.http`/`curl`, retornando `201` e gravando no banco.
- [ ] `Scripts/api.js` criado e carregado antes de `task-manager.js`.
- [ ] `criarTarefa` retornando o `<li>`.
- [ ] `criarTarefaPersistida` criada e usada em `box-factory.js`.
- [ ] Frontend servido em `http://localhost:8000`.
- [ ] DevTools mostrando `POST /tarefas` com `201`.
- [ ] Registro novo visível em `SELECT * FROM TAREFAS`.
