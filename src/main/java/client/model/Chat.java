package client.model;

import client.Client;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import message.Message;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Chat {
    private VBox vBox = new VBox();
    private final ArrayList<Message> messages = new ArrayList<>();

    public ArrayList<Message> getMessages() {
        return messages;
    }

    public static String getTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public VBox getVBox() {
        return vBox;
    }

    public void updateChat(Message... messages) {
        for (Message message : messages) {
            vBox.getChildren().add(message.toVBox());
            Client.getRunningClient().getChat().getMessages().add(message);
        }
    }

    public void setVBox(VBox vBox) {
        this.vBox = vBox;
        vBox.setAlignment(Pos.CENTER);
    }
}