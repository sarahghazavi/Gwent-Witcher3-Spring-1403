package server.model;

import message.Message;

import java.util.ArrayList;

public class Chat {
    protected transient final ArrayList<Message> messages = new ArrayList<>();

    public ArrayList<Message> getMessages() {
        return messages;
    }
}