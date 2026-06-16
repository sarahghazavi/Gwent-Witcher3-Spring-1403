package client.view;

import client.Client;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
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
import javafx.util.Duration;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainView extends Application {
    @FXML
    private Pane pane;
    private Client client;
    private Timeline timeline;
    private Timeline randomTimeline;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/FXML/Main.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Main Menu");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        primaryStage.show();

        client = Client.getRunningClient();
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("MainView : start");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    public void goToProfile() throws Exception {
        Client.setRunningClient(client);
        client.getProfileMenu().start(client.getStage());
    }

    public void goToScoreTable() throws Exception {
        Client.setRunningClient(client);
        client.getScoreTableMenu().start(client.getStage());
    }

    public void goToGame() throws Exception {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Start Game");
        alert.setHeaderText("Do you want a public or a private game?");
        alert.setContentText("");
        ButtonType buttonTypePublic = new ButtonType("Public");
        ButtonType buttonTypePrivate = new ButtonType("Private");
        ButtonType cancel = new ButtonType("Cancel");
        alert.getButtonTypes().setAll(buttonTypePublic, buttonTypePrivate, cancel);
        AtomicBoolean canceled = new AtomicBoolean(false);
        alert.showAndWait().ifPresent(response -> {
            if (response == buttonTypePublic)
                client.setPublic(true);
            else if (response == buttonTypePrivate)
                client.setPublic(false);
            else if (response == cancel) {
                alert.close();
                pane.requestFocus();
                canceled.set(true);
            }
        });
        if (canceled.get()) return;

        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Start Game");
            dialog.setHeaderText("Enter your opponent's username: ");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String username = result.get();

                if (username.isEmpty())
                    Client.alert(Alert.AlertType.ERROR, "Invalid Name",
                            "Enemy name field is empty!",
                            "Please try again.");
                else if (client.getUsername().equals(username))
                    Client.alert(Alert.AlertType.ERROR, "Invalid Name",
                            "You can't play with yourself!",
                            "Please try again.");
                else if (username.equalsIgnoreCase("random")) {
                    client.sendRequest("server.controller.UserController",
                            "addRandom", client.getUsername());
                    client.getObjectAnswer();
                    bringRandom();
                    break;
                } else {
                    client.sendRequest("server.controller.UserController",
                            "userAvailableForGame"
                            , client.getUsername(), username);
                    if (!(Boolean) client.getObjectAnswer())
                        Client.alert(Alert.AlertType.ERROR, "Unavailable User",
                                "You can't play with this user!",
                                "Please try someone else.");
                    else {
                        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
                        overlay.setOpacity(0.8);
                        Label label = new Label("Please wait...");
                        label.setLayoutX(401);
                        label.setLayoutY(251);
                        label.setStyle("-fx-font-size: 50; -fx-font-family: 'Gill Sans MT Condensed';-fx-text-fill: #c9a24f");
                        pane.getChildren().add(overlay);
                        pane.getChildren().add(label);
                        sendRequest(username, label, overlay);
                        return;
                    }
                }
            } else {
                pane.requestFocus();
                return;
            }
        }
    }

    private void sendRequest(String opponent, Label label, Rectangle overlay) throws Exception {
        Path path = Paths.get("src/main/resources/Players/" + opponent + "/request.txt");
        Files.createFile(path);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            writer.write(client.getUsername() + " " + client.isPublic());
        }
        waitForResponse(opponent, label, overlay);
    }

    private void waitForResponse(String opponent, Label label, Rectangle overlay) {
        Path acceptPath = Paths.get("src/main/resources/Players/" + client.getUsername() + "/acceptRequest.txt");
        Path denyPath = Paths.get("src/main/resources/Players/" + client.getUsername() + "/denyRequest.txt");

        Timeline timeline1 = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
            try {
                String situation;
                if (Files.exists(acceptPath)) {
                    situation = "accepted";
                    Files.deleteIfExists(acceptPath);
                    client.setNeutral(false);
                    client.setFirstEnter(true);
                    client.sendRequest("server.controller.UserController", "setEnemy",
                            client.getUsername(), opponent);
                    client.getObjectAnswer();
                    Client.setRunningClient(client);
                    Client.setOpponentName(opponent);
                    client.getPreGameMenu().start(client.getStage());
                } else {
                    situation = "rejected";
                    Files.deleteIfExists(denyPath);
                    Client.alert(Alert.AlertType.INFORMATION,
                            "Request", "Your Opponent has refused your request!", "");
                    pane.requestFocus();
                }
                client.sendRequest("server.controller.UserController", "addGameRequest",
                        client.getUsername(), opponent, situation);
                client.getObjectAnswer();
                pane.getChildren().remove(label);
                pane.getChildren().remove(overlay);
            } catch (Exception e) {
                System.out.println("MainView : waitForResponse");
            }
        }));
        timeline1.setCycleCount(1);
        timeline1.play();
    }

    public void resetTimeLine() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("mainView : start");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void bringRandom() {
        ListView<String> listView = new ListView<>();

        listView.setPrefWidth(280);
        listView.setPrefHeight(300);
        listView.setLayoutX(35);
        listView.setLayoutY(75);
        listView.getStyleClass().add("list-view");

        Label label = new Label("Random Requests");
        label.setLayoutX(110);
        label.setLayoutY(30);
        label.setPrefWidth(130);
        label.setPrefHeight(30);

        Button button = new Button("Confirm");
        button.setLayoutX(100);
        button.setLayoutY(390);
        button.setPrefWidth(150);
        button.setPrefHeight(40);

        Pane pane = new Pane();
        pane.setPrefWidth(350);
        pane.setPrefHeight(450);
        pane.getChildren().addAll(label, listView, button);
        pane.setStyle("-fx-background-color: #1f0e07;");
        pane.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/CSS/style.css")).toExternalForm());

        Scene scene = new Scene(pane);
        Stage randomStage = new Stage();
        randomStage.setTitle("Random Game");
        randomStage.setScene(scene);
        randomStage.getIcons().add(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icons/profile.png")).toExternalForm()));
        randomStage.setResizable(false);
        randomStage.centerOnScreen();
        randomStage.initModality(Modality.APPLICATION_MODAL);

        startRandomListRefresh(listView);

        button.setOnAction(event -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                client.sendRequest("server.controller.UserController", "removeRandom",
                        client.getUsername());
                client.getObjectAnswer();
                randomStage.close();
                startRandomGame(selected);
                stopRandomListRefresh();
            }
        });
        randomStage.show();
        randomStage.setOnCloseRequest(event -> stopRandomListRefresh());
    }

    private void startRandomGame(String opponent) {
        Path path = Paths.get("src/main/resources/Players/" + opponent + "/request.txt");
        try {
            Files.createFile(path);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
                writer.write(client.getUsername());
            }
        } catch (Exception e) {
            System.out.println("MainView : startRandomGame");
        }

        Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
        overlay.setOpacity(0.8);
        Label label = new Label("Please wait...");
        label.setLayoutX(401);
        label.setLayoutY(251);
        label.setStyle("-fx-font-size: 50; -fx-font-family: 'Gill Sans MT Condensed';-fx-text-fill: #c9a24f");
        pane.getChildren().add(overlay);
        pane.getChildren().add(label);
        Path acceptPath = Paths.get("src/main/resources/Players/" + client.getUsername() + "/acceptRequest.txt");
        Path denyPath = Paths.get("src/main/resources/Players/" + client.getUsername() + "/denyRequest.txt");

        Timeline timeline1 = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
            try {
                if (Files.exists(acceptPath)) {
                    client.sendRequest("server.controller.UserController", "removeRandom",
                            opponent);
                    client.getObjectAnswer();

                    Files.deleteIfExists(acceptPath);
                    client.setNeutral(false);
                    client.setFirstEnter(true);
                    client.sendRequest("server.controller.UserController", "setEnemy",
                            client.getUsername(), opponent);
                    client.getObjectAnswer();
                    Client.setRunningClient(client);
                    Client.setOpponentName(opponent);
                    client.getPreGameMenu().start(client.getStage());
                } else {
                    Files.deleteIfExists(denyPath);
                    Client.alert(Alert.AlertType.INFORMATION,
                            "Request", "Your Opponent has refused your request!", "");
                    pane.requestFocus();
                }
                pane.getChildren().remove(label);
                pane.getChildren().remove(overlay);
            } catch (Exception e) {
                System.out.println("MainView : waitForResponse");
            }
        }));
        timeline1.setCycleCount(1);
        timeline1.play();
    }

    private void startRandomListRefresh(ListView<String> listView) {
        randomTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> updateRandomList(listView)));
        randomTimeline.setCycleCount(Timeline.INDEFINITE);
        randomTimeline.play();
    }

    private void updateRandomList(ListView<String> listView) {
        client.sendRequest("server.controller.UserController",
                "getRandoms");
        ArrayList<String> randomUsers = client.getArrayListAnswer();
        ArrayList<String> withoutMe = new ArrayList<>();
        for (String s : randomUsers)
            if (!s.equals(client.getUsername())) withoutMe.add(s);
        listView.setItems(FXCollections.observableArrayList(withoutMe));
    }

    private void stopRandomListRefresh() {
        if (randomTimeline != null)
            randomTimeline.stop();
    }

    public void goLiveStream() throws Exception {
        Client.gameID = -1;
        Client.setRunningClient(client);
        client.getLiveStreamMenu().start(client.getStage());
    }

    public void goToChampionship() throws Exception {
        Client.setRunningClient(client);
        client.getChampionshipMenu().start(client.getStage());
    }

    public void logout() throws Exception {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setContentText("");
        alert.setHeaderText("You will be logged out!");
        alert.showAndWait();
        if (alert.getResult().getButtonData().isCancelButton()) {
            pane.requestFocus();
            return;
        }
        client.sendRequest("server.controller.UserController", "setStayLogin"
                , "", String.valueOf(false));
        client.getObjectAnswer();
        client.sendRequest("server.controller.UserController", "logout");
        client.getObjectAnswer();
        Client.setRunningClient(client);
        client.getRegisterMenu().start(client.getStage());
    }
}