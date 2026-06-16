package client;

import client.model.Chat;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import message.Message;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import message.VargsMessage;
import server.Connection;

import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import client.view.*;
import client.model.Player;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Client {
    private static Client runningClient;
    private static Player player;
    private static Connection connection;
    public static int gameID = -1;

    public static Client getRunningClient() {
        return runningClient;
    }

    public static void setRunningClient(Client runningClient) {
        Client.runningClient = runningClient;
    }

    private String sessionID;
    private Stage stage;
    private final Gson gson = new Gson();
    private RegisterView registerMenu;
    private final MainView mainMenu = new MainView();
    private final ProfileView profileMenu = new ProfileView();
    private final LiveStreamView liveStreamMenu = new LiveStreamView();
    private final ChampionshipView championshipMenu = new ChampionshipView();
    private final RequestView requestMenu = new RequestView();
    private final GameHistoryView gameHistoryMenu = new GameHistoryView();
    private final ScoreTableView scoreTableMenu = new ScoreTableView();
    private final PreGameView preGameMenu = new PreGameView();
    private final CardsView cardsMenu = new CardsView();
    private final DeckView deckMenu = new DeckView();
    private final LeadersView leadersMenu = new LeadersView();
    private final GameView gameMenu = new GameView();
    private final ChatView chatView = new ChatView();
    private Chat chat = new Chat();
    private boolean isNeutral = false;
    private boolean isFirstEnter = true;
    private boolean isPublic;
    private static String opponentName;

    public String getUsername() {
        return sessionID;
    }

    public static String getOpponentName() {
        return opponentName;
    }

    public Stage getStage() {
        return stage;
    }

    public RegisterView getRegisterMenu() {
        return registerMenu;
    }

    public MainView getMainMenu() {
        return mainMenu;
    }

    public ProfileView getProfileMenu() {
        return profileMenu;
    }

    public LiveStreamView getLiveStreamMenu() {
        return liveStreamMenu;
    }

    public ChampionshipView getChampionshipMenu() {
        return championshipMenu;
    }

    public RequestView getRequestMenu() {
        return requestMenu;
    }

    public GameHistoryView getGameHistoryMenu() {
        return gameHistoryMenu;
    }

    public ScoreTableView getScoreTableMenu() {
        return scoreTableMenu;
    }

    public PreGameView getPreGameMenu() {
        return preGameMenu;
    }

    public ChatView getChatView() {
        return chatView;
    }

    public CardsView getCardsMenu() {
        return cardsMenu;
    }

    public DeckView getDeckMenu() {
        return deckMenu;
    }

    public LeadersView getLeadersMenu() {
        return leadersMenu;
    }

    public GameView getGameMenu() {
        return gameMenu;
    }

    public static Player getPlayer() {
        return player;
    }

    public Chat getChat() {
        return chat;
    }

    public void setUsername(String username) {
        this.sessionID = username;
    }

    public static void setOpponentName(String opponentName) {
        Client.opponentName = opponentName;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setRegisterMenu(RegisterView registerMenu) {
        this.registerMenu = registerMenu;
    }

    public static void setPlayer(Player player) {
        Client.player = player;
    }

    public boolean isNeutral() {
        return isNeutral;
    }

    public boolean isFirstEnter() {
        return isFirstEnter;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setNeutral(boolean neutral) {
        isNeutral = neutral;
    }

    public void setFirstEnter(boolean firstEnter) {
        isFirstEnter = firstEnter;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public static BackgroundImage getMenuBackground(Pane pane) {
        Image image = new Image(Objects.requireNonNull(RegisterView.class.getResource("/Images/register.jpg"))
                .toExternalForm(), pane.getPrefWidth(), pane.getPrefHeight(), false, false);
        return new BackgroundImage(image, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT);
    }

    public static BackgroundImage getBoard(Pane pane) {
        Image image = new Image(Objects.requireNonNull(RegisterView.class.getResource("/Images/boardGame.jpg"))
                .toExternalForm(), pane.getPrefWidth(),
                pane.getPrefHeight(), false, false);
        return new BackgroundImage(image, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT);
    }

    public static Image getIcon() {
        return new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icon.png")).toExternalForm());
    }

    public static void alert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void checkRequest(Timeline timeline, Pane pane) {
        Path path = Paths.get("src/main/resources/Players/" + sessionID + "/request.txt");
        if (Files.exists(path))
            Platform.runLater(() -> {
                try {
                    timeline.stop();
                    showRequest(path, timeline, pane);
                } catch (Exception e) {
                    System.out.println("Client : checkRequest");
                }
            });
    }

    private void showRequest(Path path, Timeline timeline, Pane pane) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(path.toFile()));
        String[] data = reader.readLine().split(" ");
        String username = data[0];
        isPublic = Boolean.parseBoolean(data[1]);
        reader.close();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Game Request");
        alert.setHeaderText("Game request from: " + username);
        alert.setContentText("Do you want to accept the game request?");
        alert.showAndWait();

        if (!alert.getResult().getButtonData().isCancelButton()) {
            opponentName = username;
            timeline.stop();
            Files.createFile(Paths.get("src/main/resources/Players/" + username + "/acceptRequest.txt"));
            setNeutral(false);
            setFirstEnter(true);
            Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
            overlay.setOpacity(0.8);
            Label label = new Label("Please wait...");
            label.setLayoutX(401);
            label.setLayoutY(251);
            label.setStyle("-fx-font-size: 50; -fx-font-family: 'Gill Sans MT Condensed';-fx-text-fill: #c9a24f");

            pane.getChildren().add(overlay);
            pane.getChildren().add(label);

            Files.deleteIfExists(path);
            Platform.runLater(() -> {
                Timeline delayTimeline = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
                    try {
                        setRunningClient(this);
                        preGameMenu.start(stage);
                        pane.getChildren().remove(label);
                        pane.getChildren().remove(overlay);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }));
                delayTimeline.play();
            });

        } else {
            Files.deleteIfExists(path);
            mainMenu.resetTimeLine();
            gameHistoryMenu.resetTimeLine();
            profileMenu.resetTimeLine();
            requestMenu.resetTimeLine();
            scoreTableMenu.resetTimeLine();
            Files.createFile(Paths.get("src/main/resources/Players/" + username + "/denyRequest.txt"));
        }
    }

    public boolean checkFinishGame() {
        return Files.exists(Paths.get("src/main/resources/Players/" + player.getEnemy().getUsername() + "/startGame.txt"));
    }

    public void saveDataAndClose() {
        connection.close();
        System.exit(0);
    }

    public void sendRequest(String className, String methodName, Object... fields) {
        VargsMessage message = new VargsMessage
                (className, methodName, fields);
        try {
            connection.getSendBuffer().writeUTF(gson.toJson(message));
        } catch (Exception e) {
            System.out.println("Sending " + message + " failed!");
        }
    }

    public Object getObjectAnswer() {
        String message = "";
        try {
            message = connection.getInputStream().readUTF();
        } catch (Exception e) {
            System.out.println("Receiving message failed!");
        }
        return new Gson().fromJson(message, Object.class);
    }

    public ArrayList<String> getArrayListAnswer() {
        String message = "";
        try {
            message = connection.getInputStream().readUTF();
        } catch (Exception e) {
            System.out.println("Receiving message failed!");
        }

        ArrayList<String> result = new ArrayList<>();
        try {
            Gson gson = new Gson();
            result = gson.fromJson(message, new TypeToken<ArrayList<String>>() {
            }.getType());
        } catch (Exception e) {
            System.out.println("Error parsing JSON");
        }
        return result;
    }

    public HashMap<String, Integer> getMapAnswer() {
        String message = "";
        try {
            message = connection.getInputStream().readUTF();
        } catch (Exception e) {
            System.out.println("Receiving message failed!");
        }
        return new Gson().fromJson(message, new TypeToken<HashMap<String, Integer>>() {
        }.getType());
    }

    public Map<String, List<String>> getMultiMapAnswer() {
        String message = "";
        try {
            message = connection.getInputStream().readUTF();
        } catch (Exception e) {
            System.out.println("Receiving message failed!");
        }
        return new Gson().fromJson(message, new TypeToken<Map<String, List<String>>>() {
        }.getType());
    }

    public HashMap<Integer, String> getMapCardAnswer() {
        String message = "";
        try {
            message = connection.getInputStream().readUTF();
        } catch (Exception e) {
            System.out.println("Receiving message failed!");
        }
        return new Gson().fromJson(message, new TypeToken<HashMap<Integer, String>>() {
        }.getType());
    }

    public ArrayList<Message> getChatAnswer() {
        String message;
        try {
            message = connection.getInputStream().readUTF();
        } catch (IOException e) {
            System.out.println("Receiving message failed: " + e.getMessage());
            return new ArrayList<>();
        }

        if (!message.isEmpty()) {
            Gson gson = new Gson();
            JsonElement jsonElement = gson.fromJson(message, JsonElement.class);
            if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                ArrayList<Message> messages = new ArrayList<>();
                for (JsonElement element : jsonArray) {
                    if (element.isJsonObject()) {
                        JsonObject jsonObject = element.getAsJsonObject();
                        String content = jsonObject.get("content").getAsString();
                        String senderName = jsonObject.get("senderName").getAsString();
                        String sentTime = jsonObject.get("sentTime").getAsString();
                        messages.add(new Message(content, senderName, sentTime));
                    } else {
                        System.out.println("Unexpected field type: " + element);
                    }
                }
                return messages;
            } else if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                ArrayList<Message> fields = new ArrayList<>();
                JsonArray fieldsArray = jsonObject.getAsJsonArray("fields");
                for (JsonElement fieldElement : fieldsArray) {
                    if (fieldElement.isJsonObject()) {
                        JsonObject fieldObject = fieldElement.getAsJsonObject();
                        String content = fieldObject.get("content").getAsString();
                        String senderName = fieldObject.get("senderName").getAsString();
                        String sentTime = fieldObject.get("sentTime").getAsString();
                        fields.add(new Message(content, senderName, sentTime));
                    } else {
                        System.out.println("Unexpected field type: " + fieldElement);
                    }
                }
                return fields;
            } else {
                System.out.println("Unexpected JSON data: " + jsonElement);
                return new ArrayList<>();
            }
        } else {
            return new ArrayList<>();
        }
    }

    public ArrayList<Message> getReplyChatAnswer() {
        String message;
        try {
            message = connection.getInputStream().readUTF();
        } catch (IOException e) {
            System.out.println("Receiving message failed: " + e.getMessage());
            return new ArrayList<>();
        }

        if (!message.isEmpty()) {
            Gson gson = new Gson();
            JsonElement jsonElement = gson.fromJson(message, JsonElement.class);
            if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                ArrayList<Message> messages = new ArrayList<>();
                for (JsonElement element : jsonArray) {
                    if (element.isJsonObject()) {
                        JsonObject jsonObject = element.getAsJsonObject();
                        String content = jsonObject.get("content").getAsString();
                        String senderName = jsonObject.get("senderName").getAsString();
                        String sentTime = jsonObject.get("sentTime").getAsString();
                        String repliedContent = jsonObject.get("repliedContent").getAsString();
                        String repliedSender = jsonObject.get("repliedSender").getAsString();
                        String repliedTime = jsonObject.get("repliedTime").getAsString();
                        messages.add(new Message(repliedContent, repliedSender, repliedTime, content, senderName, sentTime));
                    } else {
                        System.out.println("Unexpected field type: " + element);
                    }
                }
                return messages;
            } else if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                ArrayList<Message> fields = new ArrayList<>();
                JsonArray fieldsArray = jsonObject.getAsJsonArray("fields");
                for (JsonElement fieldElement : fieldsArray) {
                    if (fieldElement.isJsonObject()) {
                        JsonObject fieldObject = fieldElement.getAsJsonObject();
                        String content = fieldObject.get("content").getAsString();
                        String senderName = fieldObject.get("senderName").getAsString();
                        String sentTime = fieldObject.get("sentTime").getAsString();
                        String repliedContent = jsonObject.get("repliedContent").getAsString();
                        String repliedSender = jsonObject.get("repliedSender").getAsString();
                        String repliedTime = jsonObject.get("repliedTime").getAsString();

                        fields.add(new Message(repliedContent, repliedSender, repliedTime, content, senderName, sentTime));
                    } else {
                        System.out.println("Unexpected field type: " + fieldElement);
                    }
                }
                return fields;
            } else {
                System.out.println("Unexpected JSON data: " + jsonElement);
                return new ArrayList<>();
            }
        } else {
            return new ArrayList<>();
        }
    }


    public static void main(String[] args) {
        try {
            connection = new Connection(new Socket("localhost", 5000));
            runningClient = new Client();
            RegisterView.main(args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}