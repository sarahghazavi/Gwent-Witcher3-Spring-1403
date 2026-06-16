package client.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum GameOrders {
    GAME("Game (?<gameID>\\d+) - (?<access>public|private)"),
    PLAYERS("(?<playerDown>\\S+) vs (?<playerUp>\\S+)"),
    ADD("add board (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+) (?<index>\\d+)"),
    REMOVE("remove board (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+)"),
    MARDROEME("mardroeme (?<playerName>\\S+) (?<index>\\d+)"),
    ANIMATION("animation (?<id>\\d+)"),
    CLEAR_WEATHER("clear weather"),
    SET_SCORE("set score (?<playerName>\\S+) (?<playerClose>\\d+) (?<playerRanged>\\d+) " +
            "(?<playerSiege>\\d+) (?<enemyName>\\S+) (?<enemyClose>\\d+) " +
            "(?<enemyRanged>\\d+) (?<enemySiege>\\d+)"),
    ELIMINATE_LEADER("eliminate opponent leader (?<enemyName>\\S+)"),
    CHANGE_TURN("change turn"),
    END_GAME("end game (?<winner>\\S+) (?<loser>\\S+)(?<tie> tie)?"),
    LOSE_LIFE(".*lose life (?<playerName>\\S+)"),
    RESET_LIFE("reset life (?<playerName>\\S+)"),
    MESSAGE (".*message (?<content>.*) (?<senderName>.*) (?<time>.*)"),
    REPLY_MESSAGE (".*reply message (?<replyContent>.*) (?<replySender>.*) (?<replyTime>.*) " +
            "(?<content>.*) (?<senderName>.*) (?<time>.*)");

    private final String regex;

    GameOrders(String regex) {
        this.regex = regex;
    }

    public Matcher getMatcher(String input) {
        return Pattern.compile(regex).matcher(input);
    }

    public boolean matches(String input) {
        return Pattern.compile(regex).matcher(input).matches();
    }
}
