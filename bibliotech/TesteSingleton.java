public class TesteSingleton {

    public static void main(String[] args) {

        ConfiguracaoBanco configuracao1 =
            ConfiguracaoBanco.getInstancia();

        ConfiguracaoBanco configuracao2 =
            ConfiguracaoBanco.getInstancia();

        System.out.println("=== TESTE SINGLETON ===");

        System.out.println(
            "Mesma instância? " +
            (configuracao1 == configuracao2)
        );

        System.out.println(
            "URL: " + configuracao1.getUrl()
        );
    }
}