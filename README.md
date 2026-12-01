# Doação de Equipamentos Eletrônicos (TP5)

Sistema de Gestão de Doação de Equipamentos Eletrônicos, do Projeto de Bloco (Infnet).

- **Back-end:** API REST em Java (servidor HTTP do próprio JDK), com os dados salvos em arquivos CSV.
- **Front-end:** interface de linha de comando (CLI) que conversa com a API por HTTP/JSON.
- Java 21 ou mais novo, sem bibliotecas externas.

## Como rodar

São dois programas, cada um em um terminal (ou duas configurações de execução no IntelliJ).

**1. Compilar (uma vez):**
```
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

**2. Terminal 1, o servidor (API):**
```
java -cp out br.infnet.doacoes.api.ServidorApi --reiniciar
```
`--reiniciar` copia os dados de exemplo de `dados-iniciais/` para `dados/`. Sem ele, o servidor continua de onde parou.

**3. Terminal 2, a interface (CLI):**
```
java -cp out br.infnet.doacoes.cli.AppCli
```

No IntelliJ: rode `ServidorApi` (com o argumento `--reiniciar`) e depois `AppCli`.

## Usuários de teste

| Perfil | E-mail | Senha |
|---|---|---|
| Coordenadora | marta.lima@ong.org | coord123 |
| Voluntário de triagem | rafael.souza@ong.org | volunt123 |
| Doador | carlos.mendes@email.com | doador123 |
| Instituição parceira | contato@escolaesperanca.org | escola123 |
| Beneficiário | joao.pereira@email.com | joao123 |
| Beneficiária | ana.costa@email.com | ana123 |

Novos beneficiários e instituições podem se cadastrar pela própria CLI. O CPF/CNPJ é validado pelos dígitos verificadores.

## Pacotes

| Pacote | Papel |
|---|---|
| `cli` | Front-end: menus por perfil e cliente HTTP (`ClienteApi`). |
| `api` | Back-end: servidor, roteador, rotas por assunto e conversão para JSON. |
| `json` | Leitura e escrita de JSON, usada pelos dois lados. |
| `servico` | Regras de cada caso de uso (classes de controle). |
| `model` | Entidades e regras de negócio. |
| `externo` | Serviço de notificação e de validação cadastral. |
| `csv` | Leitura e gravação dos arquivos CSV. |

`Main` é a demonstração automática do TP4 (usa a pasta `dados-demo/`).
