package ma.tp;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class App {
    static String status() throws SQLException {
        try (Connection db = DriverManager.getConnection(System.getenv("DB_URL"), "tp", System.getenv("DB_PASSWORD"));
             Statement query = db.createStatement();
             ResultSet row = query.executeQuery("SELECT current_database(), current_setting('server_version_num')::int / 10000")) {
            if (!row.next() || !"tp".equals(row.getString(1))) throw new SQLException("Base incorrecte");
            return "{\"status\":\"ok\",\"database\":\"tp\",\"postgres\":" + row.getInt(2) + "}";
        }
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(
            System.getenv().getOrDefault("BIND", "0.0.0.0"), port), 0);
        server.createContext("/api/status", exchange -> {
            int code = 200;
            String body;
            try {
                body = status();
            } catch (SQLException e) {
                System.err.println("SQLState " + e.getSQLState());
                code = 503;
                body = "{\"status\":\"unavailable\"}";
            }
            byte[] data = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(code, data.length);
            try (java.io.OutputStream out = exchange.getResponseBody()) { out.write(data); }
        });
        server.start();
    }
}
