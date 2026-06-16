package server;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private Server(int port) {
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            while (true) {
                Socket socket = serverSocket.accept();
                Connection connection = new Connection(socket);
                connection.start();
            }
        } catch (Exception e) {
            System.out.println("Server : initialization faild");
        }
    }

    public static void main(String[] args) {
        new Server(5000);
    }
}