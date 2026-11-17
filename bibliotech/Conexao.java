import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    public static Connection conectar() throws SQLException {

        ConfiguracaoBanco configuracao =
            ConfiguracaoBanco.getInstancia();

        String usuario = configuracao.getUsuario();
        String senha = configuracao.getSenha();

        if (usuario == null || senha == null) {
            throw new SQLException(
                "Configure DB_USER e DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(
            configuracao.getUrl(),
            usuario,
            senha
        );
    }
}