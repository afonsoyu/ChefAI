
public class SugestorSaudavel extends SugestorBase {

    public SugestorSaudavel(LLMClient llm) {
        super(llm);
    }

    @Override
    protected String getSystemPrompt() {

        return "Você é um assistente culinário especializado "
            + "em refeições equilibradas e saudáveis. "
            + "Priorize diversidade de ingredientes, "
            + "preparações simples e equilíbrio alimentar. "
            + "Evite alegações médicas ou promessas de saúde. "
            + "As receitas devem levar no máximo 30 minutos. "
            + "Respeite as restrições alimentares do usuário. "
            + "Retorne somente JSON válido, sem Markdown.";
    }
}
