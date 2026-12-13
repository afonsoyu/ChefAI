
public class SugestorRapido extends SugestorBase {

    public SugestorRapido(LLMClient llm) {
        super(llm);
    }

    @Override
    protected String getSystemPrompt() {

        return "Você é um assistente culinário especializado "
            + "em receitas rápidas e práticas. "
            + "Priorize preparações simples, com poucos passos, "
            + "ingredientes domésticos e tempo reduzido. "
            + "As receitas devem levar no máximo 30 minutos. "
            + "Respeite as restrições alimentares do usuário. "
            + "Não invente ingredientes disponíveis. "
            + "Retorne somente JSON válido, sem Markdown.";
    }
}
