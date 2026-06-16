package server;

import server.controller.GameController;
import server.model.Game;
import server.model.Player;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;

public class GameServer {
    private static final ConcurrentLinkedQueue<Player> waitingList = new ConcurrentLinkedQueue<>();
    private static final HashMap<Game, StringBuilder> runningGames = new HashMap<>();
    private static int gameID;

    public static HashMap<Game, StringBuilder> getRunningGames() {
        return runningGames;
    }

    static {
        File directory = new File("src/main/resources/Games");
        File[] files = directory.listFiles();
        if (files == null) gameID = 0;
        else gameID = files.length;
    }

    public static boolean assertReady(Player player, boolean isPublic) {
        if (waitingList.contains(player.getEnemy())) {
            GameController.fillHand(player);
            GameController.fillHand(player.getEnemy());
            try {
                Files.createFile(Paths.get("src/main/resources/Players/" + player.getEnemy().getUsername() + "/startGame.txt"));
                Files.createFile(Paths.get("src/main/resources/Players/" + player.getUsername() + "/startGame.txt"));
            } catch (Exception e) {
                System.out.println("GameServer : startGame");
            }
            waitingList.remove(player.getEnemy());
            startGame(player, player.getEnemy(), isPublic);
            return true;
        } else {
            waitingList.add(player);
            return false;
        }
    }

    public static void startGame(Player player1, Player player2, boolean isPublic) {
        Game newGame = new Game(player1, player2, gameID++, isPublic);
        newGame.launchGame();
        runningGames.put(newGame, new StringBuilder(player1.getUsername() +
                " vs " + player2.getUsername() + " - " + (isPublic ? "public" : "private") + "\n"));
        String address = "src/main/resources/Games/" + newGame.getId() + ".txt";
        try {
            Files.createFile(Paths.get(address));
            FileWriter writer = new FileWriter(address);
            writer.write(player1.getUsername() + " vs " + player2.getUsername()
                    + " - " + (isPublic ? "public" : "private") + "\n");
            writer.close();
        } catch (Exception e) {
            System.out.println("GameServer : start game");
        }
        try {
            Files.createFile(Paths.get("src/main/resources/Players/" + newGame.getCurrentPlayer().getUsername() + "/turn.txt"));
        } catch (Exception e) {
            System.out.println("creating turn.txt in ");
        }
    }

    public static Game getGameForPlayer(Player player) {
        for (Map.Entry<Game, StringBuilder> entry : runningGames.entrySet())
            if (entry.getKey().getStarter().equals(player) || entry.getKey().getFollower().equals(player))
                return entry.getKey();
        return null;
    }

    public static void switchThread(String username) {
        if (Files.exists(Paths.get("src/main/resources/Players/", Player.getPlayerByName(username).getEnemy().getUsername(), "turn.txt")))
            return;
        Game game = Objects.requireNonNull(Player.getPlayerByName(username)).getGame();
        try {
            Files.delete(Paths.get("src/main/resources/Players/" + game.getCurrentPlayer().getUsername() + "/turn.txt"));
            game.setCurrentPlayer(game.getCurrentPlayer().getEnemy());
            Files.createFile(Paths.get("src/main/resources/Players/" + game.getCurrentPlayer().getUsername() + "/turn.txt"));
        } catch (Exception e) {
            System.out.println("GameServer : switch thread");
            e.printStackTrace();
        }
    }

    public static void appendLog(String username, String move) {
        Game game = Objects.requireNonNull(Player.getPlayerByName(username)).getGame();
        runningGames.get(game).append(move).append("\n");
        try {
            FileWriter writer = new FileWriter("src/main/resources/Games/" + game.getId() + ".txt", true);
            writer.write(move + "\n");
            writer.close();
        } catch (Exception e) {
            System.out.println("GameServer : append log");
        }
    }

    public static String getLog(String username) {
        Game game = Objects.requireNonNull(Player.getPlayerByName(username)).getGame();
        return runningGames.get(game).toString();
    }

    public static void resetLog(String username) {
        System.out.println("in reset log with " + username);
        runningGames.put(Objects.requireNonNull(Player.getPlayerByName(username)).getGame(), new StringBuilder(""));
    }

    public static void finishGame(String username){
        Player player = Player.getPlayerByName(username);
        assert player != null;
        runningGames.remove(player.getGame());
        player.reset();
    }

    public static ArrayList<String> getLives() {
        ArrayList<String> allLives = new ArrayList<>();
        for (Map.Entry<Game, StringBuilder> game : runningGames.entrySet())
            allLives.add("Game " + game.getKey().getId() + " - " +
                    ((game.getKey().isPublic()) ? "public" : "private"));
        return allLives;
    }

    public static String getLogForFirst(String username) {
        synchronized (GameServer.class) {
            Game game = Objects.requireNonNull(Player.getPlayerByName(username)).getGame();
            try (BufferedReader reader = new BufferedReader(new FileReader(
                    "src/main/resources/Games/" + game.getId() + ".txt"))) {
                String line, startingLog = "";
                while ((line = reader.readLine()) != null)
                    startingLog += line + "\n";
                reader.close();
                System.out.println("total log : " + startingLog);
                return startingLog;
            } catch (Exception e) {
                System.out.println("LiveStreamView : handleLiveStream");
                return "";
            }
        }
    }

    public static String getLogForLive(String gameID) {
        System.out.println("inside getLogForLive");
        for (Map.Entry<Game, StringBuilder> entry : runningGames.entrySet()) {
            System.out.println(entry.getKey().getId() + " this is game id");
            System.out.println(entry.getValue() + "this is game log");
            if (entry.getKey().getId() == Integer.parseInt(gameID))
                return getLog(entry.getKey().getCurrentPlayer().getUsername());
        }
        System.out.println("no game with such users");
        return null;
    }
}


