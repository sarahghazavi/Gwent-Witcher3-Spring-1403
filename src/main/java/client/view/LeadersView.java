package client.view;

import client.Client;
import client.controller.UserController;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LeadersView extends Application {
    @FXML
    ImageView card1;
    @FXML
    ImageView card2;
    @FXML
    ImageView card3;
    @FXML
    ImageView card4;
    @FXML
    ImageView card5;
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
    private Pane pane;
    private Client client;
    private final Map<ImageView, Label> imageLabel = new HashMap<>();

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/Leaders.fxml"));
        pane = fxmlLoader.load();
        LeadersView controller = fxmlLoader.getController();
        controller.setMenu();
        pane.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Leaders Menu");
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

    private void setMenu() throws Exception {
        client.sendRequest("server.controller.UserController",
                "getFaction", client.getUsername());
        String faction = (String) client.getObjectAnswer();

        client.sendRequest("server.controller.UserController",
                "getLeader", client.getUsername());
        String currentLeader = ((String) client.getObjectAnswer()).
                replaceAll("[ :]", "").toLowerCase() + ".jpg";

        ArrayList<String> leaders = UserController.getFactionLeaders(faction);

        for (int i = 1; i <= Objects.requireNonNull(leaders).size(); i++) {
            Field image = LeadersView.class.getDeclaredField("card" + i);
            Field name = LeadersView.class.getDeclaredField("label" + i);

            image.setAccessible(true);
            name.setAccessible(true);

            Label label = (Label) name.get(this);
            label.setText(leaders.get(i - 1));

            ImageView imageView = (ImageView) image.get(this);
            String cardName = label.getText().
                    replaceAll("[ :]", "").toLowerCase() + ".jpg";
            Image cardImage = new Image(Objects.requireNonNull(Objects.requireNonNull
                            (RegisterView.class.getResource("/Cards/Leaders/" + cardName)).
                    toExternalForm()));

            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setImage(cardImage);
            imageLabel.put(imageView, label);
            image.setAccessible(false);
            name.setAccessible(false);

            if (cardName.equals(currentLeader))
                label.setStyle("-fx-text-fill: #b20404");
        }

        if (faction.equals("Skellige")) {
            card3.setVisible(false);
            card4.setVisible(false);
            card5.setVisible(false);
            label3.setVisible(false);
            label4.setVisible(false);
            label5.setVisible(false);
        } else {
            card3.setVisible(true);
            card4.setVisible(true);
            card5.setVisible(true);
            label3.setVisible(true);
            label4.setVisible(true);
            label5.setVisible(true);
        }
    }

    public void pickLeader(MouseEvent mouseEvent) throws Exception {
        String leader = imageLabel.get((ImageView) mouseEvent.getSource()).getText();

        client.sendRequest("server.controller.UserController",
                "setLeader", client.getUsername(), leader);
        client.getObjectAnswer();

        Client.alert(Alert.AlertType.INFORMATION, "Select Leader",
                "Leader selected successfully!", "");
        client.setFirstEnter(false);
        Client.setRunningClient(client);
        client.getPreGameMenu().start(client.getStage());
    }
}