import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class ConfigLoader {

    private Properties properties;

    public ConfigLoader() throws IOException {

        properties = new Properties();

        InputStream in = getClass()
            .getClassLoader()
            .getResourceAsStream("config.properties");

        if (in == null) {
            throw new IOException(
                "Arquivo config.properties não encontrado no classpath."
            );
        }

        try {
            properties.load(in);
        } finally {
            in.close();
        }

        validarConfiguracoes();
    }

    private void validarConfiguracoes() throws IOException {

        String[] obrigatorias = {
            "llm.baseUrl",
            "llm.apiKey",
            "llm.model",
            "llm.temperature",
            "llm.maxTokens",
            "llm.timeoutSeconds",
            "llm.estrategia"
        };

        for (String chave : obrigatorias) {

            String valor = properties.getProperty(chave);

            if (valor == null || valor.trim().isEmpty()) {
                throw new IOException(
                    "Configuração ausente: " + chave
                );
            }
        }

        try {

            double temperatura = getTemperature();
            int tokens = getMaxTokens();
            int timeout = getTimeoutSeconds();

            if (temperatura < 0 || temperatura > 2) {
                throw new IOException(
                    "Temperatura deve estar entre 0 e 2."
                );
            }

            if (tokens <= 0) {
                throw new IOException(
                    "maxTokens deve ser positivo."
                );
            }

            if (timeout <= 0) {
                throw new IOException(
                    "timeoutSeconds deve ser positivo."
                );
            }

        } catch (NumberFormatException e) {
            throw new IOException(
                "Temperatura, tokens ou timeout inválidos.", e
            );
        }

        if (!getEstrategia().equals("uma")) {
            throw new IOException(
                "A estratégia deve ser 'uma'."
            );
        }
    }

    public String getBaseUrl() {
        return properties.getProperty("llm.baseUrl");
    }

    public String getApiKey() {
        return properties.getProperty("llm.apiKey");
    }

    public String getModel() {
        return properties.getProperty("llm.model");
    }

    public double getTemperature() {
        return Double.parseDouble(
            properties.getProperty("llm.temperature")
        );
    }

    public int getMaxTokens() {
        return Integer.parseInt(
            properties.getProperty("llm.maxTokens")
        );
    }

    public int getTimeoutSeconds() {
        return Integer.parseInt(
            properties.getProperty("llm.timeoutSeconds")
        );
    }

    public String getEstrategia() {
        return properties.getProperty("llm.estrategia");
    }
}
