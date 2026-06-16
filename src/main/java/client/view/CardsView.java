package client.view;

import client.Client;
import client.controller.UserController;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Objects;

public class CardsView extends Application {
    @FXML
    private ImageView frame;
    @FXML
    private Button add;
    @FXML
    private ImageView picture;
    @FXML
    private Label powerLabel;
    @FXML
    private Label remainingLabel;
    @FXML
    private Label numberLabel;
    @FXML
    private Label abilityLabel;
    @FXML
    private Label positionLabel;
    @FXML
    private Label typeLabel;
    @FXML
    private Label name;
    @FXML
    private Label type;
    @FXML
    private Label position;
    @FXML
    private Label ability;
    @FXML
    private Label remaining;
    @FXML
    private Label number;
    @FXML
    private Label power;
    @FXML
    private ComboBox combo;
    @FXML
    ProgressBar progressBar;
    @FXML
    Pane pane;
    private Client client;
    private String previousChoice = null;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/Cards.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Cards Menu");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(scene);
        pane.requestFocus();
        primaryStage.show();

        client = Client.getRunningClient();
    }

    @FXML
    public void initialize() throws Exception {
        client = Client.getRunningClient();
        Client.setRunningClient(client);

        if (client.isNeutral())
            combo.getItems().addAll(UserController.getFactionCards("Neutral"));
        else {
            client.sendRequest("server.controller.UserController",
                    "getFaction", client.getUsername());
            String faction = (String) client.getObjectAnswer();
            combo.getItems().addAll(UserController.getFactionCards(faction));
        }

        combo.setValue("Choose Card");
        combo.setOnAction(event -> {
            String currentSelection = (String) combo.getValue();
            if (!currentSelection.equals("Choose Card") && !currentSelection.equals(previousChoice)) {
                previousChoice = currentSelection;
                try {
                    cardHandler();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
        client.sendRequest("server.controller.UserController",
                "getUnitsNumber", client.getUsername());
        int number = Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", ""));
        progressBar.setProgress(Math.min(1d * number / 22, 1.0));
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    private void showCardChooser() {
        name.setVisible(true);
        typeLabel.setVisible(true);
        type.setVisible(true);
        positionLabel.setVisible(true);
        position.setVisible(true);
        abilityLabel.setVisible(true);
        ability.setVisible(true);
        numberLabel.setVisible(true);
        number.setVisible(true);
        remainingLabel.setVisible(true);
        remaining.setVisible(true);
        powerLabel.setVisible(true);
        power.setVisible(true);
        add.setVisible(true);
    }

    public void cardHandler() {
        showCardChooser();

        client.sendRequest("server.controller.UserController",
                "getQuantity", previousChoice, client.getUsername());
        int quantity = Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", ""));
        ArrayList<String> fields = UserController.getCardFields(previousChoice, quantity);
        name.setText(fields.get(0));
        type.setText(fields.get(1));
        position.setText(fields.get(2));
        ability.setText(fields.get(3));
        number.setText(fields.get(4));
        remaining.setText(fields.get(5));
        power.setText(fields.get(6));

        String cardName = fields.get(0).replaceAll("[ :]", "").toLowerCase() + ".jpg";
        Image image = new Image(Objects.requireNonNull(Objects.requireNonNull
                (getClass().getResource("/Cards/Menu/" + cardName)).toExternalForm()));
        picture.setImage(image);

        image = new Image(Objects.requireNonNull(Objects.requireNonNull
                (getClass().getResource("/Images/frame.jpg")).toExternalForm()));
        frame.setImage(image);
    }

    public void addCard() {
        String cardName = (String) combo.getValue();
        if (Integer.parseInt(remaining.getText()) <= 0) {
            Client.alert(Alert.AlertType.ERROR, "Invalid Number",
                    "You can't choose any card of this type anymore!"
                    , "Please try again.");
            return;
        }

        client.sendRequest("server.controller.UserController",
                "getSpecialsNumber", client.getUsername());
        int specialNumbers = Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", ""));
        if (type.getText().equals("Special Card") &&
                specialNumbers >= 10) {
            Client.alert(Alert.AlertType.ERROR, "Invalid Addition",
                    "You can't add more than 10 Special Cards to your deck!"
                    , "");
            return;
        }

        Client.alert(Alert.AlertType.INFORMATION, "Addition Successful",
                "Card " + cardName + " added to deck successfully!", "");

        client.sendRequest("server.controller.UserController",
                "addToDeck", client.getUsername(), cardName);
        client.getObjectAnswer();
        remaining.setText(String.valueOf(Integer.parseInt(remaining.getText()) - 1));



        if (UserController.isUnitCard(cardName)) {
            client.sendRequest("server.controller.UserController",
                    "getUnitsNumber", client.getUsername());
            int number = Integer.parseInt(((String) client.getObjectAnswer()).replaceAll("\"", ""));
            progressBar.setProgress(Math.min(1d * number / 22, 1.0));
        }
    }

    public void back() throws Exception {
        client.setFirstEnter(false);
        Client.setRunningClient(client);
        client.getPreGameMenu().start(client.getStage());
    }
}