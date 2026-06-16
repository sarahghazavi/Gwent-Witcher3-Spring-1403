package client.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserController {
    public static String getRandomPassword() {
        final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
        final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        final String DIGITS = "0123456789";
        final String SPECIAL_CHARS = "@#$^&%";
        final String ALL_ALLOWED = LOWERCASE + UPPERCASE + DIGITS + SPECIAL_CHARS;
        final SecureRandom RANDOM = new SecureRandom();

        StringBuilder password = new StringBuilder(10);

        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        password.append(SPECIAL_CHARS.charAt(RANDOM.nextInt(SPECIAL_CHARS.length())));

        for (int i = 4; i < 10; i++)
            password.append(ALL_ALLOWED.charAt(RANDOM.nextInt(ALL_ALLOWED.length())));

        List<Character> passwordChars = new ArrayList<>();
        for (char c : password.toString().toCharArray())
            passwordChars.add(c);
        Collections.shuffle(passwordChars);

        StringBuilder shuffledPassword = new StringBuilder();
        for (char c : passwordChars)
            shuffledPassword.append(c);

        return shuffledPassword.toString();
    }

    public static int isPasswordWeak(String password) {
        Pattern digitPattern = Pattern.compile("\\d");
        Pattern uppercasePattern = Pattern.compile("[A-Z]");
        Pattern specialCharPattern = Pattern.compile("[@#$^&%]");

        Matcher digitMatcher = digitPattern.matcher(password);
        Matcher uppercaseMatcher = uppercasePattern.matcher(password);
        Matcher specialCharMatcher = specialCharPattern.matcher(password);

        if (password.length() < 8) return 1;
        if (!digitMatcher.find()) return 2;
        if (!uppercaseMatcher.find()) return 3;
        if (!specialCharMatcher.find()) return 4;
        return 0;
    }

    public static boolean isUsernameInvalid(String username) {
        Pattern pattern = Pattern.compile("[A-Za-z\\d-]+");
        Matcher matcher = pattern.matcher(username);
        return !matcher.matches();
    }

    public static boolean isEmailInvalid(String email) {
        Pattern pattern = Pattern.compile("[A-Za-z\\d]+@[a-z]+.com");
        Matcher matcher = pattern.matcher(email);
        return !matcher.matches();
    }

    public static boolean isPasswordInvalid(String password) {
        Pattern pattern = Pattern.compile("[A-Za-z\\d@#$^&%]+");
        Matcher matcher = pattern.matcher(password);
        return !matcher.matches();
    }

    public static ArrayList<String> getFactionCards(String faction) {
        ArrayList<String> cards = new ArrayList<>();
        String path = "src/main/resources/Cards/details.json";
        File jsonFile = new File(path);
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode rootNode = mapper.readTree(jsonFile);
            rootNode.fields().forEachRemaining(entry -> {
                JsonNode itemNode = entry.getValue();
                if (faction.equals(itemNode.get("faction").asText()))
                    cards.add(entry.getKey());
            });
        } catch (IOException e) {
            System.out.println("UserController : getFactionCards");
        }
        return cards;
    }

    public static boolean isUnitCard(String cardName) {
        return !cardName.equals("Biting Frost") && !cardName.equals("Impenetrable Fog") &&
                !cardName.equals("Torrential Rain") && !cardName.equals("Skellige Storm") &&
                !cardName.equals("Decoy") && !cardName.equals("Clear Weather") &&
                !cardName.equals("Mardroeme") && !cardName.equals("Scorch") &&
                !cardName.equals("Commander's Horn");
    }

    public static ArrayList<String> getCardFields(String cardName, int quantity) {
        ArrayList<String> fields = new ArrayList<>();
        String path = "src/main/resources/Cards/details.json";
        File jsonFile = new File(path);
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode rootNode = mapper.readTree(jsonFile);
            JsonNode card = rootNode.get(cardName);
            fields.add(cardName);
            fields.add(isUnitCard(cardName) ? "Unit Card" : "Special Card");
            fields.add(card.get("position").asText()); // position in game-board
            fields.add(card.get("ability").asText()); // class name
            fields.add(card.get("number").asText());
            fields.add(String.valueOf(card.get("number").asInt() - quantity));
            fields.add(card.get("power").asText());
        } catch (IOException e) {
            System.out.println("UserController : getCardFields");
        }
        return fields;
    }

    public static boolean canSaveDeck(String path, String deckName) {
        return Files.exists(Paths.get(path + "/" + deckName + ".json"));
    }

    public static boolean deckNotExists(String path) {
        return !new File(path).exists();
    }

    public static ArrayList<String> getFactionLeaders(String faction) {
        ArrayList<String> leaders = new ArrayList<>();
        File file = new File("src/main/resources/Cards/Leaders.json");

        JsonObject object;

        try (FileReader reader = new FileReader(file)) {
            object = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray array = object.getAsJsonArray(faction);
            for (int i = 0; i < array.size(); i++)
                leaders.add(array.get(i).getAsString());
        } catch (IOException e) {
            System.out.println("UserController : getFactionLeaders");
            return null;
        }
        return leaders;
    }
}