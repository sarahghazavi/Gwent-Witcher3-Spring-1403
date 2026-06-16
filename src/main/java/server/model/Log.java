package server.model;

public enum Log {
    ADD("add "),
    REMOVE("remove "),
    CLEAR_WEATHER("clear weather"),
    MARDROEME("mardroeme "),
    ANIMATION("animation "),
    CHANGE_TURN("change turn"),
    LOSE_LIFE("lose life "),
    SET_SCORE("set score "),
    ELIMINATE_OPPONENT_LEADER("eliminate opponent leader "),
    PASS("pass "),
    LEADER_ACTION("leader action "),
    LEADER_ACTION_RESET("reset leader action "),
    END_ROUND("end round "),
    TRANSFORM("transform "),
    MESSAGE("message "),
    REPLY_MESSAGE("reply message "),
    LEADER_CAN_PLAY("leader can play: "),
    END_GAME("end game "),
    /* cheat code logs */
    RESET_LIFE("reset life "),
    APPEND_NEW_CARD("append ");

    Log(String value) {
        this.value = value;
    }

    final String value;

    public String getValue() {
        return value;
    }
}