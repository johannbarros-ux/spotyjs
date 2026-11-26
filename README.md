# SpotyJS

Aplicativo de streaming musical desenvolvido em Java, com orientacao a objetos e interface de terminal.
Projeto de java orientado pelo nosso lindo e legal professor, senhor elmano❤️

## Requisitos
- JDK 17 ou superior
- Maven 3.8 ou superior
- Conexao com a internet na primeira compilacao (para baixar Gson, JLayer e JUnit)

## Como executar
Na pasta raiz do projeto:

```bash
mvn clean test
mvn exec:java
```

No Windows, os mesmos comandos funcionam no PowerShell ou terminal do VS Code, desde que Java e Maven estejam no PATH.

## Contas e perfis
- **Ouvinte:** consulta o catalogo, reproduz faixas, curte musicas, cria playlists, segue cantores e baixa musicas no plano Premium.
- **Cantor:** cadastra faixas MP3 locais, cria playlists e consulta seus seguidores.
- **Administrador:** consulta usuarios, bloqueia/desbloqueia contas, remove musicas e altera o plano dos ouvintes.

A primeira execucao cria uma conta administrativa se `SPOTYJS_ADMIN_PASSWORD` estiver configurada com pelo menos 6 caracteres. Sem essa variavel, o programa encerra sem criar uma senha padrao.

- Linux/macOS: `export SPOTYJS_ADMIN_PASSWORD='sua-senha'`
- PowerShell: `$env:SPOTYJS_ADMIN_PASSWORD = 'sua-senha'`

- E-mail: `admin@spotyjs.com`

A senha e armazenada com PBKDF2-HMAC-SHA256 e salt individual. Em um sistema real, a conta inicial e a senha devem ser configuradas fora do codigo.

## Catalogo e audio
O programa carrega automaticamente as tres faixas MP3 que ja estao em `src/musicas/`. O player usa JLayer e executa o audio em uma thread separada.

Para cadastrar uma faixa, o cantor informa o caminho de um arquivo MP3 existente no computador. O arquivo nao e copiado para o repositorio.

Ouvintes Premium podem baixar faixas disponiveis pelo menu. Os arquivos sao copiados para `downloads/` com nomes baseados no ID da musica; downloads existentes nao sao sobrescritos. O administrador pode atribuir ou remover o plano Premium pelo menu. Essa atribuicao e manual e nao representa um fluxo de pagamento.

## Persistencia
As contas, hashes de senha, curtidas, relacionamentos, playlists e catalogo sao salvos em `dados/spotyjs.json` ao sair dos menus e ao encerrar o programa. Esse arquivo e criado automaticamente e nao deve ser enviado ao GitHub.

## Organizacao e conceitos de POO
- `Usuario` e abstrata; `Ouvinte`, `Cantor` e `Administrador` herdam dela.
- `Player` implementa `Reproduzivel`; `Musica` representa os metadados e o caminho do arquivo.
- `Playlist` e `FilaDeReproducao` encapsulam colecoes e validam operacoes.
- `AppDataStore` concentra a persistencia JSON.

## Observacoes
Este e um projeto academico de demonstracao. O player implementa reproducao e pausa de MP3.
