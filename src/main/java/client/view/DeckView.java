package client.view;

import client.Client;
import client.controller.UserController;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DeckView extends Application {
    @FXML
    ImageView card1;
    @FXML
    Label label1;
    @FXML
    ImageView card2;
    @FXML
    Label label2;
    @FXML
    ImageView card3;
    @FXML
    Label label3;
    @FXML
    ImageView card4;
    @FXML
    Label label4;
    @FXML
    ImageView card5;
    @FXML
    Label label5;
    @FXML
    ImageView card6;
    @FXML
    Label label6;
    @FXML
    ImageView card7;
    @FXML
    Label label7;
    @FXML
    ImageView card8;
    @FXML
    Label label8;
    @FXML
    ImageView card9;
    @FXML
    Label label9;
    @FXML
    ImageView card10;
    @FXML
    Label label10;
    @FXML
    ImageView card11;
    @FXML
    Label label11;
    @FXML
    ImageView card12;
    @FXML
    Label label12;
    @FXML
    ImageView card13;
    @FXML
    Label label13;
    @FXML
    ImageView card14;
    @FXML
    Label label14;
    @FXML
    ImageView card15;
    @FXML
    Label label15;
    @FXML
    ImageView card16;
    @FXML
    Label label16;
    @FXML
    ImageView card17;
    @FXML
    Label label17;
    @FXML
    ImageView card18;
    @FXML
    Label label18;
    @FXML
    ImageView card19;
    @FXML
    Label label19;
    @FXML
    ImageView card20;
    @FXML
    Label label20;
    @FXML
    ImageView card21;
    @FXML
    Label label21;
    @FXML
    ImageView card22;
    @FXML
    Label label22;
    @FXML
    ImageView card23;
    @FXML
    Label label23;
    @FXML
    ImageView card24;
    @FXML
    Label label24;
    @FXML
    ImageView card25;
    @FXML
    Label label25;
    @FXML
    ImageView card26;
    @FXML
    Label label26;
    @FXML
    ImageView card27;
    @FXML
    Label label27;
    @FXML
    ImageView card28;
    @FXML
    Label label28;
    @FXML
    ImageView card29;
    @FXML
    Label label29;
    @FXML
    ImageView card30;
    @FXML
    Label label30;
    @FXML
    ImageView card31;
    @FXML
    Label label31;
    @FXML
    ImageView card32;
    @FXML
    Label label32;
    @FXML
    ImageView card33;
    @FXML
    Label label33;
    @FXML
    ImageView card34;
    @FXML
    Label label34;
    @FXML
    ImageView card35;
    @FXML
    Label label35;
    @FXML
    ImageView card36;
    @FXML
    Label label36;
    @FXML
    ImageView card37;
    @FXML
    Label label37;
    @FXML
    ImageView card38;
    @FXML
    Label label38;
    @FXML
    ImageView card39;
    @FXML
    Label label39;
    @FXML
    ImageView card40;
    @FXML
    Label label40;
    @FXML
    ImageView card41;
    @FXML
    Label label41;
    @FXML
    ImageView card42;
    @FXML
    Label label42;
    @FXML
    ImageView card43;
    @FXML
    Label label43;
    @FXML
    ImageView card44;
    @FXML
    Label label44;
    @FXML
    ImageView card45;
    @FXML
    Label label45;

    @FXML
    CheckBox check1;
    @FXML
    CheckBox check2;
    @FXML
    CheckBox check3;
    @FXML
    CheckBox check4;
    @FXML
    CheckBox check5;
    @FXML
    CheckBox check6;
    @FXML
    CheckBox check7;
    @FXML
    CheckBox check8;
    @FXML
    CheckBox check9;
    @FXML
    CheckBox check10;
    @FXML
    CheckBox check11;
    @FXML
    CheckBox check12;
    @FXML
    CheckBox check13;
    @FXML
    CheckBox check14;
    @FXML
    CheckBox check15;
    @FXML
    CheckBox check16;
    @FXML
    CheckBox check17;
    @FXML
    CheckBox check18;
    @FXML
    CheckBox check19;
    @FXML
    CheckBox check20;
    @FXML
    CheckBox check21;
    @FXML
    CheckBox check22;
    @FXML
    CheckBox check23;
    @FXML
    CheckBox check24;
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
    CheckBox check37;
    @FXML
    CheckBox check38;
    @FXML
    CheckBox check39;
    @FXML
    CheckBox check40;
    @FXML
    CheckBox check41;
    @FXML
    CheckBox check42;
    @FXML
    CheckBox check43;
    @FXML
    CheckBox check44;
    @FXML
    CheckBox check45;
    @FXML
    Button delete;
    @FXML
    Pane pane;
    @FXML
    ScrollPane scroll;
    @FXML
    HBox HBox;
    @FXML
    VBox VBox1;
    @FXML
    VBox VBox2;
    @FXML
    VBox VBox3;
    @FXML
    VBox VBox4;
    private Client client;

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/Deck.fxml"));
        pane = fxmlLoader.load();
        DeckView controller = fxmlLoader.getController();
        controller.setMenu();
        pane.setStyle("-fx-background-color: #1f0e07;");
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Deck Menu");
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

    public void setMenu() throws Exception {
        client.sendRequest("server.controller.UserController",
                "getDeck", client.getUsername());
        ArrayList<String> deck = client.getArrayListAnswer();

        for (int i = 1; i <= deck.size(); i++) {
            Field image = DeckView.class.getDeclaredField("card" + i);
            Field name = DeckView.class.getDeclaredField("label" + i);

            image.setAccessible(true);
            name.setAccessible(true);

            Label label = (Label) name.get(this);
            label.setText(getLabelName(deck.get(i - 1)));

            ImageView imageView = (ImageView) image.get(this);
            String cardName = deck.get(i - 1).replaceAll
                    ("[ :]", "").toLowerCase() + ".jpg";
            Image cardImage = new Image(Objects.requireNonNull(Objects.requireNonNull
                            (RegisterView.class.getResource("/Cards/Menu/" + cardName))
                    .toExternalForm()));
            imageView.setImage(cardImage);
            image.setAccessible(false);
            name.setAccessible(false);
        }

        for (int i = deck.size() + 1; i <= 45; i++) {
            Field check = DeckView.class.getDeclaredField("check" + i);
            check.setAccessible(false);
            CheckBox checkBox = (CheckBox) check.get(this);
            checkBox.setVisible(false);
            check.setAccessible(false);
        }

        scroll.setStyle("-fx-background-color: #1f0e07");
        HBox.setStyle("-fx-background-color: #1f0e07");
    }

    private String getLabelName(String input) {
        String[] words = input.split(" ");
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (currentLine.length() + word.length() + 1 > 13) {
                lines.add(currentLine.toString().trim());
                currentLine = new StringBuilder();
            }
            if (currentLine.length() > 0)
                currentLine.append(" ");
            currentLine.append(word);
        }

        if (currentLine.length() > 0)
            lines.add(currentLine.toString().trim());

        StringBuilder formattedName = new StringBuilder();
        for (String line : lines) {
            formattedName.append(" ").append(line).append("\n");
        }

        return formattedName.toString();
    }

    public void deleteCards() throws Exception {
        ArrayList<String> toRemove = new ArrayList<>();
        for (int i = 1; i <= 45; i++) {
            Field check = DeckView.class.getDeclaredField("check" + i);
            check.setAccessible(true);
            CheckBox checkBox = (CheckBox) check.get(this);
            if (checkBox.isSelected()) {
                Label label = (Label) this.getClass().getDeclaredField("label" + i).get(this);
                toRemove.add(label.getText().trim().replaceAll("\n", ""));
            }
            check.setAccessible(false);
        }

        client.sendRequest("server.controller.UserController",
                "removeFromDeck", toRemove, client.getUsername());
        client.getObjectAnswer();

        Client.alert(Alert.AlertType.INFORMATION, "Deleting Successful",
                "Selected cards are deleted from deck successfully!", "");
        client.setFirstEnter(false);
        back();
    }

    public void back() throws Exception {
        client.setFirstEnter(false);
        Client.setRunningClient(client);
        client.getPreGameMenu().start(client.getStage());
    }

    public void saveDeck(MouseEvent mouseEvent) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Save Deck");
        dialog.setHeaderText("Enter your deck name:");
        dialog.setContentText("");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String deckName = result.get();
            boolean choose = ((Button) (mouseEvent.getSource())).getText().equals("Save Deck");
            String path;
            if (choose)
                path = "src/main/resources/Players/" + client.getUsername() + "/decks";
            else {
                path = getDirectory();
                if (path == null)
                    return;
            }

            if (UserController.canSaveDeck(path, deckName)) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Save Deck");
                alert.setHeaderText("File already exists!");
                alert.setContentText("Do you want to overwrite?");
                alert.showAndWait();
                if (alert.getResult().getButtonData().isCancelButton())
                    return;
            }

            client.sendRequest("server.controller.UserController",
                    "saveDeck", path, deckName, client.getUsername());
            client.getObjectAnswer();

            Client.alert(Alert.AlertType.INFORMATION, "Save Deck",
                    "Deck saved successfully!", "");
        } else {
            Client.alert(Alert.AlertType.ERROR, "Save Deck",
                    "Failed to save deck!", "");
            pane.requestFocus();
        }
    }

    public void loadDeck() throws Exception {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Load Deck");
        dialog.setHeaderText("Enter your deck name:");
        dialog.setContentText("");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String deckName = result.get();
            String path = "src/main/resources/Players/" + client.getUsername()
                    + "/decks/" + deckName + ".json";

            if (UserController.deckNotExists(path)) {
                Client.alert(Alert.AlertType.ERROR, "Load Deck", "Invalid deck name!",
                        "Please try again.");
                pane.requestFocus();
                return;
            }
            client.sendRequest("server.controller.UserController",
                    "successfulLoading", "src/main/resources/Players/"
                            + client.getUsername() + "/decks/" + deckName + ".json",
                    client.getUsername());

            if ((Boolean) client.getObjectAnswer()) {
                Client.alert(Alert.AlertType.CONFIRMATION, "Load Deck",
                        "Deck loaded successfully!", "");
                setMenu();
            } else
                Client.alert(Alert.AlertType.ERROR, "Load Deck", "Invalid deck elements!",
                        "Please try again.");
        } else
            Client.alert(Alert.AlertType.ERROR, "Load Deck",
                    "Failed to load deck!", "");

        pane.requestFocus();
    }

    public void chooseDeck() throws Exception {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Deck");
        chooser.setInitialDirectory(new File(System.getProperty("user.home")));
        chooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter
                ("Json", "*.json"));

        File selected = chooser.showOpenDialog(client.getStage());

        if (selected != null) {
            client.sendRequest("server.controller.UserController",
                    "successfulLoading", selected.getPath(), client.getUsername());

            if ((Boolean) client.getObjectAnswer()) {
                Client.alert(Alert.AlertType.CONFIRMATION, "Load Deck",
                        "Deck loaded successfully!", "");
                setMenu();
            } else
                Client.alert(Alert.AlertType.ERROR, "Load Deck", "Invalid deck elements!",
                        "Please try again.");
        }
    }

    private String getDirectory() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Choose Directory");
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        File selected = directoryChooser.showDialog(client.getStage());

        if (selected != null) {
            try {
                Path path = selected.toPath();
                Files.createDirectories(path);
                return path.toString();
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        } else {
            Client.alert(Alert.AlertType.ERROR, "Save Deck", "No directory selected!",
                    "Please select a directory to save the deck.");
            return null;
        }
    }
}