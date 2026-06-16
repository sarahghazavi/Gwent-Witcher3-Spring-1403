package client.view;

import client.Client;
import client.controller.GameController;
import client.model.GameOrders;
import client.model.SimulatedDropArea;
import client.model.SimulatedCard;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import message.Message;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static client.model.SimulatedDropArea.*;

public class LiveStreamView extends Application {
    @FXML
    Button chatButton;
    @FXML
    private Button backButton;
    @FXML
    private Pane pane;
    private Client client;
    private Timeline timeline;
    @FXML
    ComboBox combo;
    private Pane board;
    private int mode;
    private String previousChoice = null;
    private String prevMoves = "";
    private String playerUp, playerDown;
    private ImageView[] imageViews;
    private Label[] labels;
    private ArrayList<SimulatedCard> boardCards;
    private ArrayList<String> allMoves;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/LiveStream.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));

        Scene scene = new Scene(pane);
        primaryStage.setTitle("Live Stream");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        primaryStage.show();

        client = Client.getRunningClient();
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);

        board = new Pane();
        board.setPrefSize(500, 315);
        board.setLayoutX(250);
        board.setLayoutY(160);

        mode = 1;
        boardCards = new ArrayList<>();
        labels = new Label[13];
        imageViews = new ImageView[28];

        if (Client.gameID == -1) {
            chatButton.setVisible(true);
            try {
                client.sendRequest("server.GameServer", "getLives");
                combo.getItems().addAll(client.getArrayListAnswer());
            } catch (Exception e) {
                System.out.println("LiveStreamView : initialize");
            }
            combo.setValue("Choose Game");
            combo.setOnAction(event -> {
                String currentSelection = (String) combo.getValue();
                if (!currentSelection.equals("Choose Game") && !currentSelection.equals(previousChoice)) {
                    previousChoice = currentSelection;
                    handleLiveStream();
                }
            });
        } else {
            chatButton.setVisible(false);
            combo.setVisible(false);
            pane.setOnMouseClicked(event -> {
                handleLiveStream();
                pane.setOnMouseClicked(null);
            });
        }
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    private void handleLiveStream() {
        if (!Objects.equals(timeline, null))
            timeline.stop();
        reset();

        boolean isPublic = true;
        int gameID;
        if (Client.gameID == -1) {
            Matcher gameMatcher = GameOrders.GAME.getMatcher(previousChoice);
            gameMatcher.find();
            if (gameMatcher.group("access").equals("private"))
                isPublic = false;
            gameID = Integer.parseInt(gameMatcher.group("gameID"));
        } else
            gameID = Client.gameID;

        try (BufferedReader reader = new BufferedReader(new FileReader(
                "src/main/resources/Games/" + gameID + ".txt"))) {
            Matcher matcher = GameOrders.PLAYERS.getMatcher(reader.readLine());
            matcher.find();
            playerDown = matcher.group("playerDown");
            playerUp = matcher.group("playerUp");
        } catch (Exception e) {
            System.out.println("LiveStreamView : handleLiveStream");
        }

        if (!isPublic) {
            client.sendRequest("server.controller.UserController",
                    "getArrayFields", client.getUsername(), "friends");
            ArrayList<String> friends = client.getArrayListAnswer();
            if (!friends.contains(playerDown) || !friends.contains(playerUp)) {
                Client.alert(Alert.AlertType.ERROR, "Live Stream",
                        "This game is private!", "You can't watch it.");
                return;
            }
        }

        if (Client.gameID != -1) {
            try (BufferedReader reader = new BufferedReader(new FileReader(
                    "src/main/resources/Games/" + gameID + ".txt"))) {
                String log;
                while ((log = reader.readLine()) != null)
                    prevMoves += log + "\n";
                allMoves = new ArrayList<>(Arrays.asList(prevMoves.split("\n")));
                reader.close();
                System.out.println("total log : " + prevMoves);
            } catch (Exception e) {
                System.out.println("LiveStreamView : handleLiveStream");
            }
        }

        setUpStream();
        if (!pane.getChildren().contains(board))
            pane.getChildren().add(board);

        timeline = new Timeline(new KeyFrame(Duration.seconds((Client.gameID != -1) ? 1 : 2),
                event -> updateBoard(false)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void setUpStream() {
        board.setOnMouseClicked(this::maximizePane);
        board.setBackground(new Background(Client.getBoard(board)));
        handleLabels();
        handleImages();
        updateBoard(true);
    }

    private void handleLabels() {
        String yellowSmall = "-fx-font-family: sans serif; -fx-font-size: 6; -fx-text-fill: #c9a24f;";
        String white = "-fx-font-family: sans serif; -fx-font-size: 6; -fx-text-fill: #000000; -fx-font-weight: bold;";

        labels[0] = GameController.getLabel(playerDown, 52, 201, yellowSmall); // player's name
        labels[1] = GameController.getLabel(playerUp, 52, 87, yellowSmall); // enemy's name

        Client.getRunningClient().sendRequest("server.controller.UserController",
                "getUserField", playerDown, "faction");
        String playerDownFaction = (String) Client.getRunningClient().getObjectAnswer();
        Client.getRunningClient().sendRequest("server.controller.UserController",
                "getUserField", playerUp, "faction");
        String playerUpFaction = (String) Client.getRunningClient().getObjectAnswer();

        labels[2] = GameController.getLabel(playerDownFaction, 52, 208, yellowSmall); // player's faction
        labels[3] = GameController.getLabel(playerUpFaction, 52, 94, yellowSmall); // enemy's faction
        labels[4] = GameController.getLabel("0", 138, 16, white); // enemy's siege
        labels[5] = GameController.getLabel("0", 138, 54, white); // enemy's ranged
        labels[6] = GameController.getLabel("0", 138, 95, white); // enemy's close
        labels[7] = GameController.getLabel("0", 138, 138, white); // player's close
        labels[8] = GameController.getLabel("0", 138, 177, white); // player's ranged
        labels[9] = GameController.getLabel("0", 138, 217, white); // player's siege
        labels[10] = GameController.getLabel("0", 116, 91, white); // enemy's total score
        labels[11] = GameController.getLabel("0", 116, 209, white); // player's total score
        labels[12] = GameController.getLabel("", 275, 250, "-fx-font-family: ravie; -fx-font-size: 28; " +
                "-fx-text-fill: #c9a24f; -fx-font-weight: bold; -fx-text-alignment: CENTER;"); // redraw
        labels[12].setVisible(false);
        board.getChildren().addAll(labels);
    }

    private void handleImages() {
        imageViews[0] = GameController.getImageView("/Images/icons/on.png",
                10, 10, 85, 191); // player's heart
        imageViews[1] = GameController.getImageView("/Images/icons/on.png",
                10, 10, 74, 191); // player's heart
        imageViews[2] = GameController.getImageView("/Images/icons/on.png",
                10, 10, 85, 103); // enemy's heart
        imageViews[3] = GameController.getImageView("/Images/icons/on.png",
                10, 10, 74, 103); // enemy's heart
        imageViews[4] = GameController.getImageView("/Images/icons/player.png",
                25, 27, 17, 191); // player's avatar
        imageViews[5] = GameController.getImageView("/Images/icons/player.png",
                25, 27, 17, 88); // enemy's avatar
        imageViews[6] = GameController.getImageView("/Images/icons/playerBorder.png",
                25, 27, 22, 191); // player's avatar
        imageViews[7] = GameController.getImageView("/Images/icons/playerBorder.png",
                25, 27, 22, 88); // enemy's avatar
        imageViews[8] = GameController.getImageView("/Images/icons/" + labels[2].getText().
                        replaceAll(" ", "").toLowerCase() + ".png",
                10, 10, 20, 87); // player's faction
        imageViews[9] = GameController.getImageView("/Images/icons/" + labels[3].getText().
                        replaceAll(" ", "").toLowerCase() + ".png",
                10, 10, 20, 208); // enemy's faction
        imageViews[10] = GameController.getImageView("/Images/icons/deck" + labels[2].getText().
                        replaceAll(" ", "").toLowerCase() + ".jpg",
                41, 26, 450, 242); // player's deck
        imageViews[11] = GameController.getImageView("/Images/icons/deck" + labels[3].getText().
                        replaceAll(" ", "").toLowerCase() + ".jpg",
                41, 26, 450, 20); // enemy's deck
        imageViews[12] = GameController.getImageView("/Images/icons/scoreop.png",
                9, 9, 458, 273); // player's backGround
        imageViews[13] = GameController.getImageView("/Images/icons/scoreop.png",
                9, 9, 458, 51); // enemy's backGround

        Client.getRunningClient().sendRequest("server.controller.UserController",
                "getUserField", playerDown, "leader");
        String playerDownLeader = (String) Client.getRunningClient().getObjectAnswer();
        Client.getRunningClient().sendRequest("server.controller.UserController",
                "getUserField", playerUp, "leader");
        String playerUpLeader = (String) Client.getRunningClient().getObjectAnswer();

        imageViews[14] = GameController.getImageView("/Cards/Leaders/" +
                        playerDownLeader.replaceAll(" ", "") + ".jpg",
                41, 26, 36, 241); // player's leader
        imageViews[15] = GameController.getImageView("/Cards/Leaders/" +
                        playerUpLeader.replaceAll(" ", "") + ".jpg",
                41, 26, 36, 22); // enemy's leader
        imageViews[16] = GameController.getImageView("/Images/icons/leaderActive.png",
                10, 10, 68, 257); // player's leader ability
        imageViews[17] = GameController.getImageView("/Images/icons/leaderActive.png",
                10, 10, 68, 38); // enemy's leader ability
        imageViews[18] = GameController.getImageView("/Images/icons/cardcount.png",
                7, 7, 54, 193); // player's hand
        imageViews[19] = GameController.getImageView("/Images/icons/cardcount.png",
                7, 7, 54, 105); // enemy's hand
        imageViews[20] = GameController.getImageView("/Images/icons/highscore.png",
                19, 22, 107, 89); // max score
        imageViews[21] = GameController.getImageView("/Images/icons/animationFrost.png",
                38, 215, 182, 124); // player close combat
        imageViews[22] = GameController.getImageView("/Images/icons/animationFrost.png",
                38, 215, 182, 80); // enemy close combat
        imageViews[23] = GameController.getImageView("/Images/icons/animationFog.png",
                38, 215, 182, 162); // player ranged
        imageViews[24] = GameController.getImageView("/Images/icons/animationFog.png",
                38, 215, 182, 40); // enemy ranged
        imageViews[25] = GameController.getImageView("/Images/icons/animationRain.png",
                38, 215, 182, 203); // player siege
        imageViews[26] = GameController.getImageView("/Images/icons/animationRain.png",
                38, 215, 182, 3); // enemy siege
        imageViews[27] = GameController.getImageView("/Images/line.jpg",
                4, 60, 28, 220); // who's turn
        imageViews[21].setVisible(false);
        imageViews[22].setVisible(false);
        imageViews[23].setVisible(false);
        imageViews[24].setVisible(false);
        imageViews[25].setVisible(false);
        imageViews[26].setVisible(false);
        board.getChildren().addAll(imageViews);
    }

    private void updateBoard(boolean firstSetUp) {
        String[] newMoves;
        if (Client.gameID == -1) {
            String log;
            if (firstSetUp)
                client.sendRequest("server.GameServer", "getLogForFirst", playerUp);
            else
                client.sendRequest("server.GameServer", "getLog", playerUp);
            log = (String) client.getObjectAnswer();
            if (log.equals(prevMoves))
                return;
            prevMoves = log;
            newMoves = prevMoves.split("\n");
        } else {
            newMoves = new String[1];
            newMoves[0] = allMoves.get(0);
            allMoves.remove(0);
        }

        for (String move : newMoves) {
            Matcher matcher;
            if ((matcher = GameOrders.ADD.getMatcher(move)).matches()) {
                if (SimulatedCard.getCardByID(Integer.parseInt(matcher.group("id"))) != null)
                    continue;
                SimulatedCard card = new SimulatedCard(matcher.group("cardName"),
                        Integer.parseInt(matcher.group("id")));
                SimulatedDropArea dropArea = findDropPlace(matcher.group("playerName"),
                        Integer.parseInt(matcher.group("index")));

                card.setDropArea(dropArea);
                card.getCard().setX(dropArea.getTargetX(SimulatedCard.WIDTH * mode, card.getId()));
                card.getCard().setY(dropArea.getTargetY());
                card.getCard().setFitHeight(SimulatedCard.HEIGHT * mode);
                card.getCard().setFitWidth(SimulatedCard.WIDTH * mode);
                handleWeatherCard(card.getName());
                System.out.println("here we have card " + card.getName() + " placing " +
                        card.getCard().getX() + " " + card.getCard().getY() + " " +
                        card.getCard().getFitWidth() + " " + card.getCard().getFitHeight());

                board.getChildren().add(card.getCard());
                boardCards.add(card);
            } else if ((matcher = GameOrders.REMOVE.getMatcher(move)).matches()) {
                if (SimulatedCard.getCardByID(Integer.parseInt(matcher.group("id"))) == null)
                    continue;
                SimulatedCard card = SimulatedCard.getCardByID(Integer.parseInt(matcher.group("id")));
                assert card != null;
                board.getChildren().remove(card.getCard());
                boardCards.remove(card);
                SimulatedCard.deleteCard(card);
                card.getDropArea().deleteCard(card.getId());
            } else if ((matcher = GameOrders.SET_SCORE.getMatcher(move)).matches()) {
                if (playerDown.equals(matcher.group("playerName"))) {
                    labels[4].setText(matcher.group("enemySiege"));
                    labels[5].setText(matcher.group("enemyRanged"));
                    labels[6].setText(matcher.group("enemyClose"));
                    labels[7].setText(matcher.group("playerClose"));
                    labels[8].setText(matcher.group("playerRanged"));
                    labels[9].setText(matcher.group("playerSiege"));
                } else {
                    labels[4].setText(matcher.group("playerSiege"));
                    labels[5].setText(matcher.group("playerRanged"));
                    labels[6].setText(matcher.group("playerClose"));
                    labels[7].setText(matcher.group("enemyClose"));
                    labels[8].setText(matcher.group("enemyRanged"));
                    labels[9].setText(matcher.group("enemySiege"));
                }

                labels[10].setText(String.valueOf(Integer.parseInt(labels[4].getText()) +
                        Integer.parseInt(labels[5].getText()) + Integer.parseInt(labels[6].getText())));
                labels[11].setText(String.valueOf(Integer.parseInt(labels[7].getText()) +
                        Integer.parseInt(labels[8].getText()) + Integer.parseInt(labels[9].getText())));
                if (Integer.parseInt(labels[10].getText()) > Integer.parseInt(labels[11].getText()))
                    imageViews[20].setY((mode == 2) ? 179 : 89);
                else
                    imageViews[20].setY((mode == 2) ? 413 : 206);
            } else if ((matcher = GameOrders.ELIMINATE_LEADER.getMatcher(move)).matches()) {
                if (playerUp.equals(matcher.group("enemyName")))
                    imageViews[17].setVisible(false);
                else
                    imageViews[16].setVisible(false);
            } else if (GameOrders.CHANGE_TURN.matches(move)) {
                if (imageViews[27].getY() == 220 * mode)
                    imageViews[27].setY(117 * mode);
                else
                    imageViews[27].setY(220 * mode);
            } else if ((matcher = GameOrders.END_GAME.getMatcher(move)).matches()) {
                pane.getChildren().add(getOverlay());
                pane.getChildren().remove(backButton);
                pane.getChildren().add(backButton);
                board.getChildren().remove(labels[12]);
                pane.getChildren().add(labels[12]);
                labels[12].setStyle("-fx-font-family: ravie; -fx-font-size: 40; " +
                        "-fx-text-fill: #c9a24f; -fx-font-weight: bold; -fx-text-alignment: CENTER;");
                labels[12].setLayoutX(265);
                labels[12].setLayoutY(250);
                if (matcher.group("tie") != null)
                    labels[12].setText("It was a tie!");
                else
                    labels[12].setText(matcher.group("winner") + " won the game!");
                labels[12].setVisible(true);
                timeline.stop();
            } else if (GameOrders.CLEAR_WEATHER.matches(move)) {
                imageViews[21].setVisible(false);
                imageViews[22].setVisible(false);
                imageViews[23].setVisible(false);
                imageViews[24].setVisible(false);
                imageViews[25].setVisible(false);
                imageViews[26].setVisible(false);
            } else if ((matcher = GameOrders.LOSE_LIFE.getMatcher(move)).matches()) {
                if (matcher.group("playerName").equals(playerDown))
                    imageViews[0].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/off.png")).toExternalForm()));
                else
                    imageViews[2].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/off.png")).toExternalForm()));
            } else if ((matcher = GameOrders.RESET_LIFE.getMatcher(move)).matches()) {
                if (matcher.group("playerName").equals(playerDown))
                    imageViews[0].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
                else
                    imageViews[2].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
            } else if ((matcher = GameOrders.MESSAGE.getMatcher(move)).matches())
                client.getChat().updateChat(new Message(matcher.group("content")
                        , matcher.group("senderName"), matcher.group("time")));
            else if ((matcher = GameOrders.REPLY_MESSAGE.getMatcher(move)).matches())
                client.getChat().updateChat(new Message(matcher.group("replyContent")
                        , matcher.group("replySender"), matcher.group("replyTime"), matcher.group("content")
                        , matcher.group("senderName"), matcher.group("time")));
        }
    }

    private SimulatedDropArea findDropPlace(String playerName, int index) {
        switch (index) {
            case 0:
                if (playerName.equals(playerDown))
                    return closeCombatPlacePlayer;
                return closeCombatPlaceEnemy;
            case 1:
                if (playerName.equals(playerDown))
                    return rangedPlacePlayer;
                return rangedPlaceEnemy;
            case 2:
                if (playerName.equals(playerDown))
                    return siegePlacePlayer;
                return siegePlaceEnemy;
            case 3:
                if (playerName.equals(playerDown))
                    return closeCornerPlayer;
                return closeCornerEnemy;
            case 4:
                if (playerName.equals(playerDown))
                    return rangedCornerPlayer;
                return rangedCornerEnemy;
            case 5:
                if (playerName.equals(playerDown))
                    return siegeCornerPlayer;
                return siegeCornerEnemy;
            default:
                return weatherPlace;
        }
    }

    private void handleWeatherCard(String cardName) {
        switch (cardName) {
            case "Biting Frost":
                imageViews[21].setVisible(true);
                imageViews[22].setVisible(true);
                break;
            case "Impenetrable Fog":
                imageViews[23].setVisible(true);
                imageViews[24].setVisible(true);
                break;
            case "Torrential Rain":
                imageViews[25].setVisible(true);
                imageViews[26].setVisible(true);
                break;
            case "Skellige Storm":
                imageViews[23].setVisible(true);
                imageViews[24].setVisible(true);
                imageViews[25].setVisible(true);
                imageViews[26].setVisible(true);
                break;
        }
    }

    private void maximizePane(MouseEvent event) {
        board.setLayoutX(0);
        board.setLayoutY(0);
        board.setPrefSize(1000, 630);
        board.setBackground(new Background(Client.getBoard(board)));
        resizeBoard(2);
        board.setOnMouseClicked(this::minimizePane);
        mode = 2;
    }

    private void minimizePane(MouseEvent event) {
        board.setPrefSize(500, 315);
        board.setLayoutX(250);
        board.setLayoutY(160);
        board.setBackground(new Background(Client.getBoard(board)));
        resizeBoard(0.5);
        board.setOnMouseClicked(this::maximizePane);
        mode = 1;
    }

    private void resizeBoard(double mode) {
        for (Label label : labels) {
            if (label.equals(labels[12])) continue;
            label.setLayoutX(label.getLayoutX() * mode);
            label.setLayoutY(label.getLayoutY() * mode);
            label.setPrefWidth(label.getPrefWidth() * mode + (mode == 1 ? -20 : 20));
            label.setPrefHeight(label.getPrefHeight() * mode);
            String style = label.getStyle();
            Pattern pattern = Pattern.compile("-fx-font-size: (\\d+);");
            Matcher matcher = pattern.matcher(style);
            if (matcher.find()) {
                int originalSize = Integer.parseInt(matcher.group(1));
                int newSize = (int) (originalSize * mode);
                System.out.println("size:" + newSize);
                label.setStyle(style.replaceFirst("-fx-font-size: (\\d+);",
                        "-fx-font-size: " + newSize + ";"));
            }
        }

        for (ImageView imageView : imageViews) {
            imageView.setX(imageView.getX() * mode);
            imageView.setY(imageView.getY() * mode);
            imageView.setFitWidth(imageView.getFitWidth() * mode);
            imageView.setFitHeight(imageView.getFitHeight() * mode);
        }

        closeCombatPlaceEnemy.resizeArea(mode);
        closeCombatPlacePlayer.resizeArea(mode);
        closeCornerEnemy.resizeArea(mode);
        closeCornerPlayer.resizeArea(mode);
        rangedPlaceEnemy.resizeArea(mode);
        rangedPlacePlayer.resizeArea(mode);
        rangedCornerEnemy.resizeArea(mode);
        rangedCornerPlayer.resizeArea(mode);
        siegePlaceEnemy.resizeArea(mode);
        siegePlacePlayer.resizeArea(mode);
        siegeCornerEnemy.resizeArea(mode);
        siegeCornerPlayer.resizeArea(mode);
        weatherPlace.resizeArea(mode);

        for (SimulatedCard card : boardCards) {
            ImageView imageView = card.getCard();
            imageView.setX(imageView.getX() * mode);
            imageView.setY(imageView.getY() * mode);
            imageView.setFitWidth(imageView.getFitWidth() * mode);
            imageView.setFitHeight(imageView.getFitHeight() * mode);
        }
    }

    private Rectangle getOverlay() {
        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.8);
        return overlay;
    }

    private void reset() {
        SimulatedDropArea.reset(closeCombatPlacePlayer);
        SimulatedDropArea.reset(closeCombatPlaceEnemy);
        SimulatedDropArea.reset(closeCornerEnemy);
        SimulatedDropArea.reset(closeCornerPlayer);
        SimulatedDropArea.reset(rangedCornerPlayer);
        SimulatedDropArea.reset(rangedCornerEnemy);
        SimulatedDropArea.reset(rangedPlaceEnemy);
        SimulatedDropArea.reset(rangedPlacePlayer);
        SimulatedDropArea.reset(siegeCornerEnemy);
        SimulatedDropArea.reset(siegeCornerPlayer);
        SimulatedDropArea.reset(siegePlaceEnemy);
        SimulatedDropArea.reset(siegePlacePlayer);
        SimulatedDropArea.reset(weatherPlace);
        SimulatedCard.reset();
        boardCards.clear();
        board.getChildren().clear();
    }

    public void back() throws Exception {
        reset();
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
    }

    public void bringChat() throws Exception {
        Client.setRunningClient(client);
        client.getChatView().start(client.getStage());
    }
}