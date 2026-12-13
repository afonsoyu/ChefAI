public class Ingrediente
{
 
    private double quantidade;
    private String nome;
    private String medida;

    
    /**
     * Construtor para objetos da classe Ingrediente
     */
    public Ingrediente(String nome, double quantidade, String medida)
    {
        // inicializa variáveis de instância
        if(quantidade > 0)
            this.quantidade = quantidade;
        else
            quantidade = 0;
        this.nome = nome;
        this.medida = medida;
    }
    public double getQuantidade()
    {
        return quantidade;
    }
    public String getNome()
    {
        return nome;
    }
    public String getMedida()
    {
        return medida;
    }
}