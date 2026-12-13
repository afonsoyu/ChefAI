
import java.util.ArrayList;
import java.util.Stack;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public abstract class SugestorBase {

    protected LLMClient llm;

    public SugestorBase(LLMClient llm) {
        this.llm = llm;
    }

    protected abstract String getSystemPrompt();

    public ArrayList<Receita> sugerir(Usuario usuario)
        throws LLMException {

        ArrayList<Receita> receitas =
            new ArrayList<Receita>();

        String[] focos = {
            "Crie a receita mais rápida possível.",
            "Crie uma receita que aproveite parte dos ingredientes disponíveis.",
            "Crie uma receita criativa e diferente das anteriores."
        };

        for (String foco : focos) {

            String prompt = montarPrompt(usuario, foco);

            try {

                String resposta = llm.chat(
                    getSystemPrompt(),
                    prompt
                );

                JsonObject json = obterJsonValido(resposta);

                validarEstrutura(json);

                Receita receita = parsearReceita(json);

                receitas.add(receita);

            } catch (Exception e) {

                throw new LLMException(
                    "Erro ao gerar ou interpretar receita: "
                    + e.getMessage(),
                    e
                );
            }
        }

        return receitas;
    }

    protected String montarPrompt(
        Usuario usuario,
        String foco
    ) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("Ingredientes disponíveis:\n");

        for (Ingrediente ingrediente :
            usuario.getIngredientesDisponiveis()) {

            prompt.append("- ")
                .append(ingrediente.getNome())
                .append(": ")
                .append(ingrediente.getQuantidade())
                .append(" ")
                .append(ingrediente.getMedida())
                .append("\n");
        }

        prompt.append("\nRestrições alimentares: ")
            .append(usuario.getRestricoesAlimentares());

        prompt.append("\nTipo de refeição: ")
            .append(usuario.getTipoRefeicao());

        prompt.append("\nObjetivo: ").append(foco);

        prompt.append(
            "\nA receita deve levar no máximo 30 minutos."
        );

        prompt.append(
            "\nRespeite todas as restrições alimentares."
        );

        prompt.append(
            "\nUtilize apenas ingredientes disponíveis."
        );

        prompt.append(
            "\nNão é obrigatório utilizar todos os ingredientes."
        );

        prompt.append(
            "\nEscolha ingredientes que combinem com a receita."
        );

        prompt.append(
            "\nEvite incluir ingredientes desnecessários."
        );

        prompt.append(
            "\nAs quantidades podem ser menores que as disponíveis."
        );

        prompt.append(
            "\nRetorne somente um objeto JSON válido."
        );

        prompt.append("\nNão utilize Markdown.");
        prompt.append("\nNão inclua comentários.");
        prompt.append("\nNão inclua texto fora do JSON.");

        prompt.append(
            "\nFormato: {\"nome\":\"...\","
            + "\"tempoMinutos\":10,"
            + "\"ingredientes\":[{\"nome\":\"...\","
            + "\"quantidade\":1,\"unidade\":\"...\"}],"
            + "\"modoPreparo\":[\"passo 1\",\"passo 2\"]}"
        );

        return prompt.toString();
    }

    protected String limparResposta(String resposta) {

        if (resposta == null) {
            throw new IllegalArgumentException(
                "Resposta nula do modelo."
            );
        }

        resposta = resposta.trim();

        if (resposta.startsWith("```json")) {
            resposta = resposta.substring(7).trim();

        } else if (resposta.startsWith("```")) {
            resposta = resposta.substring(3).trim();
        }

        if (resposta.endsWith("```")) {
            resposta = resposta.substring(
                0,
                resposta.length() - 3
            ).trim();
        }

        return extrairObjetoJson(resposta);
    }

    protected String extrairObjetoJson(String texto) {

        int inicio = texto.indexOf('{');

        if (inicio < 0) {
            return texto;
        }

        int profundidade = 0;
        boolean dentroString = false;
        boolean escape = false;

        for (int i = inicio; i < texto.length(); i++) {

            char c = texto.charAt(i);

            if (escape) {
                escape = false;
                continue;
            }

            if (dentroString && c == '\\') {
                escape = true;
                continue;
            }

            if (c == '"') {
                dentroString = !dentroString;
                continue;
            }

            if (dentroString) {
                continue;
            }

            if (c == '{') {
                profundidade++;
            }

            if (c == '}') {
                profundidade--;

                if (profundidade == 0) {
                    return texto.substring(inicio, i + 1);
                }
            }
        }

        return texto.substring(inicio);
    }

    protected String tentarFecharJson(String json) {

        if (json == null || json.isEmpty()) {
            return json;
        }

        StringBuilder resultado =
            new StringBuilder(json);

        Stack<Character> pilha =
            new Stack<Character>();

        boolean dentroString = false;
        boolean escape = false;

        for (int i = 0; i < resultado.length(); i++) {

            char c = resultado.charAt(i);

            if (escape) {
                escape = false;
                continue;
            }

            if (dentroString && c == '\\') {
                escape = true;
                continue;
            }

            if (c == '"') {
                dentroString = !dentroString;
                continue;
            }

            if (dentroString) {
                continue;
            }

            if (c == '{' || c == '[') {
                pilha.push(c);
            }

            else if (c == '}' || c == ']') {

                if (pilha.isEmpty()) {
                    return json;
                }

                char abertura = pilha.peek();

                if ((c == '}' && abertura == '{')
                    || (c == ']' && abertura == '[')) {

                    pilha.pop();

                } else {
                    return json;
                }
            }
        }

        if (dentroString) {

            if (escape) {
                resultado.append('\\');
            }

            resultado.append('"');
        }

        while (!pilha.isEmpty()) {

            char abertura = pilha.pop();

            if (abertura == '{') {
                resultado.append('}');

            } else {
                resultado.append(']');
            }
        }

        return resultado.toString();
    }

    protected JsonObject tentarParsear(String resposta) {

        try {

            String texto = limparResposta(resposta);

            JsonElement elemento =
                JsonParser.parseString(texto);

            if (elemento.isJsonObject()) {
                return elemento.getAsJsonObject();
            }

        } catch (Exception e) {
            // A próxima tentativa fará o reparo.
        }

        return null;
    }

    protected JsonObject obterJsonValido(String resposta)
        throws Exception {

        JsonObject json = tentarParsear(resposta);

        if (json != null) {
            return json;
        }

        String reparado = tentarFecharJson(
            limparResposta(resposta)
        );

        json = tentarParsear(reparado);

        if (json != null) {
            return json;
        }

        String original = resposta;

        for (int tentativa = 0; tentativa < 2; tentativa++) {

            String promptCorrecao =
                "Corrija exclusivamente a sintaxe do JSON.\n"
                + "Preserve os dados originais.\n"
                + "Não invente ingredientes ou etapas.\n"
                + "Complete estruturas truncadas quando possível.\n"
                + "Retorne somente JSON válido.\n"
                + "Não use Markdown.\n\n"
                + original;

            String respostaCorrigida = llm.chat(
                "Você é um corretor de sintaxe JSON. "
                + "Não gere receitas novas.",
                promptCorrecao
            );

            respostaCorrigida =
                limparResposta(respostaCorrigida);

            json = tentarParsear(respostaCorrigida);

            if (json != null) {
                return json;
            }

            String corrigidoReparado =
                tentarFecharJson(respostaCorrigida);

            json = tentarParsear(corrigidoReparado);

            if (json != null) {
                return json;
            }

            original = respostaCorrigida;
        }

        throw new Exception(
            "JSON inválido após todas as tentativas."
        );
    }

    protected void validarEstrutura(JsonObject json)
        throws Exception {

        if (!json.has("nome")
            || !json.get("nome").isJsonPrimitive()
            || !json.get("nome").getAsJsonPrimitive().isString()) {

            throw new Exception("Campo nome inválido.");
        }

        if (!json.has("tempoMinutos")
            || !json.get("tempoMinutos").isJsonPrimitive()
            || !json.get("tempoMinutos").getAsJsonPrimitive().isNumber()) {

            throw new Exception("Campo tempoMinutos inválido.");
        }

        if (!json.has("ingredientes")
            || !json.get("ingredientes").isJsonArray()) {

            throw new Exception("Campo ingredientes inválido.");
        }

        if (!json.has("modoPreparo")
            || !json.get("modoPreparo").isJsonArray()) {

            throw new Exception("Campo modoPreparo inválido.");
        }

        JsonArray ingredientes =
            json.getAsJsonArray("ingredientes");

        JsonArray etapas =
            json.getAsJsonArray("modoPreparo");

        if (ingredientes.size() == 0 || etapas.size() == 0) {
            throw new Exception(
                "Receita sem ingredientes ou etapas."
            );
        }

        for (JsonElement elemento : ingredientes) {

            if (!elemento.isJsonObject()) {
                throw new Exception(
                    "Ingrediente com formato inválido."
                );
            }

            JsonObject ingrediente =
                elemento.getAsJsonObject();

            if (!ingrediente.has("nome")
                || !ingrediente.has("quantidade")
                || !ingrediente.has("unidade")
                || !ingrediente.get("nome").isJsonPrimitive()
                || !ingrediente.get("quantidade").isJsonPrimitive()
                || !ingrediente.get("unidade").isJsonPrimitive()) {

                throw new Exception(
                    "Ingrediente com campos inválidos."
                );
            }
        }

        for (JsonElement etapa : etapas) {

            if (!etapa.isJsonPrimitive()
                || !etapa.getAsJsonPrimitive().isString()) {

                throw new Exception("Etapa inválida.");
            }
        }
    }

    protected Receita parsearReceita(JsonObject json)
        throws Exception {

        String nome = json.get("nome").getAsString();

        int tempo = json.get("tempoMinutos").getAsInt();

        Receita receita = new Receita(nome, tempo);

        JsonArray ingredientes =
            json.getAsJsonArray("ingredientes");

        for (JsonElement elemento : ingredientes) {

            JsonObject ingredienteJson =
                elemento.getAsJsonObject();

            Ingrediente ingrediente = new Ingrediente(
                ingredienteJson.get("nome").getAsString(),
                ingredienteJson.get("quantidade").getAsDouble(),
                ingredienteJson.get("unidade").getAsString()
            );

            receita.addIngrediente(ingrediente);
        }

        JsonArray etapas =
            json.getAsJsonArray("modoPreparo");

        for (JsonElement etapa : etapas) {
            receita.addEtapa(etapa.getAsString());
        }

        return receita;
    }
}


