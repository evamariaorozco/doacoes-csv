# Doações CSV – TP4

Sistema de Gestão de Doação de Equipamentos Eletrônicos (Projeto de Bloco – Infnet).
Java 21 ou mais novo, sem dependências externas. Persistência em arquivos CSV (UTF-8, separador `;`).

## Como rodar

- IntelliJ: File > Open > pasta `doacoes-csv`, marque `src` como Sources Root e rode `br.infnet.doacoes.Main`
  com o argumento `--reiniciar`.
- Terminal:

```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out br.infnet.doacoes.Main dados --reiniciar
```

`--reiniciar` copia `dados-iniciais/` para `dados/` antes de rodar. Sem ele, o programa usa o que já está em `dados/`.

## Pacotes

| Pacote | Papel |
|---|---|
| `model` | Entidades e enumerações do diagrama de classes, com as regras de negócio (RN01 a RN07). |
| `servico` | Classes de controle dos diagramas de sequência, uma por grupo de casos de uso. |
| `externo` | Atores de apoio: Serviço de Notificação e Serviço de Validação Cadastral (interfaces + implementação local). |
| `csv` | Um repositório por arquivo CSV e a `BaseDados`, que carrega e grava tudo. |
| `Main` | Fronteira de linha de comando: percorre os casos de uso UC01 a UC12 e UC16. |

## Mudanças de requisito do TP4

- **MR01** – Uma solicitação reúne vários itens (categoria + quantidade). Nova classe `ItemSolicitacao`.
- **MR02** – Lista de espera por categoria (UC16). Nova classe `EntradaListaEspera`.
- **MR03** – Validação obrigatória de CPF/CNPJ no cadastro do solicitante (UC11). Novo enum `SituacaoCadastro`.
