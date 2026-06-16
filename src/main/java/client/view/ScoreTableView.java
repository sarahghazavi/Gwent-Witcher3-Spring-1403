package client.view;

import client.Client;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.util.Callback;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;
import java.util.stream.Collectors;

public class ScoreTableView extends Application {
    @FXML
    private TableView<Map.Entry<String, Integer>> table;
    @FXML
    private TableColumn<Map.Entry<String, Integer>, String> usernameColumn;
    @FXML
    private TableColumn<Map.Entry<String, Integer>, Integer> winsColumn;
    @FXML
    private Pane pane;
    private Client client;
    private Timeline timeline;
    private Timeline refreshTimeline;
    private ArrayList<String> onlinePlayers;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/ScoreTable.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        Scene scene = new Scene(pane);
        primaryStage.setTitle("Score Table");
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
                System.out.println("ScoreTableView : start");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);

        client.sendRequest("server.controller.UserController", "getOnlineUsers");
        onlinePlayers = client.getArrayListAnswer();

        usernameColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getKey()));
        winsColumn.setCellValueFactory(p -> new SimpleIntegerProperty(p.getValue().getValue()).asObject());

        usernameColumn.setCellFactory(new Callback<TableColumn<Map.Entry<String, Integer>, String>,
                TableCell<Map.Entry<String, Integer>, String>>() {
            @Override
            public TableCell<Map.Entry<String, Integer>, String> call(TableColumn<Map.Entry<String, Integer>, String> param) {
                return new TableCell<Map.Entry<String, Integer>, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (item != null && !empty) {
                            setText(item);
                            if (onlinePlayers.contains(item))
                                setStyle("-fx-text-fill: #065906;");
                            else
                                setStyle("-fx-text-fill: #700e0e;");
                        } else {
                            setText(null);
                            setStyle(null);
                        }
                    }
                };
            }
        });

        table.getColumns().forEach(column -> {
            column.setSortable(false);
            column.setResizable(false);
        });
        table.setEditable(false);

        table.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getTarget().toString().contains("TableColumnHeader"))
                event.consume();
        });

        table.setOnMouseClicked(event -> {
            if (table.getSelectionModel().getSelectedItem() != null) {
                pane.requestFocus();
                event.consume();
            }
        });

        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(5),
                event -> populateScoreTable()));
        refreshTimeline.setCycleCount(Animation.INDEFINITE);
        refreshTimeline.play();
    }

    public void resetFocus() {
        if (table != null)
            table.getSelectionModel().clearSelection();
        pane.requestFocus();
    }

    private void populateScoreTable() {
        client.sendRequest("server.controller.UserController", "getOnlineUsers");
        onlinePlayers = client.getArrayListAnswer();
        client.sendRequest("server.controller.UserController", "getScore");
        Map<String, Integer> scores = client.getMapAnswer();

        List<Map.Entry<String, Integer>> sortedScores = scores.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toList());

        ObservableList<Map.Entry<String, Integer>> observableScores = FXCollections.observableArrayList(sortedScores);
        table.setItems(observableScores);
        table.refresh();
    }

    public void goBack() throws Exception {
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
        refreshTimeline.stop();
    }

    public void showGame() throws Exception {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Game Record");
            dialog.setHeaderText("Enter the username to watch their last game: ");
            dialog.setContentText("");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String username = result.get();
                if (!isTop(username)) {
                    Client.alert(Alert.AlertType.ERROR, "Game Record",
                            "This user is not among top 10 users!", "Please try again.");
                    continue;
                }

                client.sendRequest("server.controller.UserController", "getLastGameID"
                        , username);
                Client.gameID = Integer.parseInt
                        (((String) client.getObjectAnswer()).replaceAll("\"", ""));
                refreshTimeline.stop();
                Client.setRunningClient(client);
                client.getLiveStreamMenu().start(client.getStage());
            } else
                pane.requestFocus();
            break;
        }
    }

    private boolean isTop(String username) {
        ObservableList<Map.Entry<String, Integer>> scores = table.getItems();
        List<String> topUsernames = scores.stream()
                .map(Map.Entry::getKey)
                .limit(10)
                .collect(Collectors.toList());
        return topUsernames.contains(username);
    }

    public void resetTimeLine() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), Event -> {
            try {
                client.checkRequest(this.timeline, pane);
            } catch (Exception e) {
                System.out.println("ScoreTableView : resetTimeLine");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}