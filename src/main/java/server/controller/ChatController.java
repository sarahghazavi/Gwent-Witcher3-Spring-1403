package server.controller;

import message.Message;
import server.GameServer;
import server.model.Chat;
import server.model.Log;
import server.model.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class ChatController {
    public static HashMap<String, Chat> chats = new HashMap<>();

    public ArrayList<Message> getUserMessage(String content, String senderName,
                                             String sentTime, String username) {
        ArrayList<Message> messages;
        if (chats.containsKey(username)) {
            messages = chats.get(username).getMessages();
            messages.add(new Message(content, senderName, sentTime));
        } else {
            chats.put(username, new Chat());
            messages = new ArrayList<>();
            messages.add(new Message(content, senderName, sentTime));
        }

        String enemyUsername = Objects.requireNonNull(Player.getPlayerByName(username)).getEnemy().getUsername();
        if (chats.containsKey(enemyUsername)) {
            messages = chats.get(enemyUsername).getMessages();
            messages.add(new Message(content, senderName, sentTime));
        } else {
            chats.put(enemyUsername, new Chat());
            messages = new ArrayList<>();
            messages.add(new Message(content, senderName, sentTime));
        }
        GameServer.appendLog(username, "IGNORE " + senderName + " "
                + Log.MESSAGE.getValue() + content + " " + senderName + " " + sentTime);
        return messages;
    }

    public ArrayList<Message> handleReplyMessage(String repliedContent, String repliedSender, String repliedTime,
                                                 String messageContent, String messageSender, String messageTime) {
        ArrayList<Message> messages;
        if (chats.containsKey(messageSender)) {
            messages = chats.get(messageSender).getMessages();
            messages.add(new Message(repliedContent, repliedSender, repliedTime, messageContent, messageSender, messageTime));
        } else
            return new ArrayList<>();

        String enemyUsername = Objects.requireNonNull(Player.getPlayerByName(messageSender)).getEnemy().getUsername();
        if (chats.containsKey(enemyUsername)) {
            messages = chats.get(enemyUsername).getMessages();
            messages.add(new Message(repliedContent, repliedSender, repliedTime, messageContent, messageSender, messageTime));
        }
        GameServer.appendLog(messageSender, "IGNORE " + messageSender
                + Log.REPLY_MESSAGE.getValue() + repliedContent + " " + repliedSender + " "
                + repliedTime + " " + messageContent + " " + messageSender + " " + messageTime);
        return messages;
    }
}