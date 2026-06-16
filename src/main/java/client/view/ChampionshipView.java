package client.view;

import client.Client;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Objects;

public class ChampionshipView extends Application {
    @FXML
    VBox box;
    @FXML
    Label user1;
    @FXML
    Label user2;
    @FXML
    Label user3;
    @FXML
    Label user4;
    @FXML
    Label user5;
    @FXML
    Label user6;
    @FXML
    Label user7;
    @FXML
    Label user8;
    @FXML
    Label introduction;
    @FXML
    Button participate;
    @FXML
    Button backButton;
    @FXML
    Pane pane;
    private Label[] users;
    private Client client;
    private Timeline timeline;
    private int participants = 0;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/Championship.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Championship Contests");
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
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    public void participate() {
        users = new Label[]{user1, user2, user3, user4, user5, user6, user7, user8};
        for (int i = 0; i < 8; i++)
            users[i].setText("");

        introduction.setVisible(false);
        participate.setVisible(false);
        backButton.setVisible(false);
        box.setVisible(true);

        client.sendRequest("server.controller.UserController",
                "addChampion", client.getUsername());
        client.getObjectAnswer();

        timeline = new Timeline(new KeyFrame(Duration.millis(200), event -> {
            updateList();
            if (participants == 8) {
                timeline.stop();
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Championship Contest");
                alert.setHeaderText("Contest is started!");
                alert.setContentText("");
                alert.show();

                Timeline delay = new Timeline(new KeyFrame(Duration.seconds(10), event1 -> {
                    client.sendRequest("server.controller.UserController",
                            "removeChampions");
                    client.getObjectAnswer();
                    Client.setRunningClient(client);
                    try {
                        client.getMainMenu().start(client.getStage());
                    } catch (Exception e) {
                        System.out.println("ChampionshipView : start");
                    }
                }));
                delay.setCycleCount(1);
                delay.play();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    public void back() throws Exception {
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
    }

    public void updateList() {
        client.sendRequest("server.controller.UserController",
                "getChampions");
        ArrayList<String> champions = client.getArrayListAnswer();

        String newUser = "";
        if (champions.size() != participants) {
            for (String champion : champions)
                if (!alreadyAdded(champion))
                    newUser = champion;
            users[participants++].setText(newUser);
        }
    }

    public boolean alreadyAdded(String username) {
        for (int i = 0; i < 8; i++)
            if (users[i].getText().equals(username))
                return true;
        return false;
    }
}