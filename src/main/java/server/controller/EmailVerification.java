package server.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class EmailVerification {
    private static final Map<String, String> registerQueue = new HashMap<>();
    private static HttpServer server;

    static {
        try {
            server = HttpServer.create(new InetSocketAddress(2222), 0);
            server.createContext("/verify", new VerifyHandler());
            server.setExecutor(null);
            server.start();
        } catch (IOException e) {
            System.out.println("EmailVerificationServer : static");
            e.printStackTrace();
        }
    }

    public static void addToRegisterQueue(String token, String username) {
        registerQueue.put(token, username);
    }

    static class VerifyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response;
            String query = exchange.getRequestURI().getQuery();
            String token = query.split("=")[1];

            String username = registerQueue.get(token);
            boolean verified = username != null && UserController.verifyToken(token);

            String imagePath = String.valueOf(Paths.get("src/main/resources/Images/icon.png"));
            System.out.println(imagePath);
            response = "<html>\n" +
                    "   <head>\n" +
                    "       <title>" + (verified ? "Email Verified" : "Invalid Verification Link") + "</title>\n" +
                    "       <link rel=\"icon\" type=\"image/x-icon\" href=\"" + imagePath + "\">" +
                    "       <style>\n" +
                    "           body {\n" +
                    "               font-family: Gill Sans MT Condensed;\n" +
                    "               background-color: #e6c5c5;\n" +
                    "               text-align: center;\n" +
                    "               padding-top: 20px;\n" +
                    "           }\n" +
                    "           h1 {\n" +
                    "               color: #822c56;\n" +
                    "               font-size: 60px;\n" +
                    "           }\n" +
                    "           p {\n" +
                    "               font-size: 30px;\n" +
                    "           }\n" +
                    "       </style>\n" +
                    "   </head>\n" +
                    "   <body>\n" +
                    "       <h1>" + (verified ? "Email Verified" : "Invalid Verification Link") + "</h1>\n" +
                    "       <p>" + (verified ? "Your email has been successfully verified. You can now log in to your account." : "The verification link is invalid or has expired.") + "</p>\n" +
                    "   </body>\n" +
                    "</html>";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}