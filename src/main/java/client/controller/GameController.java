package client.controller;

import client.model.DropArea;
import client.view.GameView;
import client.view.RegisterView;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import client.model.Card;

import java.util.ArrayList;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GameController {
    public static String ADD = ".*add (?<position>\\S+) (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+)";
    public static String ADD_TO_BOARD = ".*add board (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+) (?<index>\\d+)";
    public static String REMOVE = ".*remove (?<position>\\S+) (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+)";
    public static String MARDROEME = ".*mardroeme (?<playerName>\\S+) (?<index>\\d+)";
    public static String ANIMATION = ".*animation (?<id>\\d+)";
    public static String SET_SCORE = ".*set score (?<playerName>\\S+) (?<playerClose>\\d+) (?<playerRanged>\\d+) " +
            "(?<playerSiege>\\d+) (?<enemyName>\\S+) (?<enemyClose>\\d+) (?<enemyRanged>\\d+) (?<enemySiege>\\d+)";
    public static String MESSAGE = ".*message (?<content>.*) (?<senderName>.*) (?<time>.*)";
    public static String REPLY_MESSAGE = ".*reply message (?<replyContent>.*) (?<replySender>.*) (?<replyTime>.*) " +
            "(?<content>.*) (?<senderName>.*) (?<time>.*)";
    public static String ELIMINATE_LEADER = ".*eliminate opponent leader (?<enemyName>\\S+)";
    public static String PASS_ROUND = ".*pass (?<playerName>\\S+)";
    public static String TRANSFORM = ".*transform (?<oldID>\\d+) (?<newCard>.+) (?<newID>\\d+)";
    public static String LOSE_LIFE = ".*lose life (?<playerName>\\S+)";
    public static String LEADER_CAN_PLAY = ".*leader can play: (?<value>.+) (?<username>.+)";
    public static String ACTION_LEADER = ".*leader action (?<playerName>\\S+)";
    public static String RESET_LEADER_ACTION = ".*reset leader action (?<playerName>\\S+)";
    public static String END_ROUND = "end round (?<roundNumber>[1|2|3])";

    /* cheat code REGEX */
    public static String RESET_LIFE = "reset life (?<playerName>\\S+)";
    public static String APPEND_NEW_CARD = ".*append deck (?<cardName>.+) (?<playerName>\\S+) (?<id>\\d+)";

    public static Matcher getMatched(String input, String regex) {
        return Pattern.compile(regex).matcher(input);
    }

    public static ImageView getImageView(String address, int height, int width, int x, int y) {
        ImageView imageView = new ImageView(new Image(Objects.requireNonNull
                (RegisterView.class.getResource(address)).toExternalForm()));
        imageView.setFitHeight(height);
        imageView.setFitWidth(width);
        imageView.setX(x);
        imageView.setY(y);
        return imageView;
    }

    public static Label getLabel(String text, int x, int y, String style) {
        Label label = new Label(text);
        label.setLayoutX(x);
        label.setLayoutY(y);
        if (style != null)
            label.setStyle(style);
        return label;
    }

    public static ArrayList<DropArea> getPosition(Card card, boolean isEnemy) {
        ArrayList<DropArea> dropAreas = new ArrayList<>();

        if (card.getAbility().equals("Spy") && card.getName().equals("Thaler")) {
            if (!isEnemy)
                dropAreas.add(GameView.siegePlaceEnemy);
            else
                dropAreas.add(GameView.siegePlacePlayer);
        } else if (card.getAbility().equals("Spy")) {
            if (!isEnemy)
                dropAreas.add(GameView.closeCombatPlaceEnemy);
            else
                dropAreas.add(GameView.closeCombatPlacePlayer);
        } else
            switch (card.getPosition()) {
                case "Close Combat Unit":
                    if (!isEnemy)
                        dropAreas.add(GameView.closeCombatPlacePlayer);
                    else
                        dropAreas.add(GameView.closeCombatPlaceEnemy);
                    break;
                case "Ranged Unit":
                    if (!isEnemy)
                        dropAreas.add(GameView.rangedPlacePlayer);
                    else
                        dropAreas.add(GameView.rangedPlaceEnemy);
                    break;
                case "Siege Unit":
                    if (!isEnemy)
                        dropAreas.add(GameView.siegePlacePlayer);
                    else
                        dropAreas.add(GameView.siegePlaceEnemy);
                    break;
                case "Agile Unit":
                    if (!isEnemy) {
                        dropAreas.add(GameView.rangedPlacePlayer);
                        dropAreas.add(GameView.closeCombatPlacePlayer);
                    } else {
                        dropAreas.add(GameView.rangedPlaceEnemy);
                        dropAreas.add(GameView.closeCombatPlaceEnemy);
                    }
                    break;
                case "Commander's Horn":
                    if (!isEnemy) {
                        dropAreas.add(GameView.rangedCornerPlayer);
                        dropAreas.add(GameView.siegeCornerPlayer);
                        dropAreas.add(GameView.closeCornerPlayer);
                    } else {
                        dropAreas.add(GameView.rangedCornerEnemy);
                        dropAreas.add(GameView.siegeCornerEnemy);
                        dropAreas.add(GameView.closeCornerEnemy);
                    }
                    break;
                case "Weather":
                    dropAreas.add(GameView.weatherPlace);
                    break;
                default:
                    if (!isEnemy) {
                        dropAreas.add(GameView.closeCombatPlacePlayer);
                        dropAreas.add(GameView.rangedPlacePlayer);
                        dropAreas.add(GameView.siegePlacePlayer);
                    } else {
                        dropAreas.add(GameView.closeCombatPlaceEnemy);
                        dropAreas.add(GameView.rangedPlaceEnemy);
                        dropAreas.add(GameView.siegePlaceEnemy);
                    }
                    break;
            }
        return dropAreas;
    }

    public static Rectangle getHighlightArea(String position, boolean isEnemy) {
        switch (position) {
            case "Close Combat Unit": {
                if (!isEnemy)
                    return new Rectangle(365, 251, 428, 70);
                return new Rectangle(365, 163, 428, 70);
            }
            case "Ranged Unit": {
                if (!isEnemy)
                    return new Rectangle(365, 330, 428, 70);
                return new Rectangle(365, 85, 428, 70);
            }
            case "Siege Unit": {
                if (!isEnemy)
                    return new Rectangle(365, 410, 428, 70);
                return new Rectangle(365, 4, 428, 70);
            }
            case "Agile Unit": {
                if (!isEnemy)
                    return new Rectangle(365, 251, 428, 147);
                return new Rectangle(365, 87, 428, 150);
            }
            case "Commander's Horn": {
                if (!isEnemy)
                    return new Rectangle(295, 253, 70, 228);
                return new Rectangle(295, 10, 70, 228);
            }
            case "Weather": {
                return new Rectangle(70, 261, 147, 80);
            }
            default: {
                if (!isEnemy)
                    return new Rectangle(365, 249, 428, 235);
                return new Rectangle(365, 3, 428, 236);
            }
        }
    }
}