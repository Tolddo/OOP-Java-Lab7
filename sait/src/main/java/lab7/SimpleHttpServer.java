package lab7;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class SimpleHttpServer {
    public static void main(String[] args) throws IOException {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        try (ServerSocket server = new ServerSocket(8081, 50, address)) {
            System.out.println("Сервер запущен: http://localhost:8081/");
            while (true) {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(3000);
                    handle(client);
                } catch (IOException e) {
                    System.out.println("Ошибка соединения: " + e.getMessage());
                }
            }
        }
    }

    private static void handle(Socket client) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
        OutputStream out = client.getOutputStream();
        String line = in.readLine();
        if (line == null) {
            return;
        }

        String[] parts = line.split(" ", 3);
        if (parts.length != 3 || !parts[0].equals("GET")) {
            out.write("HTTP/1.1 400 Bad Request\r\nContent-Length: 0\r\n\r\n".getBytes());
            return;
        }
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            // пропускаем заголовки запроса
        }
        String path = parts[1].split("\\?", 2)[0];
        switch (path) {
            case "/", "/index.html" -> send(out, "/index.html", "text/html; charset=UTF-8");
            case "/style.css" -> send(out, path, "text/css; charset=UTF-8");
            case "/cat.png", "/dog.png" -> send(out, path, "image/png");
            default -> notFound(out);
        }
    }

    private static void notFound(OutputStream out) throws IOException {
        out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\n\r\n".getBytes());
    }

    private static void send(OutputStream out, String path, String type) throws IOException {
        try (InputStream file = SimpleHttpServer.class.getResourceAsStream(path)) {
            if (file == null) {
                notFound(out);
                return;
            }
            byte[] data = file.readAllBytes();
            String header = "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: " + type + "\r\n"
                    + "Content-Length: " + data.length + "\r\n"
                    + "Connection: close\r\n\r\n";

            out.write(header.getBytes(StandardCharsets.US_ASCII));
            out.write(data);
            System.out.println("GET " + path + "  200 OK");
        }
    }
}
