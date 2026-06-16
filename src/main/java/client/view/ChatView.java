package client.view;

import client.Client;
import client.model.Chat;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import message.Message;

public class ChatView extends Application {
    @FXML
    VBox chatVBox;
    @FXML
    Pane pane;
    @FXML
    TextField sendField;
    @FXML
    ScrollPane chatScroll;

    private Client client;

    public Pane getPane() {
        return pane;
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/FXML/ChatView.fxml"));
        pane = fxmlLoader.load();
        pane.setBackground(new Background(Client.getMenuBackground(pane)));

        Stage chatStage = new Stage();
        Scene scene = new Scene(pane);
        pane.setStyle("-fx-background-color: #1f0e07;");
        chatStage.setTitle("Chat");
        chatStage.setResizable(false);
        chatStage.centerOnScreen();
        chatStage.setScene(scene);
        pane.requestFocus();
        chatStage.show();
    }

    @Override
    public void stop() {
        client.getChat().setVBox(chatVBox);
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        if (chatVBox != null)
            chatVBox = client.getChat().getVBox();
        else {
            chatVBox = new VBox();
            client.getChat().setVBox(chatVBox);
        }
        chatVBox.setPrefWidth(chatScroll.getPrefWidth() - 30);
        chatVBox.setSpacing(10);
        chatScroll.setContent(chatVBox);

        pane.setOnKeyPressed(keyEvent -> {
            if(keyEvent.getCode().equals(KeyCode.ENTER))
                send();
        });
    }

    public void send() {
        for (Message message : client.getChat().getMessages())
            if (message.isReply()) {
                handleReply(message);
                message.setReply(false);
                return;
            }

        Message message = new Message(sendField.getText(), client.getUsername(), Chat.getTime());
        client.sendRequest("server.controller.ChatController",
                "getUserMessage", message.getContent(),
                client.getUsername(), Chat.getTime(), client.getUsername());
        for (Message message1 : client.getChatAnswer())
            client.getChat().updateChat(message1);
        chatVBox.getChildren().clear();
        for (Message newMessage : client.getChat().getMessages())
            chatVBox.getChildren().add(newMessage.toVBox());
        sendField.setText("");
        sendField.requestFocus();
    }

    public void handleReply(Message replied) {
        client.sendRequest("server.controller.ChatController",
                "handleReplyMessage", replied.getContent(),
                replied.getSenderName(), replied.getSentTime(),
                sendField.getText(), client.getUsername(), Chat.getTime());
        for (Message message : client.getReplyChatAnswer())
            client.getChat().updateChat(message);
    }
}