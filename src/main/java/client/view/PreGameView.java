package client.view;

import client.Client;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import client.model.Player;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Objects;

public class PreGameView extends Application {
    @FXML
    Label waitLabel;
    @FXML
    private ComboBox combo;
    @FXML
    private Pane pane;
    private String previousChoice = null;
    private Client client;

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/PreGame.fxml"));
        pane = fxmlLoader.load();
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        PreGameView controller = fxmlLoader.getController();
        controller.setMenu();
        client = Client.getRunningClient();
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Pre Game Menu");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        if (client.isFirstEnter()) {
            client.sendRequest("server.controller.UserController",
                    "resetDeck", client.getUsername());
            client.getObjectAnswer();
            client.sendRequest("server.controller.UserController",
                    "setInitialDeck", client.getUsername());
            client.getObjectAnswer();
        }
        primaryStage.show();
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);

        combo.setOnAction(event -> {
            String currentSelection = (String) combo.getValue();
            if (currentSelection != null && !currentSelection.equals(previousChoice)) {
                previousChoice = currentSelection;
                try {
                    setFaction();
                } catch (Exception e) {
                    System.out.println("PreGameView : setFaction");
                }
            }
        });
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    public void setMenu() {
        if (client.isNeutral())
            combo.setValue("Neutral");
        else {
            client.sendRequest("server.controller.UserController",
                    "getFaction", client.getUsername());
            combo.setValue(client.getObjectAnswer());
        }
        resetFocus();
    }

    public void setFaction() {
        String choice = (String) combo.getValue();
        if (choice == null || choice.isEmpty())
            return;
        String oldFaction;
        client.sendRequest("server.controller.UserController",
                "getFaction", client.getUsername());
        oldFaction = (String) client.getObjectAnswer();
        if (choice.equals(oldFaction)) {
            client.setNeutral(false);
            return;
        }
        if (choice.equals("Neutral")) {
            client.setNeutral(true);
            return;
        }

        client.sendRequest("server.controller.UserController",
                "setFaction", client.getUsername(), choice);
        client.getObjectAnswer();

        client.sendRequest("server.controller.UserController",
                "getRandomLeader", choice);
        String leader = ((String) client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "setLeader", client.getUsername(), leader);
        client.getObjectAnswer();

        client.sendRequest("server.controller.UserController",
                "resetDeck", client.getUsername());
        client.getObjectAnswer();

        client.setNeutral(false);

        try {
            Files.deleteIfExists(Paths.get("src/main/resources/Players/",
                    client.getUsername(), "/lastDeck.json"));
        } catch (Exception e) {
            System.out.println("Delete failed");
        }
        previousChoice = null;
    }

    public void showCards() throws Exception {
        Client.setRunningClient(client);
        client.getCardsMenu().start(client.getStage());
    }

    public void showDeck() throws Exception {
        Client.setRunningClient(client);
        client.getDeckMenu().start(client.getStage());
    }

    public void showUserInfo() {
        String user = client.getUsername();
        Label username = new Label("Username: " + user);

        client.sendRequest("server.controller.UserController",
                "getFaction", client.getUsername());
        Label faction = new Label("Faction: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getDeck", client.getUsername());
        Label total = new Label("Total Cards: " + client.getArrayListAnswer().size());

        client.sendRequest("server.controller.UserController",
                "getUnitsNumber", client.getUsername());
        Label units = new Label("Unit Cards: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getSpecialsNumber", client.getUsername());
        Label specials = new Label("Special Cards: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getHeroNumber", client.getUsername());
        Label heroes = new Label("Hero Cards: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getTotalPower", client.getUsername());
        Label power = new Label("Total Power: " + client.getObjectAnswer());

        Button button = new Button("Ok");
        button.setPrefWidth(120);
        button.setPrefHeight(40);
        button.setLayoutX(140);
        button.setLayoutY(385);
        button.getStyleClass().add("button");

        username.getStyleClass().add("label");
        faction.getStyleClass().add("label");
        total.getStyleClass().add("label");
        units.getStyleClass().add("label");
        specials.getStyleClass().add("label");
        heroes.getStyleClass().add("label");
        power.getStyleClass().add("label");

        username.setLayoutY(100);
        username.setLayoutX(40);
        faction.setLayoutY(150);
        faction.setLayoutX(40);
        total.setLayoutY(200);
        total.setLayoutX(40);
        units.setLayoutY(250);
        units.setLayoutX(40);
        specials.setLayoutY(300);
        specials.setLayoutX(40);
        heroes.setLayoutY(350);
        heroes.setLayoutX(40);
        power.setLayoutY(300);
        power.setLayoutX(230);

        Pane pane1 = new Pane();
        pane1.setPrefHeight(500);
        pane1.setPrefWidth(400);
        pane1.getChildren().addAll(username, faction, total, units, specials, heroes, power, button);
        pane1.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane1, 400, 500);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/CSS/style.css")).toExternalForm());

        Stage stage = new Stage();
        stage.setTitle("User Game Information");
        stage.setScene(scene);
        stage.getIcons().add(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icons/profile.png")).toExternalForm()));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();

        button.setOnMouseClicked(event -> {
            stage.close();
            pane.requestFocus();
        });
    }

    public void showLeaders() throws Exception {
        Client.setRunningClient(client);
        client.getLeadersMenu().start(client.getStage());
    }

    public void startGame() {
        client.sendRequest("server.controller.UserController",
                "getUnitsNumber", client.getUsername());
        if (Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", "")) < 22) {
            Client.alert(Alert.AlertType.ERROR, "Invalid Action",
                    "You can't continue before filling deck!",
                    "Add 22 unit cards or more to your deck and try again.");
            return;
        }

        client.sendRequest("server.controller.UserController",
                "getSpecialsNumber", client.getUsername());
        if (Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", "")) > 10) {
            Client.alert(Alert.AlertType.ERROR, "Invalid Action",
                    "You can't continue with more than 10 special cards!",
                    "Please try again.");
            return;
        }

        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.8);
        pane.getChildren().add(overlay);
        pane.getChildren().remove(waitLabel);
        pane.getChildren().add(waitLabel);
        waitLabel.setVisible(true);
        client.sendRequest("server.controller.UserController",
                "saveDeck", "src/main/resources/Players/" + client.getUsername(),
                "lastDeck", client.getUsername());
        client.getObjectAnswer();
        client.sendRequest("server.controller.UserController",
                "startGame", client.getUsername(), client.isPublic());

        if ((Boolean) client.getObjectAnswer()) { // second client
            Client.setPlayer(setPlayer(client.getUsername()));
            Client.getPlayer().setEnemy(setPlayer(Client.getOpponentName()));
            try {
                Client.setRunningClient(client);
                client.getGameMenu().start(client.getStage());
                pane.getChildren().remove(overlay);
                waitLabel.setVisible(false);
            } catch (Exception e) {
                System.out.println("starting game failed");
            }

        } else {
            File startGame = new File("src/main/resources/Players/" +
                    client.getUsername() + "/startGame.txt");
            while (!startGame.exists()) ;
            Client.setPlayer(setPlayer(client.getUsername()));
            Client.getPlayer().setEnemy(setPlayer(Client.getOpponentName()));
            try {
                Client.setRunningClient(client);
                client.getGameMenu().start(client.getStage());
                pane.getChildren().remove(overlay);
                waitLabel.setVisible(false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private Player setPlayer(String username) {
        client.sendRequest("server.controller.UserController",
                "getFaction", username);
        String faction = (String) client.getObjectAnswer();
        client.sendRequest("server.controller.UserController",
                "getLeader", username);
        String leader = (String) client.getObjectAnswer();
        client.sendRequest("server.controller.UserController",
                "getDeckServer", username);
        HashMap<Integer, String> deck = client.getMapCardAnswer();
        client.sendRequest("server.controller.UserController",
                "getHandServer", username);
        HashMap<Integer, String> hand = client.getMapCardAnswer();
        return new Player(username, faction, leader, deck, hand);
    }
}