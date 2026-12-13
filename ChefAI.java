import java.util.ArrayList;
import java.util.Scanner;

public class ChefAI {

    public static void main(String[] args) {

        Scanner entrada = new Scanner(System.in);

        try {

            ConfigLoader config = new ConfigLoader();

            LLMClient llm = new LLMClient(
                config.getBaseUrl(),
                config.getApiKey(),
                config.getModel(),
                config.getTemperature(),
                config.getMaxTokens(),
                config.getTimeoutSeconds()
            );

            System.out.println("=== ChefAI ===");
            System.out.println("1 - Receitas rápidas");
            System.out.println("2 - Receitas saudáveis");
            System.out.print("Escolha: ");

            int escolha = Integer.parseInt(
                entrada.nextLine()
            );

            SugestorBase sugestor;

            if (escolha == 1) {
                sugestor = new SugestorRapido(llm);
            } else if (escolha == 2) {
                sugestor = new SugestorSaudavel(llm);
            } else {
                System.out.println("Opção inválida.");
                return;
            }

            System.out.print("Tipo de refeição: ");
            String tipoRefeicao = entrada.nextLine();

            Usuario usuario = new Usuario(tipoRefeicao);

            System.out.println(
                "Digite os ingredientes disponíveis."
            );
            System.out.println(
                "Digite fim para encerrar."
            );

            while (true) {

                System.out.print("Nome do ingrediente: ");
                String nome = entrada.nextLine();

                if (nome.equalsIgnoreCase("fim")) {
                    break;
                }

                System.out.print("Quantidade: ");
                double quantidade = Double.parseDouble(
                    entrada.nextLine()
                );

                System.out.print("Unidade: ");
                String unidade = entrada.nextLine();

                usuario.addIngrediente(
                    new Ingrediente(
                        nome,
                        quantidade,
                        unidade
                    )
                );
            }

            System.out.println(
                "Digite as restrições alimentares."
            );
            System.out.println(
                "Digite fim para encerrar."
            );

            while (true) {

                System.out.print("Restrição: ");
                String restricao = entrada.nextLine();

                if (restricao.equalsIgnoreCase("fim")) {
                    break;
                }

                usuario.addRestricao(restricao);
            }

            System.out.println(
                "\nGerando receitas, aguarde..."
            );

            ArrayList<Receita> receitas =
                sugestor.sugerir(usuario);

            for (Receita receita : receitas) {

                System.out.println("\n======================");
                System.out.println(receita.getNome());

                System.out.println(
                    "Tempo: "
                    + receita.getTempoPreparo()
                    + " minutos"
                );

                System.out.println("\nIngredientes:");

                for (Ingrediente ingrediente :
                    receita.getIngredientes()) {

                    System.out.println(
                        "- " + ingrediente.getNome()
                        + ": " + ingrediente.getQuantidade()
                        + " " + ingrediente.getMedida()
                    );
                }

                System.out.println("\nModo de preparo:");

                for (String etapa :
                    receita.getModoPreparo()) {

                    System.out.println("- " + etapa);
                }
            }

        } catch (Exception e) {

            System.out.println(
                "Erro no ChefAI: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {
            entrada.close();
        }
    }
}
