package message;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Message {
    boolean isReply = false;

    private final String content;
    private final String senderName;
    private final String sentTime;
    private String repliedContent = "";
    private String repliedSender = "";
    private String repliedTime = "";

    public Message(String content, String senderName, String sentTime) {
        this.sentTime = sentTime;
        this.content = content;
        this.senderName = senderName;
    }

    public Message(String repliedContent, String repliedSender, String repliedTime,
                   String content, String senderName, String sentTime) {
        this.repliedContent = repliedContent;
        this.repliedSender = repliedSender;
        this.repliedTime = repliedTime;
        this.content = content;
        this.senderName = senderName;
        this.sentTime = sentTime;
    }

    public String getContent() {
        return content;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSentTime() {
        return sentTime;
    }

    public boolean isReply() {
        return isReply;
    }

    public void setReply(boolean reply) {
        isReply = reply;
    }

    public VBox toVBox() {
        Label content = makeLabel(getContent(), 25, "#1f0e07");
        Label detail = makeLabel(senderName + "  " + sentTime, 12, "#000000");

        HBox detailHBox = new HBox(3, detail);
        HBox hBox = new HBox(7, content);

        HBox buttonsHBox = getHBox();

        if (!repliedContent.isEmpty()) {
            Label repliedText = makeLabel(repliedContent, 18, "#000000");
            Label repliedDetail = makeLabel(repliedSender + "  " + repliedTime, 10, "#000000");
            HBox replied = new HBox(repliedText, repliedDetail);
            replied.setStyle("-fx-background-color: #E6E6FA;");
            return new VBox(replied, hBox, detailHBox, buttonsHBox);
        }
        return new VBox(hBox, detailHBox, buttonsHBox);
    }

    private HBox getHBox() {
        Button replyButton = new Button("Reply");
        replyButton.setFont(Font.font("Segoe UI Emoji", 16));
        replyButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        replyButton.setUserData(this);
        replyButton.setOnMouseClicked(event -> isReply = true);

        Button emojiButton1 = new Button("\u263A"); // Smiling face emoji
        emojiButton1.setFont(Font.font("Segoe UI Emoji", 16));
        emojiButton1.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        emojiButton1.setUserData(this);
        emojiButton1.setOnMouseClicked(event -> {
            emojiButton1.setScaleX(1.5);
            emojiButton1.setScaleY(1.5);
            emojiButton1.setTextFill(Color.PURPLE);
        });

        Button emojiButton2 = new Button("\u2639"); // Pensive face emoji
        emojiButton2.setFont(Font.font("Segoe UI Emoji", 16));
        emojiButton2.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        emojiButton2.setUserData(this);
        emojiButton2.setOnMouseClicked(event -> {
            emojiButton2.setScaleX(1.5);
            emojiButton2.setScaleY(1.5);
            emojiButton2.setTextFill(Color.BLUE);
        });

        Button emojiButton3 = new Button("\u2620"); // Angry face emoji
        emojiButton3.setFont(Font.font("Segoe UI Emoji", 16));
        emojiButton3.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        emojiButton3.setUserData(this);
        emojiButton3.setOnMouseClicked(event -> {
            emojiButton3.setScaleX(1.5);
            emojiButton3.setScaleY(1.5);
            emojiButton3.setTextFill(Color.RED);
        });

        return new HBox(3, replyButton, emojiButton1, emojiButton2, emojiButton3);
    }

    private Label makeLabel(String text, int number, String color) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setTextFill(Color.BLACK);
        label.setStyle("-fx-font-size: " + number + "; -fx-text-fill: " + color + ";");
        return label;
    }
}