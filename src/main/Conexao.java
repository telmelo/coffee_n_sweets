package main;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {

    private static final Properties config = carregar();

    private static Properties carregar() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("config.properties")) {
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            // na nuvem não há config.properties: as credenciais vêm das variáveis de ambiente
            if (vazio(System.getenv("DB_URL"))) {
                System.err.println("Não foi possível ler config.properties: " + e.getMessage());
                System.err.println("Copie config.properties.example para config.properties e ajuste os valores.");
            }
        }
        return p;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isEmpty();
    }

    // variável de ambiente tem prioridade; sem ela, usa o valor de config.properties
    private static String valor(String chave) {
        String ambiente = System.getenv(chave);
        return vazio(ambiente) ? config.getProperty(chave) : ambiente;
    }

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(
                valor("DB_URL"),
                valor("DB_USER"),
                valor("DB_PASSWORD"));
    }
}
