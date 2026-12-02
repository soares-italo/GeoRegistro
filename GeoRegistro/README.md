# GeoRegistro — Registro de Ocorrências
Projeto acadêmico Java/XML, SQLite, câmera, vídeo, permissões, HTTP, GPS e mapas.

## Abrir e executar
1. Extraia o ZIP e abra a pasta GeoRegistro no Android Studio.
2. Aguarde a sincronização. Gradle Wrapper completo (8.14.3), AGP 8.13.2, SDK 36 e Java 17, conforme GpsMapasApp do professor. O target SDK permanece 34 para preservar os layouts existentes.
3. Se solicitado, instale o SDK 36. A primeira sincronização pode precisar de internet.
4. Selecione um emulador já funcional (ou Android físico) e clique Run. No Windows, o emulador pode exigir virtualização habilitada.
5. Não é necessária chave de API: o mapa usa OpenStreetMap/osmdroid. Internet necessária para carregar mapas e consultar ViaCEP.

## Roteiro de demonstração (testes a executar)
- Cadastrar ocorrência com título e descrição; salvar e conferir lista. Fechar e reabrir para comprovar persistência SQLite.
- Tocar na ocorrência para editar; salvar. Pressionar e segurar para excluir com confirmação.
- Consultar CEP 40020000; verificar endereço. Testar CEP inválido.
- Capturar foto e vídeo pelo aplicativo de câmera do dispositivo, confirmar, salvar e reabrir anexos. O aplicativo externo administra suas permissões de câmera e microfone.
- Solicitar GPS, conceder permissão, aguardar coordenadas. No emulador, enviar localização em Extended Controls > Location. Testar também permissão negada.
- Salvar ocorrência com coordenadas e abrir mapa; tocar no marcador. Sem registros, o mapa inicia em Salvador.

## Arquivos principais
MainActivity: histórico e exclusão. CadastroActivity: formulário, LocationManager, permissões, captura e FileProvider. DatabaseHelper: SQLiteOpenHelper e CRUD. ApiService: GET HTTPS, status HTTP e JSON do ViaCEP. MapaActivity: OpenStreetMap e marcadores dos registros SQLite.

## Limitações
Não compilado nem executado no ambiente de geração (sem SDK Android). A câmera depende de aplicativo compatível instalado. Mídias privadas podem permanecer após excluir registros. O mapa depende de conexão e disponibilidade do servidor de tiles. Não é necessário Google Play Services nem chave Google Maps. O Gradle Wrapper foi reaproveitado do material do professor.
