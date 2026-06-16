package client.view;

import client.Client;
import client.controller.UserController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;

public class ProfileView extends Application {
    @FXML
    private Pane pane;
    private Client client;
    private Timeline timeline;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/FXML/Profile.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Profile Menu");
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
                System.out.println("ProfileView : start");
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

    public void showUserInfo() {
        String user = client.getUsername();
        Label username = new Label("Username: " + user);

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "nickname");
        Label nickname = new Label("Nick Name: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "highestScore");
        Label highestScore = new Label("Highest Score: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController", "getRank", user);
        Label rank = new Label("Rank: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "games");
        Label games = new Label("Total Games: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "wins");
        Label wins = new Label("Number of Wins: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "lost");
        Label lost = new Label("Number of Losses: " + client.getObjectAnswer());

        client.sendRequest("server.controller.UserController",
                "getUserField", user, "equals");
        Label equals = new Label("Number of Equal Games: " + client.getObjectAnswer());

        Button button = new Button("Ok");
        button.setPrefWidth(120);
        button.setPrefHeight(40);

        username.getStyleClass().add("label");
        nickname.getStyleClass().add("label");
        highestScore.getStyleClass().add("label");
        rank.getStyleClass().add("label");
        games.getStyleClass().add("label");
        wins.getStyleClass().add("label");
        lost.getStyleClass().add("label");
        equals.getStyleClass().add("label");
        button.getStyleClass().add("button");

        username.setLayoutY(30);
        nickname.setLayoutY(80);
        highestScore.setLayoutY(130);
        rank.setLayoutY(180);
        games.setLayoutY(230);
        wins.setLayoutY(280);
        lost.setLayoutY(230);
        equals.setLayoutY(280);
        button.setLayoutY(330);

        username.setLayoutX(50);
        nickname.setLayoutX(50);
        highestScore.setLayoutX(50);
        rank.setLayoutX(50);
        games.setLayoutX(50);
        wins.setLayoutX(50);
        lost.setLayoutX(250);
        equals.setLayoutX(250);
        button.setLayoutX(190);

        Pane pane1 = new Pane();
        pane1.setPrefHeight(400);
        pane1.setPrefWidth(500);
        pane1.getChildren().addAll(username, nickname, highestScore, rank, games, wins, lost, equals, button);
        pane1.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane1, 500, 400);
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

        button.setOnMouseClicked(event -> {
            stage.close();
            pane.requestFocus();
        });
    }

    public void showGameHistory() throws Exception {
        client.sendRequest("server.controller.UserController",
                "hasGameHistory", client.getUsername());
        if (!(Boolean) client.getObjectAnswer()) {
            Client.alert(Alert.AlertType.ERROR, "Game History", "You haven't played any games!"
                    , "Please play one game and check game history.");
            return;
        }
        Client.setRunningClient(client);
        client.getGameHistoryMenu().start(client.getStage());
    }

    public void goToRequest() throws Exception {
        Client.setRunningClient(client);
        client.getRequestMenu().start(client.getStage());
    }

    public void changeUsername() {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Change Username");
            dialog.setHeaderText("Enter your new username:");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String username = result.get();

                if (UserController.isUsernameInvalid(username)) {
                    Client.alert(Alert.AlertType.ERROR, "Check Username", "Invalid username!",
                            "Username can have letters, numbers and -");
                    continue;
                } else if (username.equals(client.getUsername())) {
                    Client.alert(Alert.AlertType.ERROR, "Check Username",
                            "Your username should be different from the old one!",
                            "Please try again.");
                    continue;
                }
                client.sendRequest("server.controller.UserController",
                        "usernameExists", username);
                if ((Boolean) client.getObjectAnswer()) {
                    client.sendRequest("server.controller.UserController",
                            "createUsername", username);
                    username = (String) client.getObjectAnswer();
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Username Exists");
                    alert.setHeaderText("This username already exists!");
                    alert.setContentText("You will use this username: " + username);
                    alert.showAndWait();
                    if (!alert.getResult().getButtonData().isCancelButton()) {
                        client.sendRequest("server.controller.UserController",
                                "setUsername", client.getUsername(), username);
                        client.getObjectAnswer();
                        client.setUsername(username);
                        pane.requestFocus();
                        break;
                    }
                } else {
                    client.sendRequest("server.controller.UserController",
                            "setUsername", client.getUsername(), username);
                    client.getObjectAnswer();
                    client.setUsername(username);
                    Client.alert(Alert.AlertType.INFORMATION, "Change Username",
                            "Your username has changed successfully!", "");
                }
            }
            pane.requestFocus();
            break;
        }
    }

    public void changePassword() {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Change Password");
            dialog.setHeaderText("Enter a new password:");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String password = result.get();

                if (password.equalsIgnoreCase("random")) {
                    String str = handleRandomPassword();
                    if (str == null)
                        break;
                    client.sendRequest("server.controller.UserController",
                            "setField", client.getUsername(), "password", str);
                    client.getObjectAnswer();
                    Client.alert(Alert.AlertType.INFORMATION, "Change Password",
                            "Your password has changed successfully!", "");
                    pane.requestFocus();
                    break;
                } else if (UserController.isPasswordInvalid(password)) {
                    Client.alert(Alert.AlertType.ERROR, "Check Password", "Invalid password!",
                            "Password can have letters, numbers, and @#$^&%");
                    continue;
                }
                client.sendRequest("server.controller.UserController",
                        "getUserField", client.getUsername(), "password");
                if (password.equals(client.getObjectAnswer())) {
                    Client.alert(Alert.AlertType.ERROR, "Check Password",
                            "Your password should be different from the old one!",
                            "Please try again.");
                } else {
                    if (!client.getRegisterMenu().checkPasswordWeakness(password)) {
                        client.sendRequest("server.controller.UserController",
                                "setField", client.getUsername(), "password", password);
                        client.getObjectAnswer();
                        Client.alert(Alert.AlertType.INFORMATION, "Change Password",
                                "Your password has changed successfully!", "");
                        pane.requestFocus();
                        break;
                    }
                }
            } else {
                pane.requestFocus();
                break;
            }
        }
    }

    public void changeNickname() {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Change Nickname");
            dialog.setHeaderText("Enter your new nickname:");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String nickname = result.get();

                client.sendRequest("server.controller.UserController",
                        "getUserField", client.getUsername(), "nickname");
                if (nickname.equals(client.getObjectAnswer()))
                    Client.alert(Alert.AlertType.ERROR, "Check Nickname",
                            "Your nickname should be different from the old one!",
                            "Please try again.");
                else {
                    client.sendRequest("server.controller.UserController",
                            "setField", client.getUsername(), "nickname", nickname);
                    client.getObjectAnswer();
                    Client.alert(Alert.AlertType.INFORMATION, "Change Nickname",
                            "Your nickname has changed successfully!", "");
                    pane.requestFocus();
                    break;
                }
            } else {
                pane.requestFocus();
                break;
            }
        }
    }

    public void changeEmail() {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Change Email");
            dialog.setHeaderText("Enter your new email:");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String email = result.get();

                if (UserController.isEmailInvalid(email)) {
                    Client.alert(Alert.AlertType.ERROR, "Check Email", "Invalid email!",
                            "Email should be in format example@example.com");
                    pane.requestFocus();
                    continue;
                }
                client.sendRequest("server.controller.UserController",
                        "getUserField", client.getUsername(), "email");
                if (email.equals(client.getObjectAnswer()))
                    Client.alert(Alert.AlertType.ERROR, "Check Email",
                            "Your email should be different from the old one!",
                            "Please try again.");
                else {
                    client.sendRequest("server.controller.UserController",
                            "setField", client.getUsername(), "email", email);
                    client.getObjectAnswer();
                    Client.alert(Alert.AlertType.INFORMATION, "Change Email",
                            "Your email has changed successfully!", "");
                    pane.requestFocus();
                    break;
                }
            } else {
                pane.requestFocus();
                break;
            }
        }
    }

    public void back() throws Exception {
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
    }

    private String handleRandomPassword() {
        String password;

        while (true) {
            password = UserController.getRandomPassword();

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Random Password");
            alert.setHeaderText("Do you want to use this random password?");
            alert.setContentText(password);
            alert.showAndWait();

            if (alert.getResult().getButtonData().isCancelButton())
                return null;
            else
                return password;
        }
    }

    public void showGameRequests() {
        TableView<Map.Entry<String, String>> table = new TableView<>();
        TableColumn<Map.Entry<String, String>, String> usernameCol = new TableColumn<>("Username");
        TableColumn<Map.Entry<String, String>, String> situationCol = new TableColumn<>("Situation");

        client.sendRequest("server.controller.UserController", "hasGameRequest"
                , client.getUsername());
        if (!(Boolean) client.getObjectAnswer()) {
            Client.alert(Alert.AlertType.ERROR, "Game Requests",
                    "You don't have any game requests!", "");
            return;
        }

        client.sendRequest("server.controller.UserController", "getGameRequests"
                , client.getUsername());
        Map<String, List<String>> gameRequests = client.getMultiMapAnswer();

        ObservableList<Map.Entry<String, String>> data = FXCollections.observableArrayList();
        gameRequests.forEach((username, situations) -> {
            for (String situation : situations)
                data.add(new AbstractMap.SimpleEntry<>(username, situation));
        });
        table.setItems(data);

        usernameCol.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getKey()));
        situationCol.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getValue()));

        situationCol.setCellFactory(column -> new TableCell<Map.Entry<String, String>, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    setText(item);
                    if (item.equals("accepted"))
                        setStyle("-fx-text-fill: #065906;");
                    else
                        setStyle("-fx-text-fill: #700e0e;");
                } else {
                    setText(null);
                    setStyle(null);
                }
            }
        });

        table.setPrefWidth(300);
        table.setPrefHeight(400);
        table.setLayoutX(25);
        table.setLayoutY(25);
        usernameCol.setPrefWidth(150);
        situationCol.setPrefWidth(150);
        table.getColumns().add(usernameCol);
        table.getColumns().add(situationCol);
        table.refresh();
        table.getColumns().forEach(column -> {
            column.setSortable(false);
            column.setResizable(false);
        });
        table.setEditable(false);
        table.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getTarget().toString().contains("TableColumnHeader"))
                event.consume();
        });

        Pane pane1 = new Pane();
        pane1.setPrefHeight(450);
        pane1.setPrefWidth(350);
        pane1.getChildren().addAll(table);
        pane1.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane1, 350, 450);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/CSS/style.css")).toExternalForm());
        table.setOnMouseClicked(event -> {
            if (table.getSelectionModel().getSelectedItem() != null) {
                pane1.requestFocus();
                event.consume();
            }
        });

        Stage stage = new Stage();
        stage.setTitle("Game Requests");
        stage.setScene(scene);
        stage.getIcons().add(new Image(Objects.requireNonNull
                (RegisterView.class.getResource("/Images/icons/profile.png")).toExternalForm()));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }

    public void resetTimeLine() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("ProfileView : resetTimeLine");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}