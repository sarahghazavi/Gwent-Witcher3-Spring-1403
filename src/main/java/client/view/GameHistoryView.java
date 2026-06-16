package client.view;

import client.Client;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class GameHistoryView extends Application {
    @FXML
    Button stream;
    @FXML
    Button video;
    @FXML
    VBox vbox;
    @FXML
    Label date;
    @FXML
    Label winner;
    @FXML
    Label tableUsername1;
    @FXML
    Label tableUsername2;
    @FXML
    Label me1;
    @FXML
    Label enemy1;
    @FXML
    Label me2;
    @FXML
    Label enemy2;
    @FXML
    Label me3;
    @FXML
    Label enemy3;
    @FXML
    Label meT;
    @FXML
    Label enemyT;
    @FXML
    ImageView picture1;
    @FXML
    ImageView picture2;
    @FXML
    Label vs;
    @FXML
    Label username1;
    @FXML
    Label username2;
    @FXML
    ComboBox combo;
    @FXML
    Pane pane;
    private Client client;
    private Timeline timeline;
    private String previousChoice = null;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/GameHistory.fxml")));
        pane.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Game History");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        primaryStage.show();

        client = Client.getRunningClient();
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(timeline, pane);
            } catch (Exception e) {
                System.out.println("GameHistoryView : start");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);

        try {
            client.sendRequest("server.controller.UserController",
                    "getGames", client.getUsername());
            combo.getItems().addAll(client.getArrayListAnswer());
        } catch (Exception e) {
            System.out.println("GameHistoryView : initialize");
        }
        combo.setValue("Choose Game");
        combo.setOnAction(event -> {
            String currentSelection = (String) combo.getValue();
            if (!currentSelection.equals("Choose Game") && !currentSelection.equals(previousChoice)) {
                previousChoice = currentSelection;
                handleHistory();
            }
        });
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    private void showHistoryFields() {
        vbox.setVisible(true);
        picture1.setVisible(true);
        picture2.setVisible(true);
        vs.setVisible(true);
        username1.setVisible(true);
        username2.setVisible(true);
        stream.setVisible(true);
        video.setVisible(true);
    }

    public void handleHistory() {
        client.sendRequest("server.controller.UserController",
                "getHistoryDetails", client.getUsername(), previousChoice);
        ArrayList<String> details = client.getArrayListAnswer();
        assert details != null;

        date.setText(details.get(0));
        winner.setText(details.get(1));
        username1.setText(details.get(2));
        username2.setText(details.get(3));
        tableUsername1.setText(details.get(2));
        tableUsername2.setText(details.get(3));

        me1.setText(details.get(4));
        enemy1.setText(details.get(5));
        me2.setText(details.get(6));
        enemy2.setText(details.get(7));
        me3.setText(details.get(8));
        enemy3.setText(details.get(9));
        meT.setText(details.get(10));
        enemyT.setText(details.get(11));

        showHistoryFields();
    }

    public void back() throws Exception {
        Client.setRunningClient(client);
        client.getProfileMenu().start(client.getStage());
    }

    public void goStream() throws Exception {
        client.sendRequest("server.controller.UserController",
                "getHistoryDetails", client.getUsername(), previousChoice);
        ArrayList<String> details = client.getArrayListAnswer();
        assert details != null;
        Client.gameID = Integer.parseInt(details.get(12));
        Client.setRunningClient(client);
        client.getLiveStreamMenu().start(client.getStage());
    }

    public void goVideo() throws IOException {
        client.sendRequest("server.controller.UserController",
                "getHistoryDetails", client.getUsername(), previousChoice);
        ArrayList<String> details = client.getArrayListAnswer();

        String videoPath = "src/main/resources/Players/" + client.getUsername()
                + "/Videos/" + details.get(12) + ".mp4";

//        Pane root = new Pane();
//        root.setPrefWidth(800);
//        root.setPrefHeight(600);
//        Media media = new Media(new File(videoPath).toURI().toString());
//        MediaPlayer mediaPlayer = new MediaPlayer(media);
//        MediaView mediaView = new MediaView(mediaPlayer);
//        mediaPlayer.setRate(0.5);
//        root.getChildren().add(mediaView);
//        mediaView.setFitWidth(800);
//        mediaView.setFitHeight(600);
//
//        Scene scene = new Scene(root, 800, 600);
//        Stage stage = new Stage();
//        stage.setScene(scene);
//        stage.getIcons().add(new Image(Objects.requireNonNull
//                (RegisterView.class.getResource("/Images/icons/card_ability_scorch.png")).toExternalForm()));
//        stage.setTitle("Game Video");
//        stage.setResizable(false);
//        stage.centerOnScreen();
//        stage.initModality(Modality.APPLICATION_MODAL);
//        stage.show();
//        mediaPlayer.play();
        String kmplayerPath = "C:/Program Files/KMPlayer 64X/KMPlayer64.exe";
        ProcessBuilder pb = new ProcessBuilder(kmplayerPath, videoPath);
        pb.start();
    }

    public void resetTimeLine() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("GameHistoryView : resetTimeLine");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}