package client.view;

import client.Client;
import client.model.Card;
import client.model.DropArea;
import javafx.event.EventHandler;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import client.controller.GameController;
import client.model.Player;

import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;

public class CardNode extends StackPane {
    public static final double WIDTH = 45, HEIGHT = 70;
    protected Player player;
    private final Pane pane;
    private Card card;
    private Rectangle rectangle;
    private DropArea intersectedDropArea;
    private final ImageView cardDetail;
    private ImageView imageView;
    private boolean isFirstClick = false;
    private final boolean isEnemy;
    private int index;
    int mode; // 0: hand, 1: board, 2: deck, 3: discard pile
    private final ArrayList<DropArea> dropAreas;
    private int medicCount = 0;
    private Label likeEmoji, dislikeEmoji, fireEmoji;
    private boolean emojiPicked = false;

    public CardNode(String address, int index, Card card, boolean isEnemy, Player player, Pane pane) {
        if (!isEnemy)
            this.player = player;
        else
            this.player = player.getEnemy();
        this.pane = pane;
        this.card = card;
        this.isEnemy = isEnemy;
        this.index = index;

        cardDetail = GameController.getImageView
                ("/Images/icons/animationFrost.png",
                        260, 160, 805, 170); // card detail
        pane.getChildren().add(cardDetail);
        cardDetail.setVisible(false);

        dropAreas = GameController.getPosition(this.card, isEnemy);

        intersectedDropArea = dropAreas.get(0);
        Rectangle cardRect = new Rectangle(WIDTH, HEIGHT);

        imageView = new ImageView(new Image((Objects.requireNonNull(RegisterView.class.
                getResource(address))).toExternalForm(), WIDTH, HEIGHT, false, false));
        imageView.setFitWidth(WIDTH);
        imageView.setFitHeight(HEIGHT);
        getChildren().add(cardRect);
        getChildren().add(imageView);
        makeEmojis();

        if (player.getHand().contains(card)) {
            setLayoutX(305 + index * WIDTH);
            setLayoutY(490);
            mode = 0;
        } else {
            setLayoutX(900);
            if (isEnemy)
                setLayoutY(41);
            else
                setLayoutY(484);
            mode = 2;
        }
        pane.requestFocus();
    }

    private void makeEmojis() {
        fireEmoji = new Label("\uD83D\uDD25"); // fire
        fireEmoji.setStyle("-fx-text-fill: #ff4400; -fx-font-size: 20");
        fireEmoji.setVisible(false);
        fireEmoji.setLayoutY(0);
        fireEmoji.setLayoutX(10);

        likeEmoji = new Label("\uD83D\uDC4D"); // like
        likeEmoji.setStyle("-fx-text-fill: #ffef00; -fx-font-size: 20");
        likeEmoji.setVisible(false);
        likeEmoji.setLayoutY(25);
        likeEmoji.setLayoutX(10);

        dislikeEmoji = new Label("\uD83D\uDC4E"); // disLike
        dislikeEmoji.setStyle("-fx-text-fill:  #aa0000; -fx-font-size: 20");
        dislikeEmoji.setVisible(false);
        dislikeEmoji.setLayoutY(50);
        dislikeEmoji.setLayoutX(10);

        getChildren().addAll(likeEmoji, dislikeEmoji, fireEmoji);
        fireEmoji.setOnMouseClicked(event -> {
            emojiPicked = true;
            fireEmoji.setVisible(true);
            dislikeEmoji.setVisible(false);
            likeEmoji.setVisible(false);
            createFile("fire");
        });
        likeEmoji.setOnMouseClicked(event -> {
            emojiPicked = true;
            likeEmoji.setVisible(true);
            dislikeEmoji.setVisible(false);
            fireEmoji.setVisible(false);
            createFile("like");
        });
        dislikeEmoji.setOnMouseClicked(event -> {
            emojiPicked = true;
            dislikeEmoji.setVisible(true);
            likeEmoji.setVisible(false);
            fireEmoji.setVisible(false);
            createFile("dislike");
        });
    }

    private void createFile(String emoji) {
        Path path = Paths.get("src/main/resources/Players/" + player.getEnemy().getUsername() + "/cardEmoji.txt");
        try {
            Files.createFile(path);
            BufferedWriter writer = Files.newBufferedWriter(Paths.get(
                    "src/main/resources/Players/" + player.getEnemy().getUsername() + "/cardEmoji.txt"));
            writer.write(emoji + " " + card.getId());
            writer.close();
        } catch (Exception e) {
            System.out.println("createFile : CardNode");
        }
    }

    public void showEmoji() {
        if (!emojiPicked) {
            fireEmoji.setVisible(true);
            dislikeEmoji.setVisible(true);
            likeEmoji.setVisible(true);
        }
    }

    public void hideEmoji() {
        if (!emojiPicked) {
            fireEmoji.setVisible(false);
            dislikeEmoji.setVisible(false);
            likeEmoji.setVisible(false);
        }
    }

    public void setEmoji(String emoji) {
        emojiPicked = true;
        switch (emoji) {
            case "fire":
                fireEmoji.setVisible(true);
                dislikeEmoji.setVisible(false);
                likeEmoji.setVisible(false);
                break;
            case "like":
                fireEmoji.setVisible(false);
                dislikeEmoji.setVisible(false);
                likeEmoji.setVisible(true);
                break;
            case "dislike":
                fireEmoji.setVisible(false);
                dislikeEmoji.setVisible(true);
                likeEmoji.setVisible(false);
                break;
        }
    }

    private void deleteRectangle() {
        for (int i = pane.getChildren().size() - 1; i >= 0; i--) {
            Node child = pane.getChildren().get(i);
            if (child instanceof Rectangle && ((Rectangle) child).getStroke().equals
                    (new Color(1.0, 1.0, 0.0, 1)))
                pane.getChildren().remove(child);
        }
    }

    public void handleMove(MouseEvent mouseEvent) {
        Time time = new Time(System.currentTimeMillis());
        deleteRectangle();

        if (mode == 0) {
            if (card.getAbility().equals("Spy"))
                rectangle = GameController.getHighlightArea(this.card.getPosition(), !isEnemy);
            else
                rectangle = GameController.getHighlightArea(this.card.getPosition(), isEnemy);

            rectangle.setStroke(new Color(1.0, 1.0, 0.0, 1));
            rectangle.setStrokeWidth(1.5);
            rectangle.setFill(null);
            pane.getChildren().add(rectangle);
            cardDetail.setImage(new Image(Objects.requireNonNull(Objects.requireNonNull
                    (RegisterView.class.getResource("/Cards/Game/" +
                            this.card.getName().replaceAll("[ :]", "").
                                    toLowerCase() + ".jpg")).toExternalForm())));
            cardDetail.setVisible(true);
            isFirstClick = true;

            getScene().setOnMousePressed(mouseEvent1 -> {
                Time time1 = new Time(System.currentTimeMillis());

                if (!mouseEvent1.equals(mouseEvent) && time1.getTime() - time.getTime() >= 20)
                    handleMoveBack(mouseEvent1);
            });
        }
    }

    private void handleMoveBack(MouseEvent mouseEvent) {
        GameView gameView = Client.getRunningClient().getGameMenu();
        if (mode == 0) {
            double initialX = mouseEvent.getSceneX();
            double initialY = mouseEvent.getSceneY();

            if (isFirstClick) {
                cardDetail.setVisible(false);
                for (DropArea dropArea : dropAreas)
                    if (dropArea.intersect(initialX, initialY)) {
                        intersectedDropArea = dropArea;
                        getScene().setCursor(Cursor.HAND);
                        if (card.getPosition().equals("Commander's Horn"))
                            intersectedDropArea.reset();

                        if (card.getName().equals("Decoy")) {
                            for (CardNode cardNode : gameView.getBoardGameCards())
                                if ((initialX > cardNode.getLayoutX()) &&
                                        (initialX < cardNode.getLayoutX() + WIDTH) &&
                                        (initialY > cardNode.getLayoutY()) &&
                                        (initialY < cardNode.getLayoutY() + HEIGHT)) {
                                    if (cardNode.getCard().getAbility().equals("Spy")) {
                                        switch (cardNode.getCard().getPosition()) {
                                            case "Close Combat Unit": {
                                                gameView.getCards(card).setIntersectedDropArea(
                                                        GameView.closeCombatPlacePlayer);
                                                break;
                                            }
                                            case "Ranged Unit": {
                                                gameView.getCards(card).setIntersectedDropArea(
                                                        GameView.rangedPlacePlayer);
                                                break;
                                            }
                                            case "Siege Unit": {
                                                gameView.getCards(card).setIntersectedDropArea(
                                                        GameView.siegePlacePlayer);
                                                break;
                                            }
                                        }
                                        cardNode.player = this.player;
                                    }

                                    Client.getRunningClient().sendRequest("server.controller.GameController",
                                            "putDecoy", Client.getRunningClient().getUsername(),
                                            String.valueOf(card.getId()), String.valueOf(cardNode.getCard().getId()));
                                    Client.getRunningClient().getObjectAnswer();
                                }
                        } else if (card.getAbility().equals("Medic"))
                            medicAbility();
                        else {
                            Client.getRunningClient().sendRequest("server.controller.GameController",
                                    "putCard", Client.getRunningClient().getUsername(),
                                    String.valueOf(card.getId()), String.valueOf(intersectedDropArea.getIndex()));
                            Client.getRunningClient().getObjectAnswer();
                        }
                        if (!card.getAbility().equals("Medic")) {
                            try {
                                Client.getRunningClient().getGameMenu().changeTurn();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                rectangle.setStroke(new Color(0, 0, 0.0, 0));
                rectangle.setStrokeWidth(0);
                pane.getChildren().remove(rectangle);
                pane.requestLayout();
                pane.getScene().setCursor(Cursor.DEFAULT);
                pane.getScene().setOnMousePressed(null);
                pane.requestFocus();
                isFirstClick = false;
            }
        }
    }

    public EventHandler<MouseEvent> redrawHandler() {
        GameView gameView = Client.getRunningClient().getGameMenu();
        return event -> {
            GameView.clickCount++;
            double clickX = event.getX();
            double clickY = event.getY();
            if (GameView.clickCount == 1 || GameView.clickCount == 2) {
                for (int i = 0; i < gameView.playerHand.size(); i++) {
                    if (gameView.playerHand.get(i).getBoundsInParent()
                            .intersects(clickX, clickY, 20, 20)) {
                        double x = gameView.playerHand.get(i).getLayoutX();
                        double y = gameView.playerHand.get(i).getLayoutY();
                        gameView.playerHand.get(i).maximizeCard(70, 45);

                        Client.getRunningClient().sendRequest("server.controller.GameController",
                                "redraw", Client.getRunningClient().getUsername(),
                                String.valueOf(gameView.playerHand.get(i).getCard().getId()));
                        Client.getRunningClient().getObjectAnswer();
                        Card selected = gameView.playerHand.get(i).getCard();
                        gameView.removeCard(selected);

                        gameView.addCard(selected, "deck", false, true);
                        selected = gameView.playerDeck.get(0).getCard();
                        gameView.removeCard(selected);
                        gameView.addCardToHand(selected, true);
                        gameView.getCards(selected).setLayoutX(x);
                        gameView.getCards(selected).setLayoutY(y);
                        gameView.getCards(selected).maximizeCard(100, 60);
                        break;
                    }
                }
            }

            if (GameView.clickCount == 2) {
                for (int i = 0; i < gameView.playerHand.size(); i++) {
                    CardNode cardNode = gameView.playerHand.get(i);
                    cardNode.setLayoutX(gameView.getInitialCoordinate().get(i).getKey());
                    cardNode.setLayoutY(gameView.getInitialCoordinate().get(i).getValue());
                    cardNode.maximizeCard(70, 45);
                }
                pane.getChildren().remove(gameView.getOverlay());

                for (CardNode handCard : gameView.playerHand)
                    gameView.setOnCardClick(handCard, handCard::handleMove);
                gameView.getLabels()[18].setVisible(false);
                try {
                    gameView.changeTurn();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }

    public int getIndex() {
        return index;
    }

    public Card getCard() {
        return this.card;
    }

    public ImageView getCardDetail() {
        return cardDetail;
    }

    public DropArea getDropArea() {
        return intersectedDropArea;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setIntersectedDropArea(DropArea dropArea) {
        this.intersectedDropArea = dropArea;
    }

    public void maximizeCard(double height, double width) {
        getChildren().remove(imageView);
        imageView = new ImageView(new Image(Objects.requireNonNull(Objects.requireNonNull(RegisterView.
                class.getResource("/Cards/Game/" + this.card.getName().replaceAll("[ :]", "").
                toLowerCase() + ".jpg")).toExternalForm())));
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        getChildren().add(imageView);
        setPrefHeight(height);
        setWidth(width);
    }

    public void setCard(Card newCard) {
        card = newCard;
        imageView.setImage(new Image(Objects.requireNonNull(Objects.requireNonNull
                (RegisterView.class.getResource("/Cards/Game/" +
                        this.card.getName().replaceAll("[ :]", "").
                                toLowerCase() + ".jpg")).toExternalForm())));
        cardDetail.setImage(new Image(Objects.requireNonNull(Objects.requireNonNull
                (RegisterView.class.getResource("/Cards/Game/" +
                        this.card.getName().replaceAll("[ :]", "").
                                toLowerCase() + ".jpg")).toExternalForm())));
    }

    public void medicAbility() {
        Time time = new Time(System.currentTimeMillis());
        ArrayList<CardNode> cardNodes = new ArrayList<>();
        GameView gameView = Client.getRunningClient().getGameMenu();
        if (gameView.playerPile.isEmpty()) {
            Client.getRunningClient().sendRequest("server.controller.GameController",
                    "putMedic", player.getUsername(), String.valueOf(this.card.getId())
                    , String.valueOf(-1)
                    , String.valueOf(this.intersectedDropArea.getIndex())
                    , String.valueOf(-1));
            Client.getRunningClient().getObjectAnswer();
            gameView.changeTurn();
            return;
        }

        Pane pane = gameView.getPane();
        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.7);
        pane.getChildren().add(overlay);

        int limit = Math.min(gameView.playerPile.size(), 10);
        int place = 0;
        for (int i = 0; i < limit; i++) {
            if (gameView.playerPile.get(i).getCard().isHero()) {
                limit = Math.min(limit + 1, gameView.playerPile.size());
                continue;
            }
            CardNode cardNode = gameView.playerPile.get(i);
            pane.getChildren().remove(cardNode);
            cardNode.setLayoutX(200 + 50 * place++);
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
            cardNode.setLayoutX(200 + 50 * place++);
            cardNode.setLayoutY(340);
            pane.getChildren().add(cardNode);
            cardNodes.add(cardNode);
            cardNode.maximizeCard(100, 60);
        }

        while (new Time(System.currentTimeMillis()).getTime() - time.getTime() <= 200) ;

        pane.setOnMouseClicked(event -> {
            if (medicCount == 0) {
                medicCount++;
                return;
            }
            double clickX = event.getX();
            double clickY = event.getY();
            Iterator<CardNode> iterator = cardNodes.iterator();
            while (iterator.hasNext()) {
                CardNode cardNode = iterator.next();
                if (cardNode.getBoundsInParent().intersects(clickX, clickY, 20, 20)) {
                    Client.getRunningClient().sendRequest("server.controller.GameController",
                            "putMedic", player.getUsername(), String.valueOf(this.card.getId())
                            , String.valueOf(cardNode.getCard().getId())
                            , String.valueOf(this.intersectedDropArea.getIndex())
                            , String.valueOf(cardNode.getDropArea().getIndex()));
                    Client.getRunningClient().getObjectAnswer();
                    cardNode.maximizeCard(70, 45);
                    iterator.remove();
                    break;
                }
            }

            for (CardNode cardNode : cardNodes) {
                cardNode.setLayoutX(856 - CardNode.WIDTH);
                cardNode.setLayoutY(490);
                cardNode.maximizeCard(70, 45);
            }
            pane.getChildren().remove(overlay);
            gameView.resetDeckPicture();
            gameView.changeTurn();
            medicCount = 0;
            gameView.getPane().setOnMouseClicked(gameView::paneClickHandler);
        });
    }

    public void setImage() {
        imageView.setImage(new Image((Objects.requireNonNull(RegisterView.class.
                getResource("/Cards/Game/" + card.getName().replaceAll("[ :]", "").
                        toLowerCase() + ".jpg")).toExternalForm())));
    }

    public void changeCard(Image image) {
        cardDetail.setImage(image);
        imageView.setImage(image);
    }
}