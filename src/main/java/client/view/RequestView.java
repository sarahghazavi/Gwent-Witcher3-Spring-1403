package client.view;

import client.Client;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class RequestView extends Application {
    @FXML
    Label label1;
    @FXML
    Label label2;
    @FXML
    Label label3;
    @FXML
    Label label4;
    @FXML
    Label label5;
    @FXML
    Label label6;
    @FXML
    Label label7;
    @FXML
    Label label8;
    @FXML
    Label label9;
    @FXML
    Label label10;
    @FXML
    Label label11;
    @FXML
    Label label12;
    @FXML
    Label label13;
    @FXML
    Label label14;
    @FXML
    Label label15;
    @FXML
    Label label16;
    @FXML
    Label label17;
    @FXML
    Label label18;
    @FXML
    Label label19;
    @FXML
    Label label20;
    @FXML
    Label label21;
    @FXML
    Label label22;
    @FXML
    Label label23;
    @FXML
    Label label24;
    @FXML
    Label label25;
    @FXML
    Label label26;
    @FXML
    Label label27;
    @FXML
    Label label28;
    @FXML
    Label label29;
    @FXML
    Label label30;
    @FXML
    Label label31;
    @FXML
    Label label32;
    @FXML
    Label label33;
    @FXML
    Label label34;
    @FXML
    Label label35;
    @FXML
    Label label36;
    @FXML
    Label label37;
    @FXML
    Label label38;
    @FXML
    Label label39;
    @FXML
    Label label40;
    @FXML
    Label label41;
    @FXML
    Label label42;
    @FXML
    Label label43;
    @FXML
    Label label44;
    @FXML
    Label label45;
    @FXML
    Label label46;
    @FXML
    Label label47;
    @FXML
    Label label48;

    @FXML
    CheckBox check25;
    @FXML
    CheckBox check26;
    @FXML
    CheckBox check27;
    @FXML
    CheckBox check28;
    @FXML
    CheckBox check29;
    @FXML
    CheckBox check30;
    @FXML
    CheckBox check31;
    @FXML
    CheckBox check32;
    @FXML
    CheckBox check33;
    @FXML
    CheckBox check34;
    @FXML
    CheckBox check35;
    @FXML
    CheckBox check36;

    @FXML
    ScrollPane deniedRequestsS;
    @FXML
    HBox deniedRequestsH;
    @FXML
    ScrollPane fromMeRequestsS;
    @FXML
    HBox fromMeRequestsH;
    @FXML
    ScrollPane toMeRequestsS;
    @FXML
    HBox toMeRequestsH;
    @FXML
    ScrollPane friendsS;
    @FXML
    HBox friendsH;
    @FXML
    Pane pane;
    private Client client;
    private Timeline timeline;

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/Request.fxml"));
        pane = fxmlLoader.load();
        RequestView controller = fxmlLoader.getController();
        controller.setMenu();
        pane.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Request Menu");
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
                System.out.println("RequestView : start");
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

    public void setMenu() {
        client.sendRequest("server.controller.UserController",
                "getArrayFields", client.getUsername(), "deniedRequests");
        ArrayList<String> deniedRequests = client.getArrayListAnswer();
        client.sendRequest("server.controller.UserController",
                "getArrayFields", client.getUsername(), "toMeRequests");
        ArrayList<String> toMeRequests = client.getArrayListAnswer();
        client.sendRequest("server.controller.UserController",
                "getArrayFields", client.getUsername(), "fromMeRequests");
        ArrayList<String> fromMeRequests = client.getArrayListAnswer();
        client.sendRequest("server.controller.UserController",
                "getArrayFields", client.getUsername(), "friends");
        ArrayList<String> friends = client.getArrayListAnswer();

        try {
            setDeniedRequests(deniedRequests);
            setFromMeRequests(fromMeRequests);
            setToMeRequests(toMeRequests);
            setFriends(friends);
        } catch (Exception e) {
            System.out.println("RequestView : setMenu");
        }
    }

    public void setDeniedRequests(ArrayList<String> deniedRequests) throws Exception {
        for (int i = 1; i <= deniedRequests.size(); i++) {
            Field field = RequestView.class.getDeclaredField("label" + i);
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText(deniedRequests.get(i - 1));
            field.setAccessible(false);
        }

        for (int i = deniedRequests.size() + 1; i <= 12; i++) {
            Field field = RequestView.class.getDeclaredField("label" + i);
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText("");
            field.setAccessible(false);
        }

        deniedRequestsS.setStyle("-fx-background-color: #1f0e07");
        deniedRequestsH.setStyle("-fx-background-color: #1f0e07");
    }

    public void setFromMeRequests(ArrayList<String> fromMeRequests) throws Exception {
        for (int i = 1; i <= fromMeRequests.size(); i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 12));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText(fromMeRequests.get(i - 1));
            field.setAccessible(false);
        }

        for (int i = fromMeRequests.size() + 1; i <= 12; i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 12));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText("");
            field.setAccessible(false);
        }

        fromMeRequestsS.setStyle("-fx-background-color: #1f0e07");
        fromMeRequestsH.setStyle("-fx-background-color: #1f0e07");
    }

    public void setToMeRequests(ArrayList<String> toMeRequests) throws Exception {
        for (int i = 1; i <= toMeRequests.size(); i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 24));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText(toMeRequests.get(i - 1));
            field.setAccessible(false);

            Field check = RequestView.class.getDeclaredField("check" + (i + 24));
            check.setAccessible(true);
            CheckBox checkBox = (CheckBox) check.get(this);
            checkBox.setSelected(false);
            check.setAccessible(false);
        }

        for (int i = toMeRequests.size() + 1; i <= 12; i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 24));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText("");
            field.setAccessible(false);

            Field check = RequestView.class.getDeclaredField("check" + (i + 24));
            check.setAccessible(true);
            CheckBox checkBox = (CheckBox) check.get(this);
            checkBox.setVisible(false);
            check.setAccessible(false);
        }

        toMeRequestsS.setStyle("-fx-background-color: #1f0e07");
        toMeRequestsH.setStyle("-fx-background-color: #1f0e07");
    }

    public void setFriends(ArrayList<String> friends) throws Exception {
        for (int i = 1; i <= friends.size(); i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 36));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText(friends.get(i - 1));
            field.setAccessible(false);
        }

        for (int i = friends.size() + 1; i <= 12; i++) {
            Field field = RequestView.class.getDeclaredField("label" + (i + 36));
            field.setAccessible(true);
            Label label = (Label) field.get(this);
            label.setText("");
            field.setAccessible(false);
        }

        friendsS.setStyle("-fx-background-color: #1f0e07");
        friendsH.setStyle("-fx-background-color: #1f0e07");
    }

    public void back() throws Exception {
        Client.setRunningClient(client);
        client.getProfileMenu().start(client.getStage());
    }

    public void acceptRequest() throws Exception {
        for (int i = 25; i <= 36; i++) {
            Field check = RequestView.class.getDeclaredField("check" + i);
            check.setAccessible(true);
            CheckBox checkBox = (CheckBox) check.get(this);
            if (checkBox.isSelected()) {
                Label label = (Label) getClass().getDeclaredField("label" + i).get(this);
                String another = label.getText().trim();

                client.sendRequest("server.controller.UserController", "addToField",
                        client.getUsername(), "friends", another);
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "addToField",
                        another, "friends", client.getUsername());
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "removeFromField",
                        client.getUsername(), "toMeRequests", another);
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "removeFromField",
                        another, "fromMeRequests", client.getUsername());
                client.getObjectAnswer();
            }
            check.setAccessible(false);
        }

        Client.alert(Alert.AlertType.INFORMATION, "Accepting Successful",
                "Selected users are added to your friends list!", "");
        setMenu();
    }

    public void denyRequest() throws Exception {
        for (int i = 25; i <= 36; i++) {
            Field check = RequestView.class.getDeclaredField("check" + i);
            check.setAccessible(true);
            CheckBox checkBox = (CheckBox) check.get(this);
            if (checkBox.isSelected()) {
                Label label = (Label) getClass().getDeclaredField("label" + i).get(this);
                String another = label.getText().trim();

                client.sendRequest("server.controller.UserController", "addToField",
                        another, "deniedRequests", client.getUsername());
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "removeFromField",
                        client.getUsername(), "toMeRequests", another);
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "removeFromField",
                        another, "fromMeRequests", client.getUsername());
                client.getObjectAnswer();
            }
            check.setAccessible(false);
        }

        Client.alert(Alert.AlertType.INFORMATION, "Denying Successful",
                "Selected users are denied to follow you!", "");
        setMenu();
    }

    public void sendRequest() throws Exception {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Friendship Request");
        dialog.setHeaderText("Enter a username to send friendship request: ");
        dialog.setContentText("");

        while (true) {
            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String username = result.get();
                if (client.getUsername().equals(username)) {
                    Client.alert(Alert.AlertType.ERROR, "Friendship Request",
                            "You can't send requests to yourself!", "Please try again.");
                    continue;
                }
                client.sendRequest("server.controller.UserController", "getArrayFields",
                        client.getUsername(), "friends");
                if (client.getArrayListAnswer().contains(username)) {
                    Client.alert(Alert.AlertType.ERROR, "Friendship Request",
                            "You and " + username + " are already friends!", "");
                    continue;
                }

                showFriendStage(username).thenAccept(accepted -> {
                    if (accepted) {
                        try {
                            client.sendRequest("server.controller.UserController", "addToField",
                                    client.getUsername(), "fromMeRequests", username);
                            client.getObjectAnswer();
                            client.sendRequest("server.controller.UserController", "addToField",
                                    username, "toMeRequests", client.getUsername());
                            client.getObjectAnswer();
                            Client.alert(Alert.AlertType.INFORMATION, "Friendship Request",
                                    "Your request has been sent successfully!", "");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Platform.runLater(this::setMenu);
                });
                break;
            }
        }
//        setMenu();
    }

    private CompletableFuture<Boolean> showFriendStage(String friend) throws Exception {
        CompletableFuture<Boolean> resultFuture = new CompletableFuture<>();

        ImageView imageView = new ImageView(new Image(Objects.requireNonNull
                (getClass().getResource("/Images/icons/profile.png")).openStream()));
        Label username = new Label("Username: " + friend);

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "nickname");
        Label nickname = new Label("Nick Name: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "highestScore");
        Label highestScore = new Label("Highest Score: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController", "getRank", friend);
        Label rank = new Label("Rank: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "games");
        Label games = new Label("Total Games: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "wins");
        Label wins = new Label("Number of Wins: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "lost");
        Label lost = new Label("Number of Losses: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", friend, "equals");
        Label equals = new Label("Number of Equal Games: " + client.getObjectAnswer());

        Button request = new Button("Request");
        Button cancel = new Button("Cancel");

        username.getStyleClass().add("label");
        nickname.getStyleClass().add("label");
        highestScore.getStyleClass().add("label");
        rank.getStyleClass().add("label");
        games.getStyleClass().add("label");
        wins.getStyleClass().add("label");
        lost.getStyleClass().add("label");
        equals.getStyleClass().add("label");
        request.getStyleClass().add("button");
        cancel.getStyleClass().add("button");

        imageView.setLayoutX(144);
        imageView.setLayoutY(25);
        imageView.setFitWidth(212);
        imageView.setFitHeight(215);

        request.setPrefWidth(100);
        request.setPrefHeight(40);
        cancel.setPrefWidth(100);
        cancel.setPrefHeight(40);

        username.setLayoutY(230);
        nickname.setLayoutY(280);
        highestScore.setLayoutY(330);
        rank.setLayoutY(380);
        games.setLayoutY(430);
        wins.setLayoutY(480);
        lost.setLayoutY(430);
        equals.setLayoutY(480);
        request.setLayoutY(530);
        cancel.setLayoutY(530);

        username.setLayoutX(50);
        nickname.setLayoutX(50);
        highestScore.setLayoutX(50);
        rank.setLayoutX(50);
        games.setLayoutX(50);
        wins.setLayoutX(50);
        lost.setLayoutX(250);
        equals.setLayoutX(250);
        request.setLayoutX(135);
        cancel.setLayoutX(265);

        Pane pane1 = new Pane();
        pane1.setPrefHeight(600);
        pane1.setPrefWidth(500);
        pane1.getChildren().addAll(username, nickname, highestScore,
                rank, games, wins, lost, equals, imageView, request, cancel);
        pane1.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane1, 500, 600);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/CSS/style.css")).toExternalForm());

        Stage stage = new Stage();
        stage.setTitle("User Information");
        stage.setScene(scene);
        stage.getIcons().add(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icons/profile.png")).toExternalForm()));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();

        request.setOnMouseClicked(event -> {
            resultFuture.complete(true);
            stage.close();
        });
        cancel.setOnMouseClicked(event -> {
            resultFuture.complete(false);
            stage.close();
        });

        return resultFuture;
    }

    public void resetTimeLine() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("RequestView : resetTimeLine");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}