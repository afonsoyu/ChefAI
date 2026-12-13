
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class LLMClient {

    private String baseUrl;
    private String apiKey;
    private String model;

    private double temperature;
    private int maxTokens;
    private int timeoutSeconds;

    private HttpClient client;

    public LLMClient(
        String baseUrl,
        String apiKey,
        String model,
        double temperature,
        int maxTokens,
        int timeoutSeconds
    ) {

        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
        this.timeoutSeconds = timeoutSeconds;

        client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(timeoutSeconds))
            .build();
    }

    public String chat(String systemPrompt, String userPrompt)
        throws LLMException {

        try {

            JsonObject body = new JsonObject();

            body.addProperty("model", model);
            body.addProperty("temperature", temperature);
            body.addProperty("max_tokens", maxTokens);

            JsonArray messages = new JsonArray();

            JsonObject system = new JsonObject();
            system.addProperty("role", "system");
            system.addProperty("content", systemPrompt);

            JsonObject user = new JsonObject();
            user.addProperty("role", "user");
            user.addProperty("content", userPrompt);

            messages.add(system);
            messages.add(user);

            body.add("messages", messages);

            String url = baseUrl.replaceAll("/+$", "")
                + "/chat/completions";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(
                    HttpRequest.BodyPublishers.ofString(body.toString())
                )
                .build();

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200
                || response.statusCode() >= 300) {

                throw new LLMException(
                    "Erro HTTP " + response.statusCode()
                    + ": " + response.body()
                );
            }

            JsonObject json = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

            if (!json.has("choices")
                || json.get("choices").isJsonNull()
                || json.getAsJsonArray("choices").size() == 0) {

                throw new LLMException(
                    "A API retornou uma resposta sem choices."
                );
            }

            JsonObject choice = json
                .getAsJsonArray("choices")
                .get(0)
                .getAsJsonObject();

            String finishReason = "desconhecido";

            if (choice.has("finish_reason")
                && !choice.get("finish_reason").isJsonNull()) {

                finishReason = choice
                    .get("finish_reason")
                    .getAsString();
            }

            System.out.println(
                "Finish reason: " + finishReason
            );

            if ("length".equals(finishReason)) {

                throw new LLMException(
                    "Resposta truncada pelo limite de tokens: "
                    + maxTokens
                );
            }

            if (!choice.has("message")
                || choice.get("message").isJsonNull()) {

                throw new LLMException(
                    "A API não retornou uma mensagem."
                );
            }

            JsonObject message = choice
                .getAsJsonObject("message");

            if (!message.has("content")
                || message.get("content").isJsonNull()) {

                throw new LLMException(
                    "A resposta não possui conteúdo."
                );
            }

            JsonElement contentElement = message.get("content");

            if (!contentElement.isJsonPrimitive()) {

                throw new LLMException(
                    "O conteúdo retornado não é texto."
                );
            }

            String content = contentElement.getAsString();

            if (content == null || content.trim().isEmpty()) {

                throw new LLMException(
                    "O modelo retornou conteúdo vazio."
                );
            }

            System.out.println(
                "Caracteres recebidos: " + content.length()
            );

            return content;

        } catch (LLMException e) {

            throw e;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new LLMException(
                "Comunicação interrompida.",
                e
            );

        } catch (Exception e) {

            throw new LLMException(
                "Falha na comunicação com o modelo: "
                + e.getMessage(),
                e
            );
        }
    }
}

