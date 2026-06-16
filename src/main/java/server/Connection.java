package server;

import com.google.gson.Gson;
import message.VargsMessage;
import server.model.Player;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import static java.lang.reflect.Modifier.isStatic;

public class Connection extends Thread {
    private static final ArrayList<Connection> allConnections = new ArrayList<>();
    private final Gson gson = new Gson();
    private final Socket socket;
    private DataInputStream inputStream;
    private DataOutputStream outputStream;
    private Player player;

    public Connection(Socket socket) {
        this.socket = socket;
        try {
            inputStream = new DataInputStream(socket.getInputStream());
            outputStream = new DataOutputStream(socket.getOutputStream());
        } catch (Exception e) {
            System.out.println("Connection : initialization failed");
        }
        allConnections.add(this);
    }

    @Override
    public void run() {
        while (true) {
            try {
                String jsonMessage = inputStream.readUTF();
                System.out.println("Received: " + jsonMessage);
                VargsMessage message = gson.fromJson(jsonMessage, VargsMessage.class);
                if (message.getMethodName().equals("loginUser"))
                    player = new Player((String) message.getFields().get(0));
                if (message.getMethodName().equals("logout")) {
                    player = null;
                    outputStream.writeUTF("");
                    continue;
                }
                Object result = processMessage(message);
                String response = gson.toJson(result);
                System.out.println(response);
                outputStream.writeUTF(response);
//                outputStream.flush();
            } catch (Exception e) {
                System.out.println("Connection \"ip=" +
                        socket.getInetAddress().getHostAddress() + " port=" +
                        socket.getPort() + "\" lost!");
                try {
                    Files.deleteIfExists(Paths.get("src/main/resources/Players/"
                            + player.getUsername() + "/startGame.txt"));
                    Files.deleteIfExists(Paths.get("src/main/resources/Players/"
                            + player.getUsername() + "/turn.txt"));
                } catch (Exception exc) {
                    System.out.println("failed to remove redundant files");
                }
                allConnections.remove(this);
                break;
            }
        }
    }

    private Object processMessage(VargsMessage message) {
        try {
            Class<?> clazz = Class.forName(message.getClassName());
            Method method = findMethod(clazz, message.getMethodName(), message.getFields().size());

            if (method != null) {
                Object instance = null;
                if (!isStatic(method.getModifiers()))
                    instance = clazz.getDeclaredConstructor().newInstance();
                return method.invoke(instance, message.getFields().toArray());
            } else {
                System.out.println("Method not found : " + message);
                return null;
            }
        } catch (Exception e) {
            System.out.println("Connection : processMessage");
            return e.getMessage();
        }
    }

    private Method findMethod(Class<?> clazz, String methodName, int paramNum) {
        for (Method method : clazz.getMethods())
            if (method.getName().equals(methodName) && method.getParameterCount() == paramNum)
                return method;
        return null;
    }

    public void close() {
        try {
            inputStream.close();
            outputStream.close();
            socket.close();
            allConnections.remove(this);
        } catch (Exception e) {
            System.out.println("Connection : error during closing");
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public DataOutputStream getSendBuffer() {
        return outputStream;
    }

    public DataInputStream getInputStream() {
        return inputStream;
    }

    public static Connection getConnectionByUserName(String username) {
        for (Connection connection : allConnections)
            if (connection.player != null && connection.player.getUsername().equals(username))
                return connection;
        return null;
    }

    public static ArrayList<Connection> getConnections() {
        return allConnections;
    }
}