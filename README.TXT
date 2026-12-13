## Parâmetros de Configuração

| Parâmetro | Valor | Justificativa |
|---|---|---|
| `llm.baseUrl` | `http://127.0.0.1:1337/v1` | Endereço padrão do servidor Jan. No LM Studio, utiliza-se normalmente a porta 1234. |
| `llm.apiKey` | `chave-local` | Chave utilizada na comunicação com o servidor local. |
| `llm.model` | `qwen2.5-7b-instruct` | Identificador do modelo carregado no servidor. |
| `llm.temperature` | `0.3` | Favorece respostas mais consistentes e previsíveis. |
| `llm.maxTokens` | `2000` | Limita o tamanho da resposta, considerando uma receita por chamada. |
| `llm.timeoutSeconds` | `300` | Permite até cinco minutos para geração em máquinas com recursos limitados. |
| `llm.estrategia` | `uma` | Define a geração de uma receita por chamada. |

## Recuperação de JSON (Fallback)

Para lidar com respostas truncadas ou malformadas, o sistema implementa o método `tentarFecharJson(String)`, que aplica uma heurística de correção antes de realizar o parse com Gson.

A heurística remove separadores finais inválidos, identifica strings abertas e fecha colchetes e chaves pendentes, permitindo tentar recuperar receitas parcialmente geradas em vez de abortar imediatamente.

A recuperação é heurística e não garante a correção de todos os JSONs inválidos.
