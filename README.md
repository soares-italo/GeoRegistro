# GeoRegistro — Registro de Ocorrências

Aplicativo acadêmico Android desenvolvido em Java e XML para registrar ocorrências, consultar endereços por CEP, anexar fotos e vídeos, obter coordenadas e visualizar registros em um mapa. Os dados são armazenados localmente com SQLite.

## Sumário

- [Requisitos da disciplina](#requisitos-da-disciplina)
- [Como executar](#como-executar)
- [Roteiro de testes](#roteiro-de-testes)
- [Inspeção do banco de dados](#inspeção-do-banco-de-dados)
- [Inspeção da API](#inspeção-da-api)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Problemas comuns](#problemas-comuns)
- [Checklist de avaliação](#checklist-de-avaliação)
- [Limitações](#limitações)

## Requisitos da disciplina

| Conteúdo | Aplicação no GeoRegistro |
|---|---|
| Atividade — SQLite | Criação da tabela `ocorrencia` com `SQLiteOpenHelper` |
| Projeto — SQLite | Cadastro, consulta, edição, exclusão e persistência local |
| Captura de foto e vídeo | Intents da câmera nativa e armazenamento de arquivos privados |
| Permissões | Internet no Manifest e localização precisa/aproximada em tempo de execução |
| API e protocolos HTTP | Consulta ViaCEP por GET HTTPS, leitura JSON e tratamento de erros |
| GPS | `LocationManager` e obtenção de latitude e longitude |
| Maps | OpenStreetMap com osmdroid e marcadores dos registros salvos |

## Como executar

### 1. Pré-requisitos

- Android Studio compatível com Android Gradle Plugin 8.13.2.
- Android SDK Platform 36 instalado (compile SDK).
- JDK 17 ou ambiente Gradle compatível com o AGP; o projeto usa Java 17.
- Gradle Wrapper 8.14.3, já incluído no repositório.
- Emulador ou dispositivo Android 7.0 (API 24) ou superior. Recomenda-se API 30 ou superior para os testes de permissões; API 31 ou superior para testar a escolha de localização aproximada.
- Internet para baixar dependências, consultar CEP e carregar mapas.
- Aplicativo de câmera e visualizador de imagens/vídeos compatíveis para os testes de mídia.

O projeto usa target SDK 34, AndroidX Core 1.13.1 e osmdroid 6.1.20. Não exige chave de API, Google Play Services ou servidor de banco de dados externo.

### 2. Baixar e abrir

1. No GitHub, clique em **Code > Download ZIP** e extraia o arquivo. Se preferir, clone o repositório pelo Android Studio usando a URL disponível em **Code**.
2. Abra o Android Studio e clique em **Open**.
3. Selecione a pasta que contém `settings.gradle`, `build.gradle`, `gradlew` e `app/` (não selecione apenas `app/`).
4. Aguarde o Gradle Sync. Caso solicitado, autorize a instalação dos componentes do SDK.
5. Em **Tools > SDK Manager > SDK Platforms**, confirme a instalação do Android API 36.
6. Em **Settings > Build, Execution, Deployment > Build Tools > Gradle**, confira o Gradle JDK. Use JDK 17 ou o JDK compatível fornecido pelo Android Studio.
7. Caso necessário, execute **File > Sync Project with Gradle Files**.

### 3. Executar no emulador

1. Abra **Tools > Device Manager** e crie um dispositivo virtual (por exemplo, um Pixel).
2. Escolha uma imagem de sistema Android API 31 ou superior e faça o download, se necessário.
3. Nas configurações avançadas do dispositivo, confirme que a câmera traseira está habilitada (por exemplo, VirtualScene, quando disponível).
4. Inicie o emulador, selecione-o na barra superior do Android Studio e escolha a configuração `app`.
5. Clique em **Run ▶** e aguarde a instalação.
6. A tela inicial deverá apresentar **GeoRegistro**, **Nova ocorrência**, **Mapa de ocorrências** e o histórico.

### 4. Executar em um celular Android (alternativa)

1. Ative as opções de desenvolvedor tocando sete vezes em **Número da versão** nas configurações do aparelho (o caminho varia conforme o fabricante).
2. Ative **Depuração USB** e conecte o celular ao computador com um cabo de dados.
3. Autorize a depuração no celular, selecione o aparelho no Android Studio e clique em **Run ▶**.
4. Mantenha a localização e a internet disponíveis para os testes correspondentes.

O projeto não executa nativamente em iPhone. Para demonstrar, utilize um Android físico ou emulador.

### 5. Compilar sem iniciar o emulador (opcional)

No terminal, na raiz do projeto, com o SDK e JDK configurados:

```powershell
.\gradlew.bat assembleDebug
```

No Linux/macOS: `./gradlew assembleDebug` (se necessário, execute `chmod +x gradlew`).

Se a compilação for bem-sucedida, o APK estará em `app/build/outputs/apk/debug/app-debug.apk`. Compilar não substitui os testes de execução.

## Roteiro de testes

Os testes abaixo são manuais. Os resultados descritos são **esperados**, não resultados de uma execução já comprovada. Utilize dados fictícios e mantenha o registro principal até terminar os testes de mídia, mapa e banco.

### T01 — Cadastro e validação de título (Create)

1. Na tela inicial, toque em **Nova ocorrência**.
2. Deixe o título vazio e toque em **Salvar ocorrência**.
3. Confira a mensagem `Informe o título` e que o formulário permanece aberto.
4. Preencha o título `Buraco na via` e a descrição `Buraco dificultando a passagem de veículos.`.
5. Toque em **Salvar ocorrência**.

**Resultado esperado:** mensagem `Ocorrência salva!`, retorno à tela inicial e novo item no histórico. Apenas o título é obrigatório; CEP, GPS e mídia são opcionais.

**Código:** `CadastroActivity.salvar()` e `DatabaseHelper.salvar()` (insert).

### T02 — Consulta de registro (Read)

1. Toque no item `Buraco na via` do histórico.
2. Confira o título e a descrição preenchidos.

**Resultado esperado:** o formulário recupera os dados armazenados pelo ID da ocorrência.

**Código:** `MainActivity.atualizar()`, `DatabaseHelper.listar()` e `DatabaseHelper.buscar()`.

### T03 — Edição (Update)

1. No registro aberto, altere o título para `Buraco na via — atualizado`.
2. Altere a descrição para `Ocorrência revisada para demonstração.`.
3. Salve e confira o histórico. Abra novamente o item.

**Resultado esperado:** dados atualizados, sem criar um registro duplicado.

**Código:** `DatabaseHelper.salvar()` (update com ID existente).

### T04 — API ViaCEP: consulta válida

1. Abra o registro principal.
2. Digite `01001000` no campo CEP e toque em **Consultar CEP**.
3. Aguarde o preenchimento do campo Endereço.

**Resultado esperado:** endereço correspondente à Praça da Sé, bairro Sé, São Paulo - SP. O botão fica temporariamente desativado durante a consulta. O endereço é editável e só é persistido ao salvar.

**Código:** `ApiService.consultar()` e `CadastroActivity.cep()`.

O app utiliza `HttpURLConnection`, método GET, HTTPS, cabeçalho `Accept: application/json`, timeout de conexão e leitura de 10 segundos e `JSONObject`. A requisição roda em `new Thread()` e a interface é atualizada por `runOnUiThread()`.

Endpoint de exemplo: <https://viacep.com.br/ws/01001000/json/>.

### T05 — API: CEP inválido, inexistente e sem conexão

| Cenário | Como testar | Resultado esperado |
|---|---|---|
| Formato inválido | Digitar `0100100` e consultar | `Consulta: Informe 8 dígitos no CEP.`; não envia requisição HTTP |
| CEP inexistente | Digitar `99999999` e consultar | `Consulta: CEP não encontrado.` se a API retornar o campo de erro |
| Sem internet | Desligar Wi-Fi e dados móveis e consultar um CEP válido | Aviso iniciado por `Consulta:` com o erro de conexão; botão volta a ficar disponível |

O ViaCEP pode devolver HTTP 200 mesmo quando o CEP não existe, por isso o código também verifica o campo `erro` do JSON. Outros status diferentes de 200 são tratados como erro HTTP. O texto de falha de rede depende da exceção recebida. Um endereço anterior pode permanecer no campo após falha; confira o CEP e refaça uma consulta válida antes de salvar.

### T06 — Permissões de localização

1. Abra uma ocorrência nova ou ainda sem coordenadas.
2. Toque em **Obter localização GPS**.
3. No diálogo do Android, escolha **Não permitir**.
4. Confira a mensagem `Permissão negada. Você pode salvar sem GPS.`.
5. Toque novamente no botão e conceda acesso durante o uso do app, escolhendo localização precisa, se disponível.

**Resultado esperado:** a negação não impede o cadastro; a concessão inicia a busca de localização.

Para repetir o teste, abra as configurações do Android > Apps > GeoRegistro > Permissões > Localização e altere a autorização. Se o sistema não exibir novamente o diálogo após negações, conceda a permissão manualmente nessa tela. O app não implementa redirecionamento automático às configurações.

**Código:** `AndroidManifest.xml`, `CadastroActivity.gps()` e `onRequestPermissionsResult()`.

A permissão INTERNET é normal e não abre diálogo. A câmera e o microfone são utilizados pelo aplicativo externo de câmera; GeoRegistro não declara CAMERA ou RECORD_AUDIO.

### T07 — GPS e localização aproximada

**No emulador:**

1. Abra os controles estendidos do emulador (**... > Location**).
2. Escolha um ponto em Salvador ou informe latitude `-12.9714` e longitude `-38.5014`, conforme a interface disponível.
3. Toque em **Set location** ou opção equivalente.
4. No GeoRegistro, abra o registro principal e toque em **Obter localização GPS**. Conceda a permissão se solicitada. Se necessário, envie a localização novamente enquanto o app aguarda.

**No celular:** ative a localização, conceda a permissão e toque no mesmo botão. Use um local com boa recepção de sinal.

**Resultado esperado:** mensagem `Localização registrada!` e exibição de latitude e longitude. Salve a ocorrência para persistir as coordenadas. Os valores reais podem variar.

Testes adicionais: em Android 12+, conceda somente localização aproximada e repita a busca (o código usa o provedor de rede nesse caso; depende da disponibilidade). Desative a localização do dispositivo e teste novamente: sem provedor ativo, espera-se `Ative a localização do dispositivo.`. Se nenhum resultado chegar em 30 segundos, espera-se `Localização indisponível. Tente novamente.`.

**Código:** `LocationManager`, `LocationListener`, `GPS_PROVIDER`, `NETWORK_PROVIDER` e `pararGps()` em `CadastroActivity.java`.

### T08 — Captura de foto

1. Abra o registro principal e toque em **Capturar foto**.
2. Tire uma foto de teste e confirme na câmera.
3. Confira `Foto: sim` e toque em **Abrir foto**.
4. Retorne ao formulário e salve. Abra o registro novamente e toque em **Abrir foto**.

**Resultado esperado:** a foto abre em um visualizador compatível, inclusive após salvar e reabrir. Em uma ocorrência sem foto, **Abrir foto** deve mostrar `Nenhum arquivo registrado.`. Cancelar a captura não deve registrar um novo anexo.

**Código:** `CadastroActivity.capturar(false)`, `onActivityResult()`, `abrir()` e `FileProvider`.

### T09 — Captura de vídeo

1. Abra o mesmo registro e toque em **Gravar vídeo**.
2. Grave alguns segundos e confirme a gravação.
3. Confira `Vídeo: sim` e toque em **Abrir vídeo**.
4. Retorne, salve e reabra o registro para conferir novamente.

**Resultado esperado:** reprodução do vídeo em aplicativo compatível. Cancelar a gravação não deve registrar um novo anexo. Se o aplicativo de câmera não produzir um arquivo válido, GeoRegistro informa que não foi possível salvar a mídia.

**Código:** `MediaStore.ACTION_VIDEO_CAPTURE`, `MediaStore.EXTRA_OUTPUT`, `onActivityResult()` e `FileProvider`. O banco armazena os caminhos dos arquivos, não os bytes da foto ou do vídeo.

### T10 — Persistência SQLite

1. Confira que o registro principal foi salvo com endereço, coordenadas e mídias.
2. Encerre o aplicativo pelo botão Stop do Android Studio ou pela lista de aplicativos recentes.
3. Execute/abra novamente, sem desinstalar nem limpar os dados.
4. Abra o registro e confira todos os campos e anexos.

**Resultado esperado:** dados e anexos permanecem disponíveis após reiniciar o aplicativo.

### T11 — Mapa de ocorrências

1. Volte à tela inicial e toque em **Mapa de ocorrências**.
2. Aguarde o carregamento do mapa com internet ativa.
3. Localize o marcador correspondente ao registro com coordenadas salvas.
4. Toque no marcador e confira o título; teste o zoom.

**Resultado esperado:** o mapa mostra marcadores para os registros com latitude e longitude, centralizando no primeiro registro retornado pela consulta. O contador indica quantos registros têm localização. Sem registros georreferenciados, o mapa inicia em Salvador, sem marcadores de ocorrências.

**Código:** `MapaActivity.java`, `GeoPoint`, `Marker` e `TileSourceFactory.MAPNIK` (OpenStreetMap/osmdroid).

O CEP não determina a posição do marcador: o mapa usa as coordenadas obtidas pelo GPS/provedor de localização. Para uma demonstração geograficamente coerente, use um CEP da mesma região do ponto simulado (por exemplo, consulte `40020000` para Salvador e confira o endereço retornado).

### T12 — Exclusão (Delete)

Realize este teste por último, após inspecionar o banco e o mapa.

1. Na tela inicial, pressione e segure o registro principal.
2. No diálogo `Excluir ocorrência?`, toque em **Cancelar** e confirme que o item permanece.
3. Repita o gesto e toque em **Excluir**.
4. Confira o histórico e abra novamente o mapa.

**Resultado esperado:** o registro desaparece do histórico e seu marcador deixa de aparecer ao reabrir o mapa. O registro é removido do SQLite; os arquivos de mídia podem permanecer no armazenamento privado.

**Código:** `MainActivity` (clique longo) e `DatabaseHelper.excluir()`.

## Inspeção do banco de dados

Com o app rodando em um dispositivo API 26 ou superior:

1. Abra **View > Tool Windows > App Inspection > Database Inspector**.
2. Selecione o processo `br.com.georegistro` e o banco `ocorrencias.db`.
3. Abra a tabela `ocorrencia` ou uma nova aba de consulta SQL.
4. Execute as consultas abaixo antes e depois dos testes de cadastro, edição e exclusão.

```sql
-- Todos os registros
SELECT * FROM ocorrencia ORDER BY id DESC;

-- Quantidade de ocorrências
SELECT COUNT(*) AS total FROM ocorrencia;

-- Registros que podem aparecer no mapa
SELECT id, titulo, latitude, longitude
FROM ocorrencia
WHERE latitude IS NOT NULL AND longitude IS NOT NULL;

-- Caminhos dos anexos
SELECT id, titulo, foto, video FROM ocorrencia;

-- Estrutura da tabela
PRAGMA table_info(ocorrencia);
```

| Coluna | Tipo | Finalidade |
|---|---|---|
| id | INTEGER PRIMARY KEY AUTOINCREMENT | Identificador único |
| titulo | TEXT NOT NULL | Título obrigatório |
| descricao | TEXT | Descrição |
| cep | TEXT | CEP informado |
| endereco | TEXT | Endereço |
| latitude | REAL | Coordenada geográfica |
| longitude | REAL | Coordenada geográfica |
| foto | TEXT | Caminho da foto |
| video | TEXT | Caminho do vídeo |

## Inspeção da API

Com o app em execução (API 26+), abra **View > Tool Windows > App Inspection > Network Inspector**, selecione o processo e faça uma consulta válida. Se a requisição for exibida, confira método GET, URL, status 200 e corpo JSON. Caso a ferramenta não capture a chamada, abra o endpoint de exemplo no navegador para mostrar a resposta da API separadamente; isso não comprova por si só a chamada feita pelo app.

## Estrutura do projeto

```text
GeoRegistro/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/br/com/georegistro/
│       │   ├── MainActivity.java
│       │   ├── CadastroActivity.java
│       │   ├── DatabaseHelper.java
│       │   ├── ApiService.java
│       │   └── MapaActivity.java
│       └── res/
│           ├── layout/
│           ├── values/
│           └── xml/paths.xml
├── gradle/wrapper/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

| Arquivo | Responsabilidade |
|---|---|
| `MainActivity.java` | Histórico, navegação, confirmação de exclusão |
| `CadastroActivity.java` | Formulário, API em segundo plano, GPS, permissões e mídia |
| `DatabaseHelper.java` | Criação da tabela e operações CRUD |
| `ApiService.java` | Requisição HTTPS, status HTTP, JSON e tratamento de erros |
| `MapaActivity.java` | Consulta de coordenadas e marcadores no mapa |
| `AndroidManifest.xml` | Declaração das permissões, Activities e FileProvider |
| `res/xml/paths.xml` | Configuração dos caminhos compartilháveis pelo FileProvider |
| `res/layout/` | Interfaces XML das três telas |

## Problemas comuns

| Problema | O que verificar |
|---|---|
| Gradle Sync falhou | Internet, SDK 36, JDK compatível e abertura da pasta raiz |
| Emulador lento ou não inicia | Virtualização habilitada, memória disponível e configuração do AVD; alternativamente use Android físico |
| Nenhum dispositivo disponível | Device Manager ou depuração USB e autorização do celular |
| CEP não retorna endereço | Oito dígitos, conexão, disponibilidade do ViaCEP e mensagem de erro |
| GPS não retorna coordenadas | Permissão, localização ativa, ponto simulado e disponibilidade dos provedores |
| Diálogo de permissão não aparece | Verifique se já foi concedida ou bloqueada nas configurações |
| Câmera indisponível | Câmera virtual habilitada ou aplicativo de câmera compatível instalado |
| Foto/vídeo não abre | Confirmação da captura, arquivo válido e visualizador compatível |
| Mapa vazio ou cinza | Internet, disponibilidade dos tiles e existência de registros com coordenadas salvas |
| Banco não aparece no Inspector | App em execução, processo correto e dispositivo API 26+; abra a tela inicial |

## Checklist de avaliação

Marque somente após executar e confirmar cada cenário.

- [ ] T01 — Cadastro e validação do título
- [ ] T02 — Consulta do registro
- [ ] T03 — Edição sem duplicação
- [ ] T04 — Consulta ViaCEP válida
- [ ] T05 — CEP inválido, inexistente e falha de conexão
- [ ] T06 — Permissão concedida e negada
- [ ] T07 — Coordenadas GPS e localização aproximada
- [ ] T08 — Captura e abertura de foto
- [ ] T09 — Gravação e reprodução de vídeo
- [ ] T10 — Persistência após reiniciar
- [ ] T11 — Marcadores no mapa
- [ ] T12 — Exclusão e cancelamento da exclusão
- [ ] Inspeção SQL antes e depois das operações

Sugestão para apresentação: criar uma ocorrência, consultar o CEP, demonstrar a permissão, obter localização, capturar mídia, salvar, conferir o SQLite, abrir o mapa, editar e excluir. Deixe o emulador e as classes Java abertas antes de começar.

## Limitações

- O código foi inspecionado estaticamente; a compilação e os testes em Android ainda precisam ser executados e registrados.
- A implementação usa `requestPermissions()` e `onActivityResult()`, abordagens tradicionais, em vez da Activity Result API. Não há justificativa personalizada ou encaminhamento automático às configurações após negação definitiva.
- A câmera e a reprodução dependem de aplicativos externos compatíveis. O suporte a gravação de vídeo pode variar entre emuladores e aparelhos.
- A exclusão de um registro não remove automaticamente os arquivos de mídia.
- ViaCEP e o carregamento de novos tiles do mapa dependem da rede e da disponibilidade dos serviços externos.
- O banco é local; desinstalar ou limpar os dados do aplicativo pode apagar os registros e mídias.
- Não há migração de versões do banco implementada.

## Referências

- [ViaCEP](https://viacep.com.br/)
- [Documentação Android](https://developer.android.com/)
- [OpenStreetMap](https://www.openstreetmap.org/)
- [osmdroid](https://github.com/osmdroid/osmdroid)

Projeto acadêmico para a disciplina de Programação Mobile. O Gradle Wrapper foi reaproveitado do material GpsMapasApp do professor.
