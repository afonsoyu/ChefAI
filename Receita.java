import java.util.ArrayList;

public class Receita
{
    private ArrayList<Ingrediente> ingredientes;
    private String nome;
    private int tempoPreparo;
    private ArrayList<String> modoPreparo;

    public Receita(String nome, int tempoPreparo)
    {
        this.nome = nome;
        this.tempoPreparo = tempoPreparo;
        ingredientes = new ArrayList<Ingrediente>();
        modoPreparo = new ArrayList<String>();
    }

    
    public String getNome()
    {
        return nome;
    }
    
    public ArrayList<Ingrediente> getIngredientes()
    {
        return new ArrayList<Ingrediente>(ingredientes);
    }
    
    public ArrayList<String> getModoPreparo()
    {
        return new ArrayList<String>(modoPreparo);
    }
    
    public int getTempoPreparo()
    {
        return tempoPreparo;
    }
    
    public void addIngrediente(Ingrediente ingrediente){
        ingredientes.add(ingrediente);
    }
    
    public void addEtapa(String etapa)
    {
        modoPreparo.add(etapa);
    }
    
}