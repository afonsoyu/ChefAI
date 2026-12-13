public class LLMException extends Exception {

    public LLMException(String mensagem) {
        super(mensagem);
    }

    public LLMException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}