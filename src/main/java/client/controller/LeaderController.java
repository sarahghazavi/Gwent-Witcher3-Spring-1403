package client.controller;

import client.Client;
import client.view.CardNode;
import client.view.GameView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.util.Pair;

import java.sql.Time;
import java.util.*;

public class LeaderController {
    private static int relentlessCount = 0;
    private static int kingCount = 0;
    private static int commanderCount = 0;
    private static int destroyerCount = 0;
    static int[] cardID = new int[3];

    public static void HisImperialMajesty() {
        ArrayList<CardNode> enemyHand = Client.getRunningClient().getGameMenu().enemyHand;
        Pane pane = Client.getRunningClient().getGameMenu().getPane();
        List<CardNode> cards = enemyHand.subList(0, Math.min(3, enemyHand.size()));
        ArrayList<Pair<Double, Double>> coordinates = new ArrayList<>();
        ArrayList<CardNode> cardsNode = new ArrayList<>();
        pane.getChildren().add(Client.getRunningClient().getGameMenu().getOverlay());
        for (int i = 0; i < cards.size(); i++) {
            CardNode cardNode = cards.get(i);
            cardsNode.add(cardNode);
            cardNode.maximizeCard(140, 90);
            coordinates.add(new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
            cardNode.setLayoutX(345 + 120 * i);
            cardNode.setLayoutY(145);
            pane.getChildren().add(cardNode);
        }

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(4), event -> {
            for (int i = 0; i < cards.size(); i++) {
                CardNode cardNode = cardsNode.get(i);
                cardNode.maximizeCard(70, 45);
                cardNode.setLayoutX(coordinates.get(i).getKey());
                cardNode.setLayoutY(coordinates.get(i).getValue());
            }
            relentlessCount = 0;
            pane.getChildren().removeAll(cardsNode);
            pane.getChildren().remove(Client.getRunningClient().getGameMenu().getOverlay());
        }));
        timeline.setCycleCount(1);
        timeline.play();
    }

    public static void TheRelentless() {
        Time time = new Time(System.currentTimeMillis());
        ArrayList<CardNode> cardNodes = new ArrayList<>();
        GameView gameView = Client.getRunningClient().getGameMenu();
        if (gameView.enemyPile.isEmpty())
            return;
        Pane pane = gameView.getPane();
        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.8);
        pane.getChildren().add(overlay);

        int limit = Math.min(gameView.enemyPile.size(), 10);
        int place = 0;
        for (int i = 0; i < limit; i++) {
            if (gameView.enemyPile.get(i).getCard().isHero()) {
                limit = Math.min(limit + 1, gameView.enemyPile.size());
                continue;
            }
            CardNode cardNode = gameView.enemyPile.get(i);
            pane.getChildren().remove(cardNode);
            cardNode.setLayoutX(200 + 50 * place++);
            cardNode.setLayoutY(250);
            pane.getChildren().add(cardNode);
            cardNodes.add(cardNode);
            cardNode.maximizeCard(100, 60);
        }

        place = 0;
        for (int i = limit; i < gameView.enemyPile.size(); i++) {
            if (gameView.enemyPile.get(i).getCard().isHero()) continue;
            CardNode cardNode = gameView.enemyPile.get(i);
            pane.getChildren().remove(cardNode);
            cardNode.setLayoutX(200 + 50 * place++);
            cardNode.setLayoutY(340);
            pane.getChildren().add(cardNode);
            cardNodes.add(cardNode);
            cardNode.maximizeCard(100, 60);
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> {
            if (relentlessCount == 0) {
                relentlessCount++;
                return;
            }
            double clickX = event.getX();
            double clickY = event.getY();
            Iterator<CardNode> iterator = cardNodes.iterator();
            while (iterator.hasNext()) {
                CardNode cardNode = iterator.next();
                if (cardNode.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {
                    cardNode.maximizeCard(70, 45);
                    Client.getRunningClient().sendRequest("server.controller.GameController",
                            "relentless", Client.getRunningClient().getUsername(), String.valueOf(cardNode.getCard().getId()));
                    Client.getRunningClient().getObjectAnswer();
                    iterator.remove();
                    break;
                }
            }

            for (CardNode cardNode : cardNodes) {
                cardNode.setLayoutX(856 - CardNode.WIDTH);
                cardNode.setLayoutY(48);
                cardNode.maximizeCard(70, 45);
            }
            pane.getChildren().remove(overlay);
            gameView.resetDeckPicture();
            gameView.getPane().setOnMouseClicked(gameView::paneClickHandler);
        });
    }

    public static void kingofthewildhunt() {
        Time time = new Time(System.currentTimeMillis());
        ArrayList<CardNode> cardNodes = new ArrayList<>();
        GameView gameView = Client.getRunningClient().getGameMenu();
        Pane pane = gameView.getPane();
        pane.getChildren().add(gameView.getOverlay());

        int place = 0;
        int limit = Math.min(gameView.playerPile.size(), 10);
        for (int i = 0; i < limit; i++) {
            if (gameView.playerPile.get(i).getCard().isHero()) {
                limit = Math.min(limit + 1, gameView.playerPile.size());
                continue;
            }
            CardNode cardNode = gameView.playerPile.get(i);
            pane.getChildren().remove(cardNode);
            cardNode.setLayoutX(200 + 70 * place++);
            cardNode.setLayoutY(250);
            pane.getChildren().add(cardNode);
            cardNodes.add(cardNode);
            cardNode.maximizeCard(100, 60);
        }

        place = 0;
        for (int i = limit; i < gameView.playerPile.size(); i++) {
            if (gameView.playerPile.get(i).getCard().isHero()) continue;
            CardNode cardNode = gameView.playerPile.get(i);
            pane.getChildren().remove(cardNode);
            cardNode.setLayoutX(200 + 70 * place++);
            cardNode.setLayoutY(360);
            pane.getChildren().add(cardNode);
            cardNodes.add(cardNode);
            cardNode.maximizeCard(100, 60);
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> {
            if (kingCount == 0) {
                kingCount++;
                return;
            }
            double clickX = event.getX();
            double clickY = event.getY();

            Iterator<CardNode> iterator = cardNodes.iterator();
            while (iterator.hasNext()) {
                CardNode cardNode = iterator.next();
                if (cardNode.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {
                    cardNode.maximizeCard(70, 45);
                    Client.getRunningClient().sendRequest("server.controller.GameController",
                            "kingOfWildHunt", Client.getRunningClient().getUsername(), String.valueOf(cardNode.getCard().getId()));
                    Client.getRunningClient().getObjectAnswer();
                    iterator.remove();
                    break;
                }
            }

            for (CardNode cardNode : cardNodes) {
                cardNode.setLayoutX(856 - CardNode.WIDTH);
                cardNode.setLayoutY(490);
                cardNode.maximizeCard(70, 45);
            }
            pane.getChildren().remove(gameView.getOverlay());
            kingCount = 0;
            pane.setOnMouseClicked(gameView::paneClickHandler);
        });
    }

    public static void CommanderoftheRedRiders() {
        Time time = new Time(System.currentTimeMillis());
        ArrayList<CardNode> cardNodes = new ArrayList<>();
        GameView gameView = Client.getRunningClient().getGameMenu();
        Pane pane = gameView.getPane();

        int place = 0;
        for (int i = 0; i < gameView.playerDeck.size(); i++) {
            if (gameView.playerDeck.get(i).getCard().getPosition().equals("Weather")) {
                CardNode cardNode = gameView.playerDeck.get(i);
                cardNode.setLayoutX(200 + 70 * place++);
                cardNode.setLayoutY(250);
                cardNodes.add(cardNode);
                cardNode.maximizeCard(100, 60);
            }
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> {
            if (commanderCount == 0) {
                commanderCount++;
                return;
            }
            double clickX = event.getX();
            double clickY = event.getY();
            Iterator<CardNode> iterator = cardNodes.iterator();
            while (iterator.hasNext()) {
                CardNode node = iterator.next();
                if (node.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {

                    Client.getRunningClient().sendRequest("server.controller.GameController",
                            "CommanderoftheRedRiders", Client.getRunningClient().getUsername(), String.valueOf(node.getCard().getId()));
                    Client.getRunningClient().getObjectAnswer();

                    node.maximizeCard(70, 45);
                    iterator.remove();
                    break;
                }
            }

            for (CardNode cardNode : cardNodes) {
                cardNode.setLayoutX(856 - CardNode.WIDTH);
                cardNode.setLayoutY(490);
                cardNode.maximizeCard(70, 45);
            }
            commanderCount = 0;
            gameView.resetDeckPicture();
            pane.setOnMouseClicked(gameView::paneClickHandler);
        });
    }

    public static void DestroyerofWorlds() {
        Time time = new Time(System.currentTimeMillis());
        HashMap<CardNode, Pair<Double, Double>> cardNodes = new HashMap<>();
        GameView gameView = Client.getRunningClient().getGameMenu();
        Pane pane = gameView.getPane();
        pane.getChildren().add(gameView.getOverlay());

        int place = 0;
        for (CardNode cardNode : gameView.playerHand) {
            if (cardNode.getCard().isHero()) continue;
            cardNodes.put(cardNode, new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
            cardNode.setLayoutX(200 + 70 * place++);
            cardNode.setLayoutY(250);
            pane.getChildren().remove(cardNode);
            pane.getChildren().add(cardNode);
            cardNode.maximizeCard(100, 60);
            cardNode.setOnMouseClicked(null);
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> handleDeckChoice(event, gameView, cardNodes));
    }

    private static void handleDeckChoice(MouseEvent event, GameView gameView, HashMap<CardNode, Pair<Double, Double>> cardNodes) {
        double clickX = event.getX();
        double clickY = event.getY();

        if (destroyerCount == 0) {
            destroyerCount++;
            return;
        }

        if (destroyerCount == 1 || destroyerCount == 2) {
            Iterator<Map.Entry<CardNode, Pair<Double, Double>>> iterator = cardNodes.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<CardNode, Pair<Double, Double>> entry = iterator.next();
                CardNode cardNode = entry.getKey();
                if (cardNode.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {
                    cardID[destroyerCount - 1] = cardNode.getCard().getId();
                    cardNode.maximizeCard(70, 45);
                    cardNode.setOnMouseClicked(null);
                    iterator.remove();
                    break;
                }
            }
            if (destroyerCount == 2) {
                resetCardPositions(cardNodes);
                destroyerCount++;
                return;
            }
            destroyerCount++;
        }

        if (destroyerCount > 2)
            handleDeckInteraction(gameView);
    }

    private static void resetCardPositions(HashMap<CardNode, Pair<Double, Double>> cardNodes) {
        for (Map.Entry<CardNode, Pair<Double, Double>> entry : cardNodes.entrySet()) {
            CardNode cardNode = entry.getKey();
            Pair<Double, Double> coordinates = entry.getValue();
            cardNode.setLayoutX(coordinates.getKey());
            cardNode.setLayoutY(coordinates.getValue());
            cardNode.maximizeCard(70, 45);
            cardNode.setOnMouseClicked(cardNode::handleMove);
        }
    }

    private static void handleDeckInteraction(GameView gameView) {
        Time time = new Time(System.currentTimeMillis());
        HashMap<CardNode, Pair<Double, Double>> deckNodes = new HashMap<>();
        Pane pane = gameView.getPane();
        pane.getChildren().add(gameView.getOverlay());

        int place = 0;
        int limit = Math.min(gameView.playerDeck.size(), 10);
        for (int i = 0; i < limit; i++) {
            if (gameView.playerDeck.get(i).getCard().isHero()) {
                limit = Math.min(limit + 1, gameView.playerDeck.size());
                continue;
            }
            CardNode cardNode = gameView.playerDeck.get(i);
            deckNodes.put(cardNode, new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
            cardNode.setLayoutX(200 + 70 * place++);
            cardNode.setLayoutY(170);
            pane.getChildren().remove(cardNode);
            pane.getChildren().add(cardNode);
            cardNode.maximizeCard(100, 60);
            cardNode.setOnMouseClicked(null);
        }

        place = 0;
        for (int i = limit; i < gameView.playerDeck.size(); i++) {
            if (gameView.playerDeck.get(i).getCard().isHero()) continue;
            CardNode cardNode = gameView.playerDeck.get(i);
            deckNodes.put(cardNode, new Pair<>(cardNode.getLayoutX(), cardNode.getLayoutY()));
            cardNode.setLayoutX(200 + 70 * place++);
            cardNode.setLayoutY(280);
            pane.getChildren().remove(cardNode);
            pane.getChildren().add(cardNode);
            cardNode.maximizeCard(100, 60);
            cardNode.setOnMouseClicked(null);
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> {
            double clickX = event.getX();
            double clickY = event.getY();

            Iterator<Map.Entry<CardNode, Pair<Double, Double>>> iterator = deckNodes.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<CardNode, Pair<Double, Double>> entry = iterator.next();
                CardNode cardNode = entry.getKey();

                if (cardNode.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {
                    cardID[2] = cardNode.getCard().getId();
                    cardNode.maximizeCard(70, 45);
                    iterator.remove();
                    break;
                }
            }
            Client.getRunningClient().sendRequest("server.controller.GameController",
                    "DestroyerofWorlds", Client.getRunningClient().getUsername(),
                    String.valueOf(cardID[0]), String.valueOf(cardID[1]), String.valueOf(cardID[2]));
            Client.getRunningClient().getObjectAnswer();

            resetCardPositions(deckNodes);
            pane.getChildren().remove(gameView.getOverlay());
            gameView.resetDeckPicture();
            pane.setOnMouseClicked(gameView::paneClickHandler);
        });
    }
}