import java.util.ArrayList;


public class Usuario
{
    private ArrayList<Ingrediente> ingredientesDisponiveis;
    private ArrayList<String> restricoesAlimentares;
    private String tipoRefeicao;

    public Usuario(String tipoRefeicao)
    {
        ingredientesDisponiveis = new ArrayList<Ingrediente>();
        restricoesAlimentares = new ArrayList<String>();
        this.tipoRefeicao = tipoRefeicao;
    }

    public ArrayList<Ingrediente> getIngredientesDisponiveis()
    {
        return new ArrayList<Ingrediente>(ingredientesDisponiveis);
    }

    public ArrayList<String> getRestricoesAlimentares()
    {
        return new ArrayList<String>(restricoesAlimentares);
    }

    public String getTipoRefeicao()
    {
        return tipoRefeicao;
    }

    public void addIngrediente(Ingrediente ingrediente)
    {
        ingredientesDisponiveis.add(ingrediente);
    }

    public void addRestricao(String restricao)
    {
        restricoesAlimentares.add(restricao);
    }

    public void setTipoRefeicao(String tipo)
    {
        tipoRefeicao = tipo;
    }
}
