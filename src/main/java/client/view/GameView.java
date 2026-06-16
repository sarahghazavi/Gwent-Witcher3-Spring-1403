package client.view;

import client.Client;
import client.controller.GameController;
import client.controller.LeaderController;
import client.controller.ScreenRecord;
import client.view.animation.CardBurning;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;
import message.Message;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.Pair;
import client.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;

public class GameView extends Application {
    @FXML
    Pane pane;

    /* drop areas*/
    public static DropArea rangedPlaceEnemy = new DropArea(365, 85, 793, 155, 1);
    public static DropArea siegePlaceEnemy = new DropArea(365, 4, 793, 74, 2);
    public static DropArea closeCombatPlaceEnemy = new DropArea(365, 163, 793, 233, 0);
    public static DropArea closeCornerEnemy = new DropArea(300, 163, 360, 233, 3);
    public static DropArea rangedCornerEnemy = new DropArea(300, 85, 360, 155, 4);
    public static DropArea siegeCornerEnemy = new DropArea(300, 4, 360, 74, 5);
    public static DropArea rangedPlacePlayer = new DropArea(365, 330, 793, 400, 1);
    public static DropArea siegePlacePlayer = new DropArea(365, 410, 793, 480, 2);
    public static DropArea closeCombatPlacePlayer = new DropArea(365, 251, 793, 321, 0);
    public static DropArea closeCornerPlayer = new DropArea(300, 251, 360, 321, 3);
    public static DropArea rangedCornerPlayer = new DropArea(300, 330, 360, 400, 4);
    public static DropArea siegeCornerPlayer = new DropArea(300, 410, 360, 480, 5);
    public static final DropArea weatherPlace = new DropArea(70, 261, 217, 341, 6);

    private Player player;
    private Client client;
    public final ArrayList<CardNode> playerHand = new ArrayList<>();
    public final ArrayList<CardNode> enemyHand = new ArrayList<>();
    public final ArrayList<CardNode> playerDeck = new ArrayList<>();
    public final ArrayList<CardNode> enemyDeck = new ArrayList<>();
    public final ArrayList<CardNode> playerPile = new ArrayList<>();
    public final ArrayList<CardNode> enemyPile = new ArrayList<>();
    public final ArrayList<CardNode> boardGameCards = new ArrayList<>();
    public final ArrayList<CardNode> waitingCards = new ArrayList<>();
    private ImageView[] imageViews;
    private Label[] labels;
    private Button passButton;
    protected static int clickCount = 0;
    private Rectangle overlay;
    private final ScreenRecord recorder = new ScreenRecord();

    public ArrayList<CardNode> getBoardGameCards() {
        return boardGameCards;
    }

    protected static File turn;
    private File reaction;
    private File cardEmoji;

    private Timeline finishTimeLine;
    private Timeline counter;

    public Pane getPane() {
        return pane;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/Game.fxml"));
        pane = fxmlLoader.load();

        client = Client.getRunningClient();
        player = Client.getPlayer();

        pane.setBackground(new Background(Client.getBoard(pane)));

        getCards(pane);
        pane.getChildren().addAll(handleImages());
        pane.getChildren().addAll(handleLabels());
        pane.getChildren().add(handleButtons());
        pane.setOnMouseClicked(this::paneClickHandler);
        handleCheatCodes(pane);

        if (player.leaderHasPlayed())
            getPicture(16).setVisible(false);

        if (player.getEnemy().leaderHasPlayed())
            getPicture(17).setVisible(false);

        turn = new File("src/main/resources/Players/" + client.getUsername() + "/turn.txt");
        reaction = new File("src/main/resources/Players/" + client.getUsername() + "/reaction.txt");
        cardEmoji = new File("src/main/resources/Players/" + client.getUsername() + "/cardEmoji.txt");

        finishTimeLine = getFinishTimeLine();
        Timeline timelineCounter = getTimeline();
        timelineCounter.play();
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Game ");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        primaryStage.show();
        client.sendRequest("server.controller.GameController",
                "getCurrentPlayer", client.getUsername());
        client.getObjectAnswer();
        unfoldCards();
    }

    private Timeline getFinishTimeLine() {
        return new Timeline(new KeyFrame(Duration.seconds(3), event -> {
            if (!client.checkFinishGame())
                showTimerAlert();
        }));
    }

    private Timeline getTimeline() {
        Timeline timelineCounter = new Timeline(new KeyFrame(Duration.millis(1000),
                actionEvent -> {
                    updateNumber();
                    if (reaction.exists()) {
                        try (BufferedReader reader = new BufferedReader(new FileReader(reaction))) {
                            String str = reader.readLine();
                            reader.close();
                            Files.deleteIfExists(reaction.toPath());
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle(player.getEnemy().getUsername() + "'s Reaction :");
                            alert.setHeaderText(str);
                            alert.setContentText("");
                            alert.show();
                            PauseTransition delay = new PauseTransition(Duration.seconds(7));
                            delay.setOnFinished(event -> alert.close());
                            delay.play();
                        } catch (Exception e) {
                            System.out.println("GameView : getTimeLine");
                        }
                    }
                    if (cardEmoji.exists()) {
                        try (BufferedReader reader = new BufferedReader(new FileReader(cardEmoji))) {
                            String[] str = reader.readLine().split(" ");
                            reader.close();
                            Files.deleteIfExists(cardEmoji.toPath());
                            for (CardNode cardNode : boardGameCards)
                                if (cardNode.getCard().getId() == Integer.parseInt(str[1]))
                                    cardNode.setEmoji(str[0]);
                        } catch (Exception e) {
                            System.out.println("GameView : getTimeLine");
                        }

                    }
                }));
        timelineCounter.setCycleCount(-1);
        return timelineCounter;
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        player = Client.getPlayer();
//        recorder.startScreenRecording();
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    private void getCards(Pane pane) {
        for (int i = 0; i < player.getHand().size(); i++) {
            String address = "/Cards/Game/" + player.getHand().get(i).
                    getName().replaceAll("[ :]", "").toLowerCase() + ".jpg";
            CardNode card = new CardNode(address, i, player.getHand().get(i), false, player, pane);
            pane.getChildren().add(card);
            playerHand.add(card);
        }

        Player enemy = player.getEnemy();
        for (int i = 0; i < enemy.getHand().size(); i++) {
            String address = "/Cards/Game/" + enemy.getHand().get(i).
                    getName().replaceAll("[ :]", "").toLowerCase() + ".jpg";
            CardNode card = new CardNode(address, i, enemy.getHand().get(i), true, player, pane);
            enemyHand.add(card);
        }

        for (int i = 0; i < player.getDeck().size(); i++) {
            String address = "/Cards/Game/" + player.getDeck().get(i).
                    getName().replaceAll("[ :]", "").toLowerCase() + ".jpg";
            CardNode card = new CardNode(address, i, player.getDeck().get(i), false, player, pane);
            pane.getChildren().add(card);
            playerDeck.add(card);
        }

        for (int i = 0; i < enemy.getDeck().size(); i++) {
            String address = "/Cards/Game/" + enemy.getDeck().get(i).
                    getName().replaceAll("[ :]", "").toLowerCase() + ".jpg";
            CardNode card = new CardNode(address, i, enemy.getDeck().get(i), true, player, pane);
            pane.getChildren().add(card);
            enemyDeck.add(card);
        }
    }

    private void handleCheatCodes(Pane pane) {
        pane.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.L) { // fulfilling life
                client.sendRequest("server.controller.GameController", "fulfillLife", client.getUsername());
                client.getObjectAnswer();
            } else if (keyEvent.getCode() == KeyCode.C) { // clearing weather cards
                client.sendRequest("server.controller.GameController", "clearWeather", client.getUsername());
                client.getObjectAnswer();
            } else if (keyEvent.getCode() == KeyCode.H) { // add random card from discard pile to hand
                client.sendRequest("server.controller.GameController", "addDiscardToHand", client.getUsername());
                client.getObjectAnswer();
            } else if (keyEvent.getCode() == KeyCode.P) { // pass turn to opponent without pressing pass button
                client.sendRequest("server.controller.GameController", "passWithoutEnd", client.getUsername());
                client.getObjectAnswer();
                changeTurn();
            } else if (keyEvent.getCode() == KeyCode.W) { // put a random weather card from deck to board
                client.sendRequest("server.controller.GameController", "putWeatherFromDeck", client.getUsername());
                client.getObjectAnswer();
            } else if (keyEvent.getCode() == KeyCode.A) { // add new card to deck
                client.sendRequest("server.controller.GameController", "addNewCardToDeck", client.getUsername());
                client.getObjectAnswer();
            } else if (keyEvent.getCode() == KeyCode.S) { // see opponent's hand for 3 seconds
                showOpponentHand();
            }
        });
    }

    private void showOpponentHand() {
        initialCoordinate.clear();

        pane.getChildren().add(getOverlay());

        for (int i = 0; i < enemyHand.size(); i++) {
            CardNode cardNode = enemyHand.get(i);
            initialCoordinate.add(new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
            pane.getChildren().add(cardNode);
            cardNode.setLayoutX(100 + 80 * i);
            cardNode.setLayoutY(240);
            cardNode.maximizeCard(100, 60);
        }

        Platform.runLater(() -> {
            Timeline delayTimeline = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
                for (int i = 0; i < enemyHand.size(); i++) {
                    CardNode cardNode = enemyHand.get(i);
                    cardNode.setLayoutX(initialCoordinate.get(i).getKey());
                    cardNode.setLayoutY(initialCoordinate.get(i).getValue());
                    cardNode.maximizeCard(70, 45);
                    pane.getChildren().remove(cardNode);
                }
                pane.getChildren().remove(getOverlay());

                initialCoordinate.clear();
            }));
            delayTimeline.play();
        });
    }

    private final ArrayList<Pair<Double, Double>> initialCoordinate = new ArrayList<>();

    public ArrayList<Pair<Double, Double>> getInitialCoordinate() {
        return initialCoordinate;
    }

    public void unfoldCards() {
        if (clickCount == 0) {
            for (CardNode cardNode : playerHand)
                pane.getChildren().remove(cardNode);
            pane.getChildren().add(getOverlay());
            pane.getChildren().remove(labels[18]);
            pane.getChildren().add(labels[18]);
        }

        for (int i = 0; i < playerHand.size(); i++) {
            CardNode cardNode = playerHand.get(i);
            if (clickCount == 0) {
                initialCoordinate.add(new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
                pane.getChildren().add(cardNode);
            }
            cardNode.setLayoutX(100 + 80 * i);
            cardNode.setLayoutY(240);
            cardNode.maximizeCard(100, 60);
        }
        for (CardNode handCard : playerHand)
            setOnCardClick(handCard.redrawHandler());
    }

    public void changeTurn() {
        client.sendRequest("server.GameServer", "getLog", client.getUsername());
        String log = (String) client.getObjectAnswer();
        applyChanges(log);
        client.sendRequest("server.GameServer",
                "switchThread", client.getUsername());
        client.getObjectAnswer();
        imageViews[27].setY(235);
        System.out.println("i'm here " + client.getUsername());
        Platform.runLater(() -> {
            Timeline delayTimeline = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
                while (!turn.exists()) {
                    try {
                        Thread.sleep(2000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                System.out.println("i exited the while " + client.getUsername());
                client.sendRequest("server.GameServer",
                        "getLog", client.getUsername());
                applyChanges((String) client.getObjectAnswer());
                imageViews[27].setY(440);
                client.sendRequest("server.GameServer",
                        "resetLog", client.getUsername());
                client.getObjectAnswer();
                if (player.hasPassedRound())
                    changeTurn();
            }));
            delayTimeline.play();
        });
    }

    private void applyChanges(String moves) {
        if (moves.isEmpty())
            return;
        String[] lines = moves.split("\n");
        Matcher matcher;
        for (String move : lines) {
            System.out.println("one move : " + move + "**** " + client.getUsername());
            if (move.startsWith("IGNORE " + client.getUsername()))
                continue;
            else if ((matcher = GameController.getMatched(move, GameController.ADD_TO_BOARD)).matches()) {
                Card card = Card.getCard(Integer.parseInt(matcher.group("id")));
                getCards(card).setIntersectedDropArea(getDropArea(Integer.parseInt(matcher.group("index"))
                        , matcher.group("playerName")));
                addCard(card, "board",
                        !matcher.group("playerName").equals(player.getUsername()),
                        matcher.group("playerName").equals(player.getUsername()));
            } else if ((matcher = GameController.getMatched(move, GameController.ADD)).matches()) {
                Card card = Card.getCard(Integer.parseInt(matcher.group("id")));
                if (matcher.group("position").equals("hand")) {
                    addCardToHand(card, matcher.group("playerName").equals(player.getUsername()));
                } else {
                    addCard(card, matcher.group("position"),
                            !matcher.group("playerName").equals(player.getUsername()),
                            matcher.group("playerName").equals(player.getUsername()));
                }
            } else if ((matcher = GameController.getMatched(move, GameController.REMOVE)).matches()) {
                Card card = Card.getCard(Integer.parseInt(matcher.group("id")));
                removeCard(card);
            } else if (move.trim().startsWith("clear weather"))
                clearWeather(move.contains("storm"));
            else if ((matcher = GameController.getMatched(move, GameController.MARDROEME)).matches()) {
                for (CardNode cardNode : boardGameCards)
                    if (cardNode.getCard().getAbility().equals("Berserker") &&
                            cardNode.getDropArea().getIndex() == Integer.parseInt(matcher.group("index")) &&
                            cardNode.player.getUsername().equals(matcher.group("playerName")))
                        cardNode.changeCard(new Image(Objects.requireNonNull(getClass().
                                getResource("/Cards/Game/transformedberserker.jpg")).toExternalForm()));
            } else if ((matcher = GameController.getMatched(move, GameController.ANIMATION)).matches()) {
                Card card = Card.getCard(Integer.parseInt(matcher.group("id")));
                assert card != null;
                System.out.println("in gameView " + card + " " + card.getName() + " " + card.getId());
                CardBurning animation = new CardBurning(getCards(card));
                animation.play();
                animation.setOnFinished(event -> {
                    removeCard(card);
                    addCard(card, "discard", !getCards(card).player.equals(player), getCards(card).player.equals(player));
                    getCards(card).getChildren().remove(animation.getImageView());
                });
            } else if ((matcher = GameController.getMatched(move, GameController.SET_SCORE)).matches())
                handleScores(matcher);
            else if ((matcher = GameController.getMatched(move, GameController.MESSAGE)).matches())
                client.getChat().updateChat(new Message(matcher.group("content")
                        , matcher.group("senderName"), matcher.group("time")));
            else if ((matcher = GameController.getMatched(move, GameController.REPLY_MESSAGE)).matches())
                client.getChat().updateChat(new Message(matcher.group("replyContent")
                        , matcher.group("replySender"), matcher.group("replyTime"), matcher.group("content")
                        , matcher.group("senderName"), matcher.group("time")));
            else if ((matcher = GameController.getMatched(move, GameController.ELIMINATE_LEADER)).matches()) {
                if (matcher.group("enemyName").equals(player.getUsername())) {
                    player.setLeaderCanPlay(false);
                    imageViews[17].setVisible(false);
                } else {
                    imageViews[16].setVisible(false);
                    player.getEnemy().setLeaderCanPlay(false);
                }
            } else if ((matcher = GameController.getMatched(move, GameController.PASS_ROUND)).matches()) {
                if (matcher.group("playerName").equals(player.getUsername()))
                    player.setHasPassedRound(true);
                else
                    player.getEnemy().setHasPassedRound(true);
            } else if ((matcher = GameController.getMatched(move, GameController.TRANSFORM)).matches()) {
                getCards(Card.getCard(Integer.parseInt(matcher.group("oldID")))).setCard(
                        new Card(matcher.group("newCard"), Integer.parseInt(matcher.group("newID"))));
            } else if ((matcher = GameController.getMatched(move, GameController.LOSE_LIFE)).matches()) {
                if (matcher.group("playerName").equals(player.getUsername())) {
                    player.setLife(player.getLife() - 1);
                    minusLife(player.getLife(), false);
                } else {
                    player.getEnemy().setLife(player.getEnemy().getLife() - 1);
                    minusLife(player.getEnemy().getLife(), true);
                }
            } else if (move.startsWith("end game"))
                finishGame(false);
            else if ((matcher = GameController.getMatched(move, GameController.END_ROUND)).matches()) {
                player.setRoundScore(Integer.parseInt(matcher.group("roundNumber")), Integer.parseInt(getLabel(15)));
                player.getEnemy().setRoundScore(Integer.parseInt(matcher.group("roundNumber")), Integer.parseInt(getLabel(14)));
                player.setHasPassedRound(false);
                player.getEnemy().setHasPassedRound(false);
                showRoundVisual();
            } else if ((matcher = GameController.getMatched(move, GameController.LEADER_CAN_PLAY)).matches()) {
                Player player1 = player.getUsername().equals(matcher.group("username")) ? player : player.getEnemy();
                player1.setLeaderCanPlay(Boolean.parseBoolean(matcher.group("value")));
            } else if ((matcher = GameController.getMatched(move, GameController.ACTION_LEADER)).matches()) {
                if (player.getEnemy().getUsername().equals(matcher.group("playerName")))
                    imageViews[17].setVisible(false);
                if (player.getUsername().equals(matcher.group("playerName")))
                    imageViews[16].setVisible(false);
            } else if ((matcher = GameController.getMatched(move, GameController.RESET_LEADER_ACTION)).matches()) {
                if (player.getEnemy().getUsername().equals(matcher.group("playerName")))
                    imageViews[17].setVisible(true);
            } else if ((matcher = GameController.getMatched(move, GameController.RESET_LIFE)).matches()) {
                if (matcher.group("playerName").equals(player.getUsername())) {
                    player.setLife(2);
                    imageViews[0].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
                    imageViews[1].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
                } else {
                    player.getEnemy().setLife(2);
                    imageViews[2].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
                    imageViews[3].setImage(new Image(Objects.requireNonNull
                            (RegisterView.class.getResource("/Images/icons/on.png")).toExternalForm()));
                }
            } else if ((matcher = GameController.getMatched(move, GameController.APPEND_NEW_CARD)).matches()) {
                CardNode cardNode = new CardNode("/Cards/Game/" +
                        matcher.group("cardName").replaceAll("[: ]", "").toLowerCase() + ".jpg",
                        0, new Card(matcher.group("cardName"), Integer.parseInt(matcher.group("id"))),
                        !player.getUsername().equals(matcher.group("playerName")),
                        player.getUsername().equals(matcher.group("playerName")) ? player : player.getEnemy(), pane);
                (player.getUsername().equals(matcher.group("playerName")) ? playerDeck : enemyDeck).add(cardNode);
                pane.getChildren().add(cardNode);
                resetDeckPicture();
            }
        }
    }

    private ImageView[] handleImages() {
        imageViews = new ImageView[28];
        imageViews[0] = GameController.getImageView("/Images/icons/on.png",
                20, 20, 171, 382); // player's heart
        imageViews[1] = GameController.getImageView("/Images/icons/on.png",
                20, 20, 148, 382); // player's heart
        imageViews[2] = GameController.getImageView("/Images/icons/on.png",
                20, 20, 171, 207); // enemy's heart
        imageViews[3] = GameController.getImageView("/Images/icons/on.png",
                20, 20, 148, 207); // enemy's heart
        imageViews[4] = GameController.getImageView("/Images/icons/player.png",
                50, 55, 35, 382); // player's avatar
        imageViews[5] = GameController.getImageView("/Images/icons/player.png",
                50, 55, 35, 177); // enemy's avatar
        imageViews[6] = GameController.getImageView("/Images/icons/playerBorder.png",
                50, 50, 45, 382); // player's avatar
        imageViews[7] = GameController.getImageView("/Images/icons/playerBorder.png",
                50, 50, 45, 177); // enemy's avatar
        imageViews[8] = GameController.getImageView("/Images/icons/" + player.getFaction().
                        replaceAll(" ", "").toLowerCase() + ".png",
                20, 20, 40, 174); // player's faction
        imageViews[9] = GameController.getImageView("/Images/icons/" + player.getEnemy().getFaction().
                        replaceAll(" ", "").toLowerCase() + ".png",
                20, 20, 40, 416); // enemy's faction
        imageViews[10] = GameController.getImageView("/Images/icons/deck" + player.getFaction().
                        replaceAll(" ", "").toLowerCase() + ".jpg",
                83, 53, 900, 484); // player's deck
        imageViews[11] = GameController.getImageView("/Images/icons/deck" + player.getEnemy().getFaction().
                        replaceAll(" ", "").toLowerCase() + ".jpg",
                83, 53, 900, 41); // enemy's deck
        imageViews[12] = GameController.getImageView("/Images/icons/scoreop.png",
                19, 19, 917, 547); // player's backGround
        imageViews[13] = GameController.getImageView("/Images/icons/scoreop.png",
                19, 19, 917, 103); // enemy's backGround
        imageViews[14] = GameController.getImageView("/Cards/Leaders/" + player.getLeader().
                        replaceAll(" ", "") + ".jpg",
                83, 53, 73, 482); // player's leader
        imageViews[15] = GameController.getImageView("/Cards/Leaders/" + player.getEnemy().getLeader().
                        replaceAll(" ", "") + ".jpg",
                83, 53, 73, 45); // enemy's leader
        imageViews[16] = GameController.getImageView("/Images/icons/leaderActive.png",
                20, 20, 136, 515); // player's leader ability
        imageViews[17] = GameController.getImageView("/Images/icons/leaderActive.png",
                20, 20, 136, 76); // enemy's leader ability
        imageViews[18] = GameController.getImageView("/Images/icons/cardcount.png",
                15, 15, 108, 386); // player's hand
        imageViews[19] = GameController.getImageView("/Images/icons/cardcount.png",
                15, 15, 108, 210); // enemy's hand
        imageViews[20] = GameController.getImageView("/Images/icons/highscore.png",
                38, 45, 214, 179); // max score
        imageViews[21] = GameController.getImageView("/Images/icons/animationFrost.png",
                76, 430, 365, 248); // player close combat
        imageViews[22] = GameController.getImageView("/Images/icons/animationFrost.png",
                76, 430, 365, 160); // enemy close combat
        imageViews[23] = GameController.getImageView("/Images/icons/animationFog.png",
                76, 430, 365, 325); // player ranged
        imageViews[24] = GameController.getImageView("/Images/icons/animationFog.png",
                76, 430, 365, 81); // enemy ranged
        imageViews[25] = GameController.getImageView("/Images/icons/animationRain.png",
                76, 430, 365, 406); // player siege
        imageViews[26] = GameController.getImageView("/Images/icons/animationRain.png",
                76, 430, 365, 7); // enemy siege
        imageViews[27] = GameController.getImageView("/Images/line.jpg",
                8, 120, 57, 440); // who's turn

        setActiveFog(false);
        setActiveFrost(false);
        setActiveRain(false);

        imageViews[5].setOnMouseClicked(this::reactionHandler);
        imageViews[14].setOnMouseClicked(event -> {
            try {
                if (player.leaderCanPlay() && !player.leaderHasPlayed()) {
                    switch (player.getLeader()) {
                        case "His Imperial Majesty":
                            LeaderController.HisImperialMajesty();
                            break;
                        case "The Relentless":
                            LeaderController.TheRelentless();
                            break;
                        case "King of the wild Hunt":
                            LeaderController.kingofthewildhunt();
                            break;
                        case "Commander of the Red Riders":
                            LeaderController.CommanderoftheRedRiders();
                            break;
                        case "Destroyer of Worlds":
                            LeaderController.DestroyerofWorlds();
                            break;
                        default:
                            client.sendRequest("server.controller.LeaderController",
                                    "executeAction", player.getLeader(), player.getUsername());
                            client.getObjectAnswer();
                            break;
                    }
                    player.setLeaderHasPlayed(true);
                    imageViews[16].setVisible(false);
                    imageViews[14].setOnMouseClicked(null);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        return imageViews;
    }

    private Label[] handleLabels() {
        String yellowBig = "-fx-font-family: sans serif; -fx-font-size: 13; -fx-text-fill: #c9a24f; -fx-font-weight: bold;";
        String yellowMedium = "-fx-font-family: sans serif; -fx-font-size: 12; -fx-text-fill: #c9a24f;";
        String yellowSmall = "-fx-font-family: sans serif; -fx-font-size: 11; -fx-text-fill: #c9a24f;";
        String white = "-fx-font-family: sans serif; -fx-font-size: 13; -fx-text-fill: #000000; -fx-font-weight: bold;";
        labels = new Label[19];
        labels[0] = GameController.getLabel(player.getUsername(),
                105, 402, yellowMedium); // player's name
        labels[1] = GameController.getLabel(player.getEnemy().getUsername(),
                105, 174, yellowMedium); // enemy's name
        labels[2] = GameController.getLabel(player.getFaction(),
                105, 416, yellowMedium); // player's faction
        labels[3] = GameController.getLabel(player.getEnemy().getFaction(),
                105, 188, yellowMedium); // enemy's faction
        labels[4] = GameController.getLabel(String.valueOf(player.getDeck().size()),
                919, 547, white); // player's deck
        labels[5] = GameController.getLabel(String.valueOf(player.getEnemy().getDeck().size()),
                919, 103, white); // enemy's deck
        labels[6] = GameController.getLabel(String.valueOf(player.getEnemy().getHand().size()),
                123, 386, yellowSmall); // player's hand
        labels[7] = GameController.getLabel(String.valueOf(player.getEnemy().getHand().size()),
                123, 210, yellowSmall); // enemy's hand
        labels[8] = GameController.getLabel("0",
                276, 33, white); // enemy's siege
        labels[9] = GameController.getLabel("0",
                276, 109, white); // enemy's ranged
        labels[10] = GameController.getLabel("0",
                276, 190, white); // enemy's close
        labels[11] = GameController.getLabel("0",
                276, 277, white); // player's close
        labels[12] = GameController.getLabel("0",
                276, 355, white); // player's ranged
        labels[13] = GameController.getLabel("0",
                276, 435, white); // player's siege
        labels[14] = GameController.getLabel("0",
                232, 183, white); // enemy's total score
        labels[15] = GameController.getLabel("0",
                232, 418, white); // player's total score
        labels[16] = GameController.getLabel("Passed",
                212, 215, yellowBig); // enemy's passed
        labels[17] = GameController.getLabel("Passed",
                212, 450, yellowBig); // player's passed
        labels[18] = GameController.getLabel(player.getUsername() + "\nChoose Two Cards To Redraw!",
                230, 100, "-fx-font-family: ravie; -fx-font-size: 28; -fx-text-fill: #c9a24f; " +
                        "-fx-font-weight: bold;-fx-text-alignment: CENTER;"); // redraw
        labels[16].setVisible(false);
        labels[17].setVisible(false);
        return labels;
    }

    private Button handleButtons() {
        passButton = new Button();
        passButton.setLayoutX(170);
        passButton.setLayoutY(508);
        passButton.setPrefHeight(20);
        passButton.setPrefWidth(53);
        passButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #c9a24f; -fx-font-weight: bold; -fx-font-size: 15; -fx-font-family: Gill Sans MT Condensed; -fx-border-color: #c9a24f;");
        passButton.setText("Pass");
        passButton.setOnMouseClicked(event -> {
            passPressed();
        });
        return passButton;
    }

    private void showRoundVisual() {
        if (player.getLife() == 0 || player.getEnemy().getLife() == 0) return;
        Label label = new Label();
        label.getStyleClass().add("label");
        label.setStyle("-fx-font-size: 45");
        label.setLayoutX(380);
        label.setLayoutY(288);
        String result;

        if (Integer.parseInt(labels[14].getText()) > Integer.parseInt(labels[15].getText()))
            result = "lose";
        else if (Integer.parseInt(labels[14].getText()) < Integer.parseInt(labels[15].getText()))
            result = "win";
        else result = "draw";

        label.setText("You " + result + " this round!");
        ImageView resultImage = new ImageView(new Image(Objects.requireNonNull(getClass().
                getResource("/Images/icons/notif_" + result + "_round.png")).toExternalForm()));
        resultImage.setFitWidth(119);
        resultImage.setFitHeight(86);
        resultImage.setLayoutY(195);
        resultImage.setLayoutX(440);
        resultImage.setPreserveRatio(true);

        pane.getChildren().add(getOverlay());
        pane.getChildren().addAll(resultImage, label);

        Platform.runLater(() -> {
            Timeline resultTimeline = new Timeline(new KeyFrame
                    (Duration.seconds(3), event -> {
                        resultImage.setImage(new Image(Objects.requireNonNull(getClass().
                                getResource("/Images/icons/notif_round_start.png")).toExternalForm()));
                        label.setText("Round started!");
                        label.setLayoutX(420);
                    }));
            resultTimeline.setCycleCount(1);
            resultTimeline.play();
        });

        Platform.runLater(() -> {
            Timeline resultTimeline = new Timeline(new KeyFrame
                    (Duration.seconds(6), event -> pane.getChildren().removeAll(resultImage, label, getOverlay())));
            resultTimeline.setCycleCount(1);
            resultTimeline.play();
        });
    }

    private void reactionHandler(MouseEvent mouseEvent) {
        Optional<String> choiceResult = getStringReaction();
        if (choiceResult.isPresent()) {
            String selectedReaction = choiceResult.get();
            TextInputDialog customDialog = new TextInputDialog();
            customDialog.setTitle("Custom Reaction");
            customDialog.setHeaderText("Enter your own reaction (up to 10 characters):");

            TextArea textArea = new TextArea();
            textArea.setPromptText("Enter your reaction here...");
            textArea.setWrapText(true);
            textArea.setMaxWidth(Double.MAX_VALUE);
            textArea.setMaxHeight(Double.MAX_VALUE);
            customDialog.getDialogPane().setContent(textArea);

            Optional<String> customResult = customDialog.showAndWait();
            if (customResult.isPresent()) {
                String reaction = customResult.get();
                String savedReaction;
                if (reaction.isEmpty())
                    savedReaction = selectedReaction;
                else if (reaction.length() > 10)
                    savedReaction = reaction.substring(0, 10);
                else
                    savedReaction = reaction;
                try {
                    System.out.println(savedReaction);
                    Files.createFile(Paths.get("src/main/resources/Players/" +
                            player.getEnemy().getUsername() + "/reaction.txt"));
                    BufferedWriter writer = Files.newBufferedWriter(Paths.get(
                            "src/main/resources/Players/" + player.getEnemy().getUsername() + "/reaction.txt"));
                    writer.write(savedReaction);
                    writer.close();
                } catch (Exception e) {
                    System.out.println(" in reaction handler ");
                }
            }
        }
    }

    private static Optional<String> getStringReaction() {
        List<String> choices = new ArrayList<>();
        choices.add("😊 Good!");
        choices.add("😮 Wow!");
        choices.add("😢 Sad...");
        choices.add("I'm gonna win you looser :)");

        ChoiceDialog<String> choiceDialog = new ChoiceDialog<>(choices.get(0), choices);
        choiceDialog.setTitle("Choose or Enter Reaction");
        choiceDialog.setHeaderText("Select a reaction or enter your own (up to 10 characters):");
        choiceDialog.setContentText("Reaction:");
        return choiceDialog.showAndWait();
    }

    private void updateNumber() {
        labels[4].setText(String.valueOf(playerDeck.size()));
        labels[5].setText(String.valueOf(enemyDeck.size()));
        labels[6].setText(String.valueOf(playerHand.size()));
        labels[7].setText(String.valueOf(enemyHand.size()));
    }

    private void handleScores(Matcher matcher) {
        if (player.getUsername().equals(matcher.group("playerName"))) {
            setLabel(8, Integer.parseInt(matcher.group("enemySiege")));
            setLabel(9, Integer.parseInt(matcher.group("enemyRanged")));
            setLabel(10, Integer.parseInt(matcher.group("enemyClose")));
            setLabel(11, Integer.parseInt(matcher.group("playerClose")));
            setLabel(12, Integer.parseInt(matcher.group("playerRanged")));
            setLabel(13, Integer.parseInt(matcher.group("playerSiege")));
            setLabel(14, Integer.parseInt(getLabel(8)) + Integer.parseInt(getLabel(9)) +
                    Integer.parseInt(getLabel(10)));
            setLabel(15, Integer.parseInt(getLabel(11)) + Integer.parseInt(getLabel(12)) +
                    Integer.parseInt(getLabel(13)));
        } else {
            setLabel(13, Integer.parseInt(matcher.group("enemySiege")));
            setLabel(12, Integer.parseInt(matcher.group("enemyRanged")));
            setLabel(11, Integer.parseInt(matcher.group("enemyClose")));
            setLabel(10, Integer.parseInt(matcher.group("playerClose")));
            setLabel(9, Integer.parseInt(matcher.group("playerRanged")));
            setLabel(8, Integer.parseInt(matcher.group("playerSiege")));
            setLabel(14, Integer.parseInt(getLabel(8)) + Integer.parseInt(getLabel(9)) +
                    Integer.parseInt(getLabel(10)));
            setLabel(15, Integer.parseInt(getLabel(11)) + Integer.parseInt(getLabel(12)) +
                    Integer.parseInt(getLabel(13)));
        }
        changeMaxPosition();
    }

    public Label[] getLabels() {
        return labels;
    }

    public void setActiveFrost(boolean activate) {
        imageViews[21].setVisible(activate);
        imageViews[22].setVisible(activate);
    }

    public void setActiveFog(boolean activate) {
        imageViews[23].setVisible(activate);
        imageViews[24].setVisible(activate);
    }

    public void setActiveRain(boolean activate) {
        imageViews[25].setVisible(activate);
        imageViews[26].setVisible(activate);
    }

    public void clearWeather(boolean mode) {
        boolean storm = false;
        for (int i = boardGameCards.size() - 1; i >= 0; i--) {
            CardNode cardNode = boardGameCards.get(i);
            if (cardNode.getCard().getPosition().equals("Weather")) {
                if (cardNode.getCard().getName().equals("Skellige Storm")) {
                    storm = true;
                    if (mode) {
                        removeCard(cardNode.getCard());
                        addCard(cardNode.getCard(), "discard", !cardNode.player.equals(player), cardNode.player.equals(player));
                    }
                } else {
                    removeCard(cardNode.getCard());
                    addCard(cardNode.getCard(), "discard", !cardNode.player.equals(player), cardNode.player.equals(player));
                }
            }
        }
        setActiveFrost(false);
        if (!storm || mode) {
            setActiveFog(false);
            setActiveRain(false);
        }
    }

    public DropArea getDropArea(int index, String playerName) {
        switch (index) {
            case 0:
                if (playerName.equals(player.getUsername()))
                    return closeCombatPlacePlayer;
                return closeCombatPlaceEnemy;
            case 1:
                if (playerName.equals(player.getUsername()))
                    return rangedPlacePlayer;
                return rangedPlaceEnemy;
            case 2:
                if (playerName.equals(player.getUsername()))
                    return siegePlacePlayer;
                return siegePlaceEnemy;
            case 3:
                if (playerName.equals(player.getUsername()))
                    return closeCornerPlayer;
                return closeCornerEnemy;
            case 4:
                if (playerName.equals(player.getUsername()))
                    return rangedCornerPlayer;
                return rangedCornerEnemy;
            case 5:
                if (playerName.equals(player.getUsername()))
                    return siegeCornerPlayer;
                return siegeCornerEnemy;
            default:
                return weatherPlace;
        }
    }

    public void passPressed() {
        client.sendRequest("server.controller.GameController",
                "passRound", client.getUsername());
        client.getObjectAnswer();
        changeTurn();
    }

    public String getLabel(int index) {
        return labels[index].getText();
    }

    public void setLabel(int index, int value) {
        labels[index].setText(String.valueOf(value));
    }

    private void minusLife(int life, boolean isEnemy) {
        int index = (isEnemy) ? 3 - life : 1 - life;
        imageViews[index].setImage(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icons/off.png")).toExternalForm()));
    }

    public void changeMaxPosition() {
        if (Integer.parseInt(getLabel(14)) > Integer.parseInt(getLabel(15)))
            imageViews[20].setY(179);
        else
            imageViews[20].setY(413);
    }

    public CardNode getCards(Card card) {
        ArrayList<CardNode> allCards = new ArrayList<>(playerHand);
        allCards.addAll(playerDeck);
        allCards.addAll(playerPile);
        allCards.addAll(enemyHand);
        allCards.addAll(enemyDeck);
        allCards.addAll(enemyPile);
        allCards.addAll(boardGameCards);
        allCards.addAll(waitingCards);
        for (CardNode cards : allCards)
            if (cards.getCard().equals(card))
                return cards;
        return null;
    }

    public void removeCard(Card card) {
        CardNode cards = getCards(card);
        if (boardGameCards.contains(cards))
            cards.getDropArea().deleteCard(cards, CardNode.WIDTH);
        boardGameCards.remove(cards);
        playerHand.remove(cards);
        playerDeck.remove(cards);
        playerPile.remove(cards);
        enemyHand.remove(cards);
        enemyDeck.remove(cards);
        enemyPile.remove(cards);
        waitingCards.add(cards);
        pane.getChildren().remove(cards);
        setOnCardClick(cards, null);
    }

    public void addCardToHand(Card card, boolean isCurrentPlayer) {
        CardNode cards = getCards(card);
        if (isCurrentPlayer) {
            cards.setIndex(findEmptyIndex(true));
            playerHand.add(cards);
        } else {
            cards.setIndex(findEmptyIndex(false));
            enemyHand.add(cards);
        }
        cards.setLayoutX(305 + cards.getIndex() * CardNode.WIDTH);
        cards.setLayoutY(490);
        cards.mode = 0;
        if (isCurrentPlayer) {
            pane.getChildren().add(cards);
            cards.setImage();
            setOnCardClick(cards, cards::handleMove);
        }
    }

    private int findEmptyIndex(boolean isCurrentPlayer) {
        ArrayList<Integer> indexes = new ArrayList<>();
        for (int i = 0; i <= 15; i++)
            indexes.add(i);
        if (isCurrentPlayer)
            for (CardNode cards : playerHand) {
                for (int i = 0; i < indexes.size(); i++)
                    if (indexes.get(i) == cards.getIndex()) {
                        indexes.remove(i);
                        break;
                    }
            }
        else
            for (CardNode cards : enemyHand)
                for (int i = 0; i < indexes.size(); i++)
                    if (indexes.get(i) == cards.getIndex()) {
                        indexes.remove(i);
                        break;
                    }
        return indexes.get(0);
    }

    public void addCard(Card card, String place, boolean isUp, boolean isCurrentPlayer) {
        // deck discard commander weather board
        CardNode cards = getCards(card);
        switch (place) {
            case "deck":
                if (!isUp) {
                    cards.setLayoutX(900);
                    cards.setLayoutY(484);
                    pane.getChildren().remove(imageViews[10]);
                    pane.getChildren().remove(imageViews[12]);
                    pane.getChildren().remove(labels[4]);
                } else {
                    cards.setLayoutX(900);
                    cards.setLayoutY(41);
                    pane.getChildren().remove(imageViews[11]);
                    pane.getChildren().remove(imageViews[13]);
                    pane.getChildren().remove(labels[5]);
                }
                cards.mode = 2;
                if (isCurrentPlayer)
                    playerDeck.add(cards);
                else
                    enemyDeck.add(cards);
                pane.getChildren().add(cards);
                if (!isUp) {
                    pane.getChildren().add(imageViews[10]);
                    pane.getChildren().add(imageViews[12]);
                    pane.getChildren().add(labels[4]);
                } else {
                    pane.getChildren().add(imageViews[11]);
                    pane.getChildren().add(imageViews[13]);
                    pane.getChildren().add(labels[5]);
                }
                cards.setOnMouseEntered(event -> {
                });
                cards.setOnMouseExited(event -> {
                });
                return;
            case "discard":
                if (!isUp) {
                    cards.setLayoutX(856 - CardNode.WIDTH);
                    cards.setLayoutY(490);
                } else {
                    cards.setLayoutX(856 - CardNode.WIDTH);
                    cards.setLayoutY(48);
                }
                if (isCurrentPlayer)
                    playerPile.add(cards);
                else
                    enemyPile.add(cards);
                cards.mode = 3;
                cards.setOnMouseEntered(event -> {
                });
                cards.setOnMouseExited(event -> {
                });
                cards.setImage();
                break;
            default:
                cards.setLayoutX(cards.getDropArea().getTargetX(CardNode.WIDTH));
                cards.setLayoutY(cards.getDropArea().getTargetY(CardNode.HEIGHT));
                boardGameCards.add(cards);
                cards.mode = 1;
                cards.setOnMouseEntered(event -> {
                    cards.getCardDetail().setImage(new Image(Objects.requireNonNull(Objects.requireNonNull
                            (RegisterView.class.getResource("/Cards/Game/" +
                                    card.getName().replaceAll("[ :]", "").
                                            toLowerCase() + ".jpg")).toExternalForm())));
                    cards.getCardDetail().setVisible(true);
                    cards.showEmoji();
                });
                cards.setOnMouseExited(event -> {
                    cards.getCardDetail().setVisible(false);
                    cards.hideEmoji();
                });
                executeWeather(card);
                cards.setImage();
        }
        pane.getChildren().add(cards);
    }

    private void executeWeather(Card card) {
        switch (card.getName()) {
            case "Biting Frost":
                setActiveFrost(true);
                break;
            case "Torrential Rain":
                setActiveRain(true);
                break;
            case "Impenetrable Fog":
                setActiveFog(true);
                break;
            case "Skellige Storm":
                setActiveFog(true);
                setActiveRain(true);
                break;
        }
    }

    public ImageView getPicture(int index) {
        return imageViews[index];
    }

    public void setOnCardClick(CardNode card, EventHandler<MouseEvent> handler) {
        card.setOnMouseClicked(handler);
    }

    public void setOnCardClick(EventHandler<MouseEvent> handler) {
        pane.getScene().setOnMouseClicked(handler);
    }

    public Rectangle getOverlay() {
        pane.getChildren().remove(overlay);
        overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.8);
        return overlay;
    }

    public void paneClickHandler(MouseEvent mouseEvent) {
        ArrayList<CardNode> cards;
        boolean clicked = false;
        if (mouseEvent.getX() >= 846 - CardNode.WIDTH && mouseEvent.getX() <= 846 &&
                mouseEvent.getY() <= 490 + CardNode.HEIGHT && mouseEvent.getY() >= 490) {
            cards = playerPile;
            clicked = true;
        } else if (mouseEvent.getX() >= 846 - CardNode.WIDTH && mouseEvent.getX() <= 846 &&
                mouseEvent.getY() <= 48 + CardNode.HEIGHT && mouseEvent.getY() >= 48) {
            cards = enemyPile;
            clicked = true;
        } else if (
                mouseEvent.getX() <= 900 + CardNode.WIDTH && mouseEvent.getX() >= 900 &&
                        mouseEvent.getY() <= 484 + CardNode.HEIGHT && mouseEvent.getY() >= 484) {
            clicked = true;
            cards = playerDeck;
        } else
            cards = new ArrayList<>();

        if (clicked) {
            ArrayList<Pair<Double, Double>> coordinates = new ArrayList<>();
            ArrayList<CardNode> cardsNode = new ArrayList<>();
            Pane pane = getPane();
            Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
            overlay.setOpacity(0.8);
            pane.getChildren().add(overlay);
            for (int i = 0; i < Math.min(10, cards.size()); i++) {
                CardNode cardView = cards.get(i);
                cardsNode.add(cardView);
                pane.getChildren().remove(cardView);
                cardView.maximizeCard(100, 60);
                coordinates.add(new Pair<>(cardView.getLayoutX(), cardView.getLayoutY()));
                cardView.setLayoutX(200 + 70 * i);
                cardView.setLayoutY(220);
                pane.getChildren().add(cardView);
            }

            for (int i = 10; i < Math.min(20, cards.size()); i++) {
                CardNode cardView = cards.get(i);
                cardsNode.add(cardView);
                pane.getChildren().remove(cardView);
                cardView.maximizeCard(100, 60);
                coordinates.add(new Pair<>(cardView.getLayoutX(), cardView.getLayoutY()));
                cardView.setLayoutX(200 + 70 * (i - 10));
                cardView.setLayoutY(330);
                pane.getChildren().add(cardView);
            }

            for (int i = 20; i < Math.min(30, cards.size()); i++) {
                CardNode cardView = cards.get(i);
                cardsNode.add(cardView);
                pane.getChildren().remove(cardView);
                cardView.maximizeCard(100, 60);
                coordinates.add(new Pair<>(cardView.getLayoutX(), cardView.getLayoutY()));
                cardView.setLayoutX(200 + 70 * (i - 20));
                cardView.setLayoutY(440);
                pane.getChildren().add(cardView);
            }

            Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(4), event -> {
                for (int i = 0; i < cards.size(); i++) {
                    CardNode cardView = cardsNode.get(i);
                    cardView.maximizeCard(70, 45);
                    cardView.setLayoutX(coordinates.get(i).getKey());
                    cardView.setLayoutY(coordinates.get(i).getValue());
                }
                pane.getChildren().remove(overlay);
                resetDeckPicture();
            }));
            timeline.setCycleCount(1);
            timeline.play();
        }
    }

    public void resetDeckPicture() {
        pane.getChildren().remove(imageViews[10]);
        pane.getChildren().remove(imageViews[12]);
        pane.getChildren().remove(labels[4]);
        pane.getChildren().add(imageViews[10]);
        pane.getChildren().add(imageViews[12]);
        pane.getChildren().add(labels[4]);
        pane.getChildren().remove(imageViews[11]);
        pane.getChildren().remove(imageViews[13]);
        pane.getChildren().remove(labels[5]);
        pane.getChildren().add(imageViews[11]);
        pane.getChildren().add(imageViews[13]);
        pane.getChildren().add(labels[5]);
    }

    ///////////////////Finishing Part//////////////////////
    private Label winner, me1, me2, me3, meT, enemy1, enemy2, enemy3, enemyT;

    private void finishGame(boolean gameInterrupted) {
        pane.getChildren().add(getOverlay());

        Button backButton = new Button("Main Menu");
        backButton.setLayoutX(828);
        backButton.setLayoutY(550);
        backButton.setPrefHeight(43);
        backButton.setPrefWidth(126);
        backButton.setMnemonicParsing(false);
        backButton.getStyleClass().add("button");
        backButton.setOnMouseClicked(mouseEvent -> {
            try {
                goToMain();
            } catch (Exception e) {
                System.out.println("GameView : goToMain");
                e.printStackTrace();
            }
        });

        Label round1Label = new Label("Round 1");
        round1Label.prefHeight(70);
        round1Label.setPrefWidth(150);
        round1Label.getStyleClass().add("label");
        me1 = new Label();
        me1.prefHeight(70);
        me1.setPrefWidth(250);
        me1.getStyleClass().add("label");
        enemy1 = new Label();
        enemy1.prefHeight(70);
        enemy1.setPrefWidth(250);
        enemy1.getStyleClass().add("label");
        HBox hBox1 = new HBox(round1Label, me1, enemy1);
        hBox1.setPrefHeight(40);
        hBox1.setPrefWidth(650);

        Label round2Label = new Label("Round 2");
        round2Label.prefHeight(70);
        round2Label.setPrefWidth(150);
        round2Label.getStyleClass().add("label");
        me2 = new Label();
        me2.prefHeight(70);
        me2.setPrefWidth(250);
        me2.getStyleClass().add("label");
        enemy2 = new Label();
        enemy2.prefHeight(70);
        enemy2.setPrefWidth(250);
        enemy2.getStyleClass().add("label");
        HBox hBox2 = new HBox(round2Label, me2, enemy2);
        hBox2.setPrefHeight(40);
        hBox2.setPrefWidth(650);

        Label round3Label = new Label("Round 3");
        round3Label.prefHeight(70);
        round3Label.setPrefWidth(150);
        round3Label.getStyleClass().add("label");
        me3 = new Label();
        me3.prefHeight(70);
        me3.setPrefWidth(250);
        me3.getStyleClass().add("label");
        enemy3 = new Label();
        enemy3.prefHeight(70);
        enemy3.setPrefWidth(250);
        enemy3.getStyleClass().add("label");
        HBox hBox3 = new HBox(round3Label, me3, enemy3);
        hBox3.setPrefHeight(40);
        hBox3.setPrefWidth(650);

        Label totalLabel = new Label("Total Scores");
        totalLabel.prefHeight(70);
        totalLabel.setPrefWidth(150);
        totalLabel.getStyleClass().add("label");
        meT = new Label();
        meT.prefHeight(70);
        meT.setPrefWidth(250);
        meT.getStyleClass().add("label");
        enemyT = new Label();
        enemyT.prefHeight(70);
        enemyT.setPrefWidth(250);
        enemyT.getStyleClass().add("label");
        HBox hBoxT = new HBox(totalLabel, meT, enemyT);
        hBoxT.setPrefHeight(40);
        hBoxT.setPrefWidth(650);

        Label winnerLabel = new Label("Winner:");
        winnerLabel.prefHeight(70);
        winnerLabel.setPrefWidth(120);
        winnerLabel.getStyleClass().add("label");
        winner = new Label();
        winner.prefHeight(70);
        winner.setPrefWidth(240);
        winner.getStyleClass().add("label");
        HBox hBoxW = new HBox(winnerLabel, winner);
        hBoxW.setPrefHeight(50);
        hBoxW.setPrefWidth(650);

        VBox vBox = new VBox(hBox1, hBox2, hBox3, hBoxT, hBoxW);
        vBox.setLayoutX(210);
        vBox.setLayoutY(345);
        vBox.setPrefHeight(210);
        vBox.setPrefWidth(650);

        ImageView picture1 = new ImageView();
        picture1.setFitWidth(200);
        picture1.setFitHeight(200);
        picture1.setLayoutY(55);
        picture1.setLayoutX(270);
        picture1.setPickOnBounds(true);
        picture1.setImage(new Image(Objects.requireNonNull(getClass()
                .getResource("/Images/icons/profile.png")).toExternalForm()));
        ImageView picture2 = new ImageView();
        picture2.setFitWidth(200);
        picture2.setFitHeight(200);
        picture2.setLayoutY(55);
        picture2.setLayoutX(537);
        picture2.setPickOnBounds(true);
        picture2.setImage(new Image(Objects.requireNonNull(getClass()
                .getResource("/Images/icons/profile.png")).toExternalForm()));

        Label vs = new Label("VS.");
        vs.getStyleClass().add("sensitive");
        vs.setLayoutY(180);
        vs.setLayoutX(491);
        vs.setTextAlignment(TextAlignment.CENTER);

        Label username1 = new Label();
        username1.getStyleClass().add("label");
        username1.setLayoutY(275);
        username1.setLayoutX(335);
        username1.setPrefWidth(200);
        username1.setPrefHeight(40);
        vs.setTextAlignment(TextAlignment.CENTER);

        Label username2 = new Label();
        username2.getStyleClass().add("label");
        username2.setLayoutY(275);
        username2.setLayoutX(595);
        username2.setPrefWidth(200);
        username2.setPrefHeight(40);
        vs.setTextAlignment(TextAlignment.CENTER);

        me1.setText(String.valueOf(player.getRoundScore(0)));
        enemy1.setText(String.valueOf(player.getEnemy().getRoundScore(0)));
        me2.setText(String.valueOf(player.getRoundScore(1)));
        enemy2.setText(String.valueOf(player.getEnemy().getRoundScore(1)));
        me3.setText(String.valueOf(player.getRoundScore(2)));
        enemy3.setText(String.valueOf(player.getEnemy().getRoundScore(2)));
        meT.setText(String.valueOf(player.getRoundScore(0) +
                player.getRoundScore(1) + player.getRoundScore(2)));
        enemyT.setText(String.valueOf(player.getEnemy().getRoundScore(0) +
                player.getEnemy().getRoundScore(1) + player.getEnemy().getRoundScore(2)));

        String result;
        if (gameInterrupted) {
            meT.setText(String.valueOf(Integer.parseInt(enemyT.getText()) + 20));
            winner.setText(player.getUsername());
            result = "end_win";
        } else {
            int playerLife = player.getLife();
            int enemyLife = player.getEnemy().getLife();
            if (playerLife > enemyLife) {
                winner.setText(player.getUsername());
                result = "end_win";
            } else if (playerLife < enemyLife) {
                winner.setText(player.getEnemy().getUsername());
                result = "end_lose";
            } else {
                winner.setText("Tie");
                result = "end_draw";
            }
        }

        username1.setText(player.getUsername());
        username2.setText(player.getEnemy().getUsername());

        ImageView resultImage = new ImageView(new Image(Objects.requireNonNull(getClass().
                getResource("/Images/icons/" + result + ".png")).toExternalForm()));
        resultImage.setFitWidth(200);
        resultImage.setFitHeight(150);
        resultImage.setLayoutY(252);
        resultImage.setLayoutX(400);
        resultImage.setPreserveRatio(true);

        pane.getChildren().add(resultImage);
        Platform.runLater(() -> {
            Timeline resultTimeline = new Timeline(new KeyFrame
                    (Duration.seconds(3), event -> {
                        pane.getChildren().remove(resultImage);
                        pane.getChildren().addAll(backButton, vBox, picture1,
                                picture2, vs, username1, username2);
                    }));
            resultTimeline.setCycleCount(1);
            resultTimeline.play();
        });
    }

    public void goToMain() throws Exception {
//        recorder.stopScreenRecording();
        client.sendRequest("server.controller.UserController",
                "saveGameHistory", player.getUsername(), player.getEnemy().getUsername(),
                winner.getText(), me1.getText(), enemy1.getText(),
                me2.getText(), enemy2.getText(),
                me3.getText(), enemy3.getText(),
                meT.getText(), enemyT.getText());
        client.getObjectAnswer();
        Files.deleteIfExists(Paths.get("src/main/resources/Players/" +
                player.getUsername() + "/startGame.txt"));
        Files.deleteIfExists(Paths.get("src/main/resources/Players/" +
                player.getUsername() + "/turn.txt"));
        client.setChat(new Chat());
        client.sendRequest("server.GameServer", "finishGame", player.getUsername());
        client.getObjectAnswer();
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
    }

    private void showTimerAlert() {
        finishTimeLine.stop();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Paused");
        alert.setHeaderText("Your opponent has exited the game!");
        alert.setContentText("Game will finish in 2 minutes.");
        alert.getDialogPane().lookupButton(ButtonType.OK).setDisable(true);

        Label timerLabel = new Label();
        VBox content = new VBox();
        content.getChildren().add(timerLabel);
        alert.getDialogPane().setContent(content);
        counter = new Timeline(new KeyFrame(Duration.seconds(1),
                new EventHandler<ActionEvent>() {
                    int timeRemaining = 120;

                    @Override
                    public void handle(ActionEvent event) {
                        if (timeRemaining > 0)
                            timerLabel.setText("Time remaining: " + timeRemaining-- + " seconds");
                        else {
                            counter.stop();
                            alert.close();
                            finishGame(true);
                        }
                    }
                }));
        counter.setCycleCount(120);
        counter.play();
        alert.show();
    }

    public void ChatMenu() throws Exception {
        Client.setRunningClient(client);
        client.getChatView().start(client.getStage());
    }
}