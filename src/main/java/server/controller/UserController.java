package server.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.*;
import server.GameServer;
import server.model.Cards.Card;
import server.Connection;
import server.model.Player;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Base64;
import java.util.Properties;
import java.util.Random;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class UserController {
    // Gives a data about user from the json file
    public static String getUserField(String username, String field) {
        String path = "src/test/resources/Players/" + username + "/details.json";
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("details.json not found");
            System.out.println("error for " + username + " in field " + field);
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            JsonObject userDetails = JsonParser.parseReader(reader).getAsJsonObject();
            JsonElement detail = userDetails.get(field);
            if (detail != null) {
                if (detail.isJsonPrimitive())
                    return detail.getAsString();
                else if (detail.isJsonArray())
                    return detail.getAsJsonArray().toString();
                else if (detail.isJsonObject())
                    return detail.getAsJsonObject().toString();
                else
                    return detail.toString();
            } else {
                System.out.println("error for " + username + " in field " + field);
                return null;
            }
        } catch (IOException e) {
            System.out.println("UserController : getUserField");
            return null;
        }
    }

    // Sets a data about user in json file
    public static void setField(String username, String field, String value) {
        String path = "src/test/resources/Players/" + username + "/details.json";
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("details.json not found");
            System.out.println("details.json for " + username + " doesn't exist!");
            return;
        }

        JsonObject userDetails;
        try (FileReader reader = new FileReader(file)) {
            userDetails = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            System.out.println("UserController : setField");
            return;
        }

        assert userDetails != null;
        try {
            JsonElement newValue = JsonParser.parseString(value);
            userDetails.add(field, newValue);
        } catch (JsonSyntaxException e) {
            // If value is not a valid JSON, treat it as a plain string
            userDetails.addProperty(field, value);
        }

        Gson gson = new GsonBuilder().create();
        try (FileWriter writer = new FileWriter(path)) {
            writer.write(gson.toJson(userDetails));
        } catch (IOException e) {
            System.out.println("UserController : setField - IOException during write");
            e.printStackTrace();
        }
    }

    public static boolean usernameExists(String username) {
        return Files.exists(Paths.get("src/test/resources/Players/" + username));
    }

    public static String createUsername(String username) {
        StringBuilder builder = new StringBuilder(username);
        Random random = new Random();
        if (!username.contains("-")) builder.append("-");
        while (usernameExists(builder.toString()))
            builder.append(random.nextInt(10));
        return builder.toString();
    }

    public static void makeUser(String username, String password, String email, String nickname) {
        String path = "src/test/resources/Players/" + username;
        File directory = new File(path);

        if (!directory.exists())
            if (!directory.mkdir()) return;

        Gson gson = new GsonBuilder().create();
        JsonObject details = new JsonObject();
        details.addProperty("password", password);
        details.addProperty("email", email);
        details.addProperty("nickname", nickname);
        details.addProperty("question", "");
        details.addProperty("answer", "");
        String faction = getRandomFaction();
        details.addProperty("faction", faction);
        details.addProperty("leader", getRandomLeader(faction));
        details.addProperty("highestScore", 0);
        details.addProperty("games", 0);
        details.addProperty("wins", 0);
        details.addProperty("lost", 0);
        details.addProperty("equals", 0);
        details.addProperty("token", "");
        details.addProperty("isVerified", false);

        details.add("friends", gson.toJsonTree(new ArrayList<String>()));
        details.add("fromMeRequests", gson.toJsonTree(new ArrayList<String>()));
        details.add("toMeRequests", gson.toJsonTree(new ArrayList<String>()));
        details.add("deniedRequests", gson.toJsonTree(new ArrayList<String>()));

        String userJson = gson.toJson(details);
        try (FileWriter writer = new FileWriter(path + "/details.json")) {
            writer.write(userJson);
        } catch (IOException e) {
            System.out.println("UserController : makeUser");
        }

        path = "src/test/resources/Players/" + username + "/decks";
        try {
            Files.createDirectories(Paths.get(path));
        } catch (Exception e) {
            System.out.println("UserController : makeUser");
        }
    }

    public static void removeUser(String username) {
        Path directory = Paths.get("src/test/resources/Players/" + username);
        try {
            Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    System.out.println("Removing user failed");
                }
            });
        } catch (Exception e) {
            System.out.println("UserController : removeUser");
        }
    }

    public static void setUsername(String oldName, String newName) {
        Path oldPath = Paths.get("src/test/resources/Players/" + oldName);
        Path newPath = Paths.get("src/test/resources/Players/" + newName);
        try {
            Files.move(oldPath, newPath);
        } catch (Exception e) {
            System.out.println("UserController : setUsername");
        }

        if (getStayUser() != null)
            setStayLogin(newName, true);
    }

    private static String getRandomFaction() {
        String[] factions = {"Monsters", "Empire Nilfgaardian", "Realms Northern",
                "Scoia'tael", "Skellige"};
        return factions[ThreadLocalRandom.current().nextInt(0, 5)];
    }

    public static String getRandomLeader(String faction) {
        File file = new File("src/test/resources/Cards/Leaders.json");

        JsonObject object;
        try (FileReader reader = new FileReader(file)) {
            object = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray array = object.getAsJsonArray(faction);
            int random = new Random().nextInt(array.size());
            return array.get(random).getAsString();
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean isPasswordMatch(String username, String password) {
        String mainPassword = getUserField(username, "password");
        assert mainPassword != null;
        return mainPassword.equals(password);
    }

    public static boolean isAnswerMatch(String username, String answer) {
        String correctAnswer = getUserField(username, "answer");
        assert correctAnswer != null;
        return correctAnswer.equals(answer);
    }

    // For 6 code verification in login
    public static String sendEmail(String username) {
        String code = String.format("%06d", new Random().nextInt(1000000));
        String email = getUserField(username, "email");

        String host = "smtp.gmail.com";
        String from = "gwent.witcher36@gmail.com";
        String pass = "gpzl nmyr cmpy frfm";

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(properties, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, pass);
            }
        });

        try {
            javax.mail.Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            assert email != null;
            message.addRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(email));
            message.setSubject("Verification Code");
            message.setText("Your verification code is: " + code);

            Transport.send(message);
            return code;
        } catch (Exception e) {
            System.out.println("UserController : sendEmail : sending email failed");
            return null;
        }
    }

    // For link verification in signup
    public static String sendVerification(String username) {
        byte[] buffer = new byte[20];
        new Random().nextBytes(buffer);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
        setField(username, "token", token);

        String email = getUserField(username, "email");
        String host = "smtp.gmail.com";
        String from = "gwent.witcher36@gmail.com";
        String pass = "gpzl nmyr cmpy frfm";

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, pass);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            assert email != null;
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
            message.setSubject("Confirm Your Registration");
            String confirmationLink = "http://localhost:2222/verify?token=" + token;
            message.setText("Please click the following link to confirm your registration:\n\n"
                    + confirmationLink);
            Transport.send(message);
            EmailVerification.addToRegisterQueue(token, username);
            return token;
        } catch (Exception e) {
            System.out.println("UserController : sendVerification");
            e.printStackTrace();
            return null;
        }
    }

    public static boolean verifyToken(String token) {
        File userDir = new File("src/test/resources/Players");
        File[] userDirectories = userDir.listFiles(File::isDirectory);

        if (userDirectories != null)
            for (File userDirectory : userDirectories) {
                String username = userDirectory.getName();
                String storedToken = getUserField(username, "token");
                if (token.equals(storedToken)) {
                    setField(username, "token", "");
                    setField(username, "isVerified", String.valueOf(true));
                    return true;
                }
            }
        return false;
    }

    public static void loginUser(String username, boolean stayLoggedIn) {
        if (stayLoggedIn)
            setStayLogin(username, true);
        else
            setStayLogin("", false);
    }

    public static void setStayLogin(String username, boolean stay) {
        String path = "src/test/resources/stay.json";
        File file = new File(path);

        if (!file.exists()) {
            try {
                Files.createFile(Paths.get(path));
            } catch (Exception e) {
                System.out.println("UserController : setStayLogin");
                return;
            }
        }

        JsonObject data = new JsonObject();
        Gson gson = new GsonBuilder().create();
        data.addProperty("stay", stay);
        data.addProperty("username", username);

        try (FileWriter writer = new FileWriter(path)) {
            writer.write(gson.toJson(data));
        } catch (IOException e) {
            System.out.println("UserController : setStayLogin");
        }
    }

    public static String getStayUser() {
        String path = "src/test/resources/stay.json";
        File file = new File(path);

        if (!file.exists()) {
            try {
                Files.createFile(Paths.get(path));
            } catch (Exception e) {
                System.out.println("UserController : getStayUser");
            }
        }
        try (FileReader reader = new FileReader(file)) {
            JsonObject data = JsonParser.parseReader(reader).getAsJsonObject();
            JsonElement detail = data.get("stay");
            if (detail.getAsBoolean())
                return data.get("username").getAsString();
            else
                return null;
        } catch (Exception e) {
            System.out.println("UserController : getStayUser : failed to read user");
            return null;
        }
    }

    public static String getRank(String username) {
        Map<String, Integer> scores = new HashMap<>();

        File folder = new File("src/test/resources/Players");
        File[] userFolders = folder.listFiles(File::isDirectory);

        if (userFolders != null) {
            for (File userFolder : userFolders) {
                String user = userFolder.getName();
                int highestScore = Integer.parseInt(Objects.requireNonNull(getUserField(user, "highestScore")));
                scores.put(user, highestScore);
            }
        }

        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(scores.entrySet());
        sortedEntries.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

        int rank = 1;
        for (Map.Entry<String, Integer> sortedEntry : sortedEntries) {
            if (sortedEntry.getValue() > scores.get(username))
                rank++;
            else if (sortedEntry.getKey().equals(username))
                break;
        }
        return String.valueOf(rank);
    }

    public static Map<String, Integer> getScore() {
        Map<String, Integer> scores = new HashMap<>();

        File folder = new File("src/test/resources/Players");
        File[] userFolders = folder.listFiles(File::isDirectory);

        if (userFolders != null) {
            for (File userFolder : userFolders) {
                String username = userFolder.getName();
                int wins = Integer.parseInt(Objects.requireNonNull(getUserField(username, "wins")));
                scores.put(username, wins);
            }
        }
        return scores;
    }

    public static boolean userAvailableForGame(String username, String opponent) {
        return (getArrayFields(username, "friends").contains(opponent)) &&
                !Files.exists(Paths.get("src/test/resources/Players/"
                        + opponent + "/startGame.txt")) && Connection.getConnectionByUserName(opponent) != null;
    }

    public static void setEnemy(String userName, String enemyName) {
        Player player = Player.getPlayerByName(userName);
        Player enemy = Player.getPlayerByName(enemyName);
        assert player != null;
        player.setEnemy(enemy);
        assert enemy != null;
        enemy.setEnemy(player);
    }

    public static void setInitialDeck(String username) {
        Player player = Player.getPlayerByName(username);
        assert player != null;
        File file = new File("src/test/resources/Players/" + username + "/lastDeck.json");
        if (!file.exists()) {
            player.setDeck(new ArrayList<>());
            System.out.println("lastDeck.json not found");
            return;
        }

        JsonObject object;
        try (FileReader reader = new FileReader(file)) {
            object = JsonParser.parseReader(reader).getAsJsonObject();

            player.setLeader(object.get("leader").getAsString());
            player.setFaction(object.get("faction").getAsString());

            JsonArray array = object.getAsJsonArray("cards");
            for (int i = 0; i < array.size(); i++)
                player.getDeck().add(Card.getCard(array.get(i).getAsString(), player));
        } catch (IOException e) {
            System.out.println("UserController : Server set initial deck");
        }
    }

    public static ArrayList<String> getCardFields(String cardName) {
        ArrayList<String> fields = new ArrayList<>();
        String path = "src/test/resources/Cards/details.json";
        File jsonFile = new File(path);
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(jsonFile);
            JsonNode card = rootNode.get(cardName);
            fields.add(cardName);
            fields.add(isUnitCard(cardName) ? "Unit Card" : "Special Card");
            fields.add(card.get("position").asText()); // position in game-board
            fields.add(card.get("ability").asText()); // class name
            fields.add(card.get("power").asText());
            fields.add(card.get("faction").asText());
            fields.add(card.get("is hero").asText());
        } catch (IOException e) {
            System.out.println("UserController : getCardFields");
        }
        return fields;
    }

    public static String getFaction(String username) {
        return Objects.requireNonNull(Player.getPlayerByName(username)).getFaction();
    }

    public static void setFaction(String username, String faction) {
        Objects.requireNonNull(Player.getPlayerByName(username)).setFaction(faction);
    }

    public static String getLeader(String username) {
        return Objects.requireNonNull(Player.getPlayerByName(username)).getLeader();
    }

    public static void setLeader(String username, String leader) {
        Objects.requireNonNull(Player.getPlayerByName(username)).setLeader(leader);
    }

    public static String getUnitsNumber(String userName) {
        Player player = Player.getPlayerByName(userName);
        Integer unitCount = 0;
        assert player != null;
        for (Card card : player.getDeck())
            if (isUnitCard(card.getName()))
                unitCount++;
        return String.valueOf(unitCount);
    }

    public static String getQuantity(String cardName, String name) {
        int number = 0;
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(name)).getDeck())
            if (card.getName().equals(cardName))
                number++;
        return String.valueOf(number);
    }

    public static String getSpecialsNumber(String name) {
        int spellCount = 0;
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(name)).getDeck())
            if (!isUnitCard(card.getName()))
                spellCount++;
        return String.valueOf(spellCount);
    }

    public static String getHeroNumber(String name) {
        int heroCount = 0;
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(name)).getDeck())
            if (card.isHero())
                heroCount++;
        return String.valueOf(heroCount);
    }

    public static String getTotalPower(String name) {
        int power = 0;
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(name)).getDeck())
            power += card.getPower();
        return String.valueOf(power);
    }

    public static boolean isUnitCard(String cardName) {
        return !cardName.equals("Biting Frost") && !cardName.equals("Impenetrable Fog") &&
                !cardName.equals("Torrential Rain") && !cardName.equals("Skellige Storm") &&
                !cardName.equals("Decoy") && !cardName.equals("Clear Weather") &&
                !cardName.equals("Mardroeme") && !cardName.equals("Scorch") &&
                !cardName.equals("Commander's Horn");
    }

    public static ArrayList<String> getDeck(String username) {
        ArrayList<String> deck = new ArrayList<>();
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(username)).getDeck())
            deck.add(card.getName());
        return deck;
    }

    public static void addToDeck(String username, String card) {
        Objects.requireNonNull(Player.getPlayerByName(username)).getDeck().add(Card.getCard(card, Player.getPlayerByName(username)));
    }

    public static void removeFromDeck(ArrayList<String> cards, String name) {
        List<Card> deck = Objects.requireNonNull(Player.getPlayerByName(name)).getDeck();
        Map<String, Integer> cardCounts = new HashMap<>();
        for (String cardName : cards)
            cardCounts.put(cardName, cardCounts.getOrDefault(cardName, 0) + 1);
        Iterator<Card> deckIterator = deck.iterator();
        while (deckIterator.hasNext()) {
            Card card = deckIterator.next();
            String cardName = card.getName();
            if (cardCounts.containsKey(cardName) && cardCounts.get(cardName) > 0) {
                deckIterator.remove();
                cardCounts.put(cardName, cardCounts.get(cardName) - 1);
            }
        }
    }

    public static void resetDeck(String username) {
        Objects.requireNonNull(Player.getPlayerByName(username)).setDeck(new ArrayList<>());
    }

    public static void saveDeck(String path, String deckName, String name) {
        Player player = Player.getPlayerByName(name);
        try {
            Files.createDirectories(Paths.get(path));
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        List<String> cardNames = new ArrayList<>();
        assert player != null;
        for (Card card : player.getDeck())
            cardNames.add(card.getName());

        JsonObject deckObject = new JsonObject();
        deckObject.addProperty("faction", player.getFaction());
        deckObject.addProperty("leader", player.getLeader());

        JsonArray jsonArray = new JsonArray();
        for (String cardName : cardNames)
            jsonArray.add(cardName);
        deckObject.add("cards", jsonArray);

        Gson gson = new GsonBuilder().create();
        String deckJson = gson.toJson(deckObject);

        try (FileWriter writer = new FileWriter(path + "/" + deckName + ".json")) {
            writer.write(deckJson);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean successfulLoading(String path, String name) {
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("File doesn't exist!");
            return false;
        }

        JsonObject object;
        String faction;
        String leader;
        ArrayList<Card> cards = new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            object = JsonParser.parseReader(reader).getAsJsonObject();

            faction = object.get("faction").getAsString();
            leader = object.get("leader").getAsString();

            JsonArray array = object.getAsJsonArray("cards");
            for (int i = 0; i < array.size(); i++)
                cards.add(Card.getCard(array.get(i).getAsString(), Player.getPlayerByName(name)));
        } catch (IOException e) {
            return false;
        }
        return handleLoadingDeck(faction, leader, cards, Player.getPlayerByName(name));
    }

    private static boolean numberIsInvalid(String cardName, int number) {
        String path = "src/test/resources/Cards/details.json";
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode rootNode = mapper.readTree(new File(path));
            JsonNode card = rootNode.get(cardName);
            if (card.get("number").asInt() >= number)
                return false;
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("File failed");
        }
        return true;
    }

    private static boolean handleLoadingDeck(String faction, String leader,
                                             ArrayList<Card> cards, Player player) {
        Map<String, Integer> frequency = new HashMap<>();
        for (Card card : cards)
            frequency.put(card.getName(), frequency.getOrDefault(card.getName(), 0) + 1);

        ArrayList<String> mainCards = getFactionCards(faction);
        ArrayList<String> neutrals = getFactionCards("Neutral");

        for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
            if (neutrals.contains(entry.getKey())) {
                if (numberIsInvalid(entry.getKey(), entry.getValue()))
                    return false;
            } else {
                if (!mainCards.contains(entry.getKey()) ||
                        numberIsInvalid(entry.getKey(), entry.getValue()))
                    return false;
            }
        }

        int specials = 0;
        for (Map.Entry<String, Integer> entry : frequency.entrySet())
            if (!isUnitCard(entry.getKey()))
                specials += entry.getValue();

        if (specials > 10)
            return false;

        player.setFaction(faction);
        player.setLeader(leader);
        player.setDeck(cards);
        return true;
    }

    public boolean startGame(String username, boolean isPublic) {
        return GameServer.assertReady
                (Objects.requireNonNull(Player.getPlayerByName(username)), isPublic);
    }

    public HashMap<Integer, String> getDeckServer(String username) {
        HashMap<Integer, String> deck = new HashMap<>();
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(username)).getDeck())
            deck.put(card.getId(), card.getName());
        return deck;
    }

    public HashMap<Integer, String> getHandServer(String username) {
        HashMap<Integer, String> hand = new HashMap<>();
        for (Card card : Objects.requireNonNull(Player.getPlayerByName(username)).getHand())
            hand.put(card.getId(), card.getName());
        return hand;
    }

    public static ArrayList<String> getFactionCards(String faction) {
        ArrayList<String> cards = new ArrayList<>();
        String path = "src/test/resources/Cards/details.json";
        File jsonFile = new File(path);
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode rootNode = mapper.readTree(jsonFile);
            rootNode.fields().forEachRemaining(entry -> {
//                String itemName = entry.getKey(); // get card name
                JsonNode itemNode = entry.getValue(); // get card fields
                if (faction.equals(itemNode.get("faction").asText()))
                    cards.add(entry.getKey());
            });
        } catch (IOException e) {
            System.out.println("UserController : getFactionCards");
        }
        return cards;
    }

    public static ArrayList<String> getArrayFields(String username, String field) {
        ArrayList<String> fields = new ArrayList<>();
        File file = new File("src/test/resources/Players/" + username + "/details.json");

        try (FileReader reader = new FileReader(file)) {
            JsonObject object = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray array = object.getAsJsonArray(field);
            if (array == null) return fields;
            for (JsonElement element : array)
                fields.add(element.getAsString());
        } catch (IOException e) {
            System.out.println("UserController : getArrayFields");
        }
        return fields;
    }

    public static void addToField(String username, String field, String value) {
        String path = "src/test/resources/Players/" + username + "/details.json";
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("details.json not found");
            return;
        }

        JsonObject userDetails;
        Gson gson = new GsonBuilder().create();

        try (FileReader reader = new FileReader(file)) {
            userDetails = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            System.out.println("UserController : addToField");
            e.printStackTrace();
            return;
        }

        JsonArray array = userDetails.getAsJsonArray(field);
        if (array == null) {
            array = new JsonArray();
            userDetails.add(field, array);
        }
        array.add(value);

        try (FileWriter writer = new FileWriter(path)) {
            writer.write(gson.toJson(userDetails));
        } catch (Exception e) {
            System.out.println("UserController : addToField");
        }
    }

    public static void removeFromField(String username, String field, String value) {
        String path = "src/test/resources/Players/" + username + "/details.json";
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("File doesn't exist!");
            return;
        }

        JsonObject userDetails;
        Gson gson = new GsonBuilder().create();

        try (FileReader reader = new FileReader(file)) {
            userDetails = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            System.out.println("UserManager : removeFromField");
            e.printStackTrace();
            return;
        }

        JsonArray array = userDetails.getAsJsonArray(field);
        if (array == null) {
            System.out.println("field " + field + " is not found or is not an array for " + username);
            return;
        }

        for (int i = 0; i < array.size(); i++)
            if (array.get(i).getAsString().equals(value)) {
                array.remove(i);
                break;
            }

        try (FileWriter writer = new FileWriter(path)) {
            writer.write(gson.toJson(userDetails));
        } catch (Exception e) {
            System.out.println("UserController : removeFromField");
        }
    }

    public static ArrayList<String> getOnlineUsers() {
        ArrayList<String> online = new ArrayList<>();
        File userDir = new File("src/test/resources/Players");
        File[] userDirectories = userDir.listFiles(File::isDirectory);

        if (userDirectories != null)
            for (File userDirectory : userDirectories)
                if (Connection.getConnectionByUserName(userDirectory.getName()) != null)
                    online.add(userDirectory.getName());
        return online;
    }

    public static boolean hasGameRequest(String username) {
        return Files.exists(Paths.get("src/test/resources/Players/" + username + "/gameRequests.json"));
    }

    public static void addGameRequest(String username, String opponent, String situation) {
        String path = "src/test/resources/Players/" + username + "/gameRequests.json";
        File file = new File(path);
        JsonArray allRequests = new JsonArray();

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                allRequests = JsonParser.parseReader(reader).getAsJsonArray();
            } catch (IOException e) {
                System.out.println("UserController : addGameRequest");
                return;
            }
        } else {
            try {
                Files.createFile(file.toPath());
            } catch (Exception e) {
                System.out.println("UserController : addGameRequest");
            }
        }

        JsonObject newRequest = new JsonObject();
        newRequest.addProperty("opponent", opponent);
        newRequest.addProperty("situation", situation);
        allRequests.add(newRequest);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            Gson gson = new GsonBuilder().create();
            writer.write(gson.toJson(allRequests));
        } catch (IOException e) {
            System.out.println("UserController : addGameRequest");
        }
    }

    public static Map<String, List<String>> getGameRequests(String username) {
        Map<String, List<String>> requests = new HashMap<>();
        String path = "src/test/resources/Players/" + username + "/gameRequests.json";
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("gameRequests.json not found");
            return requests;
        }

        try (FileReader reader = new FileReader(file)) {
            Gson gson = new Gson();
            JsonArray jsonArray = gson.fromJson(reader, JsonArray.class);
            for (JsonElement jsonElement : jsonArray) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                String opponent = jsonObject.get("opponent").getAsString();
                if (!requests.containsKey(opponent))
                    requests.put(opponent, new ArrayList<>());
                requests.get(opponent).add(jsonObject.get("situation").getAsString());
            }
        } catch (IOException e) {
            System.out.println("UserController : getGameRequests");
            return null;
        }
        return requests;
    }

    public static void addRandom(String username) {
        String path = "src/test/resources/random.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            if (!file.exists()) {
                Files.createFile(file.toPath());
                jsonObject = new JsonObject();
                jsonObject.add("randoms", new JsonArray());
            } else {
                try (FileReader reader = new FileReader(file)) {
                    jsonObject = gson.fromJson(reader, JsonObject.class);
                    if (!jsonObject.has("randoms") || !jsonObject.get("randoms").isJsonArray())
                        jsonObject.add("randoms", new JsonArray());
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : addRandom");
            return;
        }

        JsonArray randomsArray = jsonObject.getAsJsonArray("randoms");
        randomsArray.add(username);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            System.out.println("UserController : addRandom");
        }
    }

    public static void removeRandom(String username) {
        String path = "src/test/resources/random.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            if (!file.exists()) {
                Files.createFile(file.toPath());
                jsonObject = new JsonObject();
                jsonObject.add("randoms", new JsonArray());
                return;
            }

            try (FileReader reader = new FileReader(file)) {
                jsonObject = gson.fromJson(reader, JsonObject.class);
                if (!jsonObject.has("randoms") || !jsonObject.get("randoms").isJsonArray()) {
                    jsonObject.add("randoms", new JsonArray());
                    return;
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : addRandom");
            return;
        }

        JsonArray randomsArray = jsonObject.getAsJsonArray("randoms");
        for (int i = 0; i < randomsArray.size(); i++)
            if (randomsArray.get(i).getAsString().equals(username)) {
                randomsArray.remove(i);
                break;
            }

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            System.out.println("UserController : addRandom");
        }
    }

    public static ArrayList<String> getRandoms() {
        ArrayList<String> randoms = new ArrayList<>();
        String path = "src/test/resources/random.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            if (!file.exists()) {
                Files.createFile(file.toPath());
                jsonObject = new JsonObject();
                jsonObject.add("randoms", new JsonArray());
                return randoms;
            }

            try (FileReader reader = new FileReader(file)) {
                jsonObject = gson.fromJson(reader, JsonObject.class);
                if (!jsonObject.has("randoms") || !jsonObject.get("randoms").isJsonArray()) {
                    jsonObject.add("randoms", new JsonArray());
                    return randoms;
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : addRandom");
            return randoms;
        }

        JsonArray randomsArray = jsonObject.getAsJsonArray("randoms");
        for (JsonElement element : randomsArray)
            randoms.add(element.getAsString());

        return randoms;
    }

    public static boolean hasGameHistory(String username) {
        return Files.exists(Paths.get("src/test/resources/Players/" + username + "/games.json"));
    }

    public static ArrayList<String> getGames(String username) {
        ArrayList<String> games = new ArrayList<>();
        String path = "src/test/resources/Players/" + username + "/games.json";
        File file = new File(path);

        try (FileReader reader = new FileReader(file)) {
            Gson gson = new Gson();
            JsonArray jsonArray = gson.fromJson(reader, JsonArray.class);
            for (JsonElement jsonElement : jsonArray) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                games.add(jsonObject.get("name").getAsString());
            }
        } catch (IOException e) {
            System.out.println("UserController : getGames");
            return null;
        }
        return games;
    }

    public static ArrayList<String> getHistoryDetails(String username, String game) {
        ArrayList<String> details = new ArrayList<>();
        details.add(game.substring(game.indexOf("/") - 3));
        File file = new File("src/test/resources/Players/" + username + "/games.json");

        try (FileReader reader = new FileReader(file)) {
            Gson gson = new Gson();
            JsonArray jsonArray = gson.fromJson(reader, JsonArray.class);
            for (JsonElement jsonElement : jsonArray) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                if (jsonObject.get("name").getAsString().equals(game)) {
                    details.add(jsonObject.get("winner").getAsString());
                    details.add(username);
                    details.add(jsonObject.get("enemy").getAsString());
                    details.add(jsonObject.get("me1").getAsString());
                    details.add(jsonObject.get("enemy1").getAsString());
                    details.add(jsonObject.get("me2").getAsString());
                    details.add(jsonObject.get("enemy2").getAsString());
                    details.add(jsonObject.get("me3").getAsString());
                    details.add(jsonObject.get("enemy3").getAsString());
                    details.add(jsonObject.get("meT").getAsString());
                    details.add(jsonObject.get("enemyT").getAsString());
                    details.add(jsonObject.get("ID").getAsString());
                }
            }
        } catch (IOException e) {
            System.out.println("UserController : getHistoryDetails");
            return null;
        }
        return details;
    }

    public static void saveGameHistory(String username, String enemy, String winner, String me1,
                                       String enemy1, String me2, String enemy2, String me3,
                                       String enemy3, String meT, String enemyT) {
        String path = "src/test/resources/Players/" + username + "/games.json";
        File file = new File(path);
        JsonArray allGames = new JsonArray();

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                allGames = JsonParser.parseReader(reader).getAsJsonArray();
            } catch (IOException e) {
                System.out.println("UserController : saveGameHistory");
                return;
            }
        } else {
            try {
                Files.createFile(file.toPath());
            } catch (Exception e) {
                System.out.println("UserController : saveGameHistory");
            }
        }

        int index = allGames.size() + 1;

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        JsonObject newGame = new JsonObject();
        newGame.addProperty("name", "Game " + index + " " + formatter.format(new Date()));
        newGame.addProperty("enemy", enemy);
        newGame.addProperty("winner", winner);
        newGame.addProperty("me1", Integer.parseInt(me1));
        newGame.addProperty("enemy1", Integer.parseInt(enemy1));
        newGame.addProperty("me2", Integer.parseInt(me2));
        newGame.addProperty("enemy2", Integer.parseInt(enemy2));
        newGame.addProperty("me3", Integer.parseInt(me3));
        newGame.addProperty("enemy3", Integer.parseInt(enemy3));
        newGame.addProperty("meT", Integer.parseInt(meT));
        newGame.addProperty("enemyT", Integer.parseInt(enemyT));
        newGame.addProperty("ID", Objects.requireNonNull(
                Player.getPlayerByName(username)).getGame().getId());

        allGames.add(newGame);
        Gson gson = new GsonBuilder().create();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(gson.toJson(allGames));
        } catch (IOException e) {
            System.out.println("UserController : saveGameHistory");
        }

        if (winner.equals(username)) setField(username, "wins",
                String.valueOf(Integer.parseInt
                        (Objects.requireNonNull(getUserField(username, "wins"))) + 1));
        else if (winner.equals(enemy)) setField(username, "lost",
                String.valueOf(Integer.parseInt
                        (Objects.requireNonNull(getUserField(username, "lost"))) + 1));
        else setField(username, "equals",
                    String.valueOf(Integer.parseInt
                            (Objects.requireNonNull(getUserField(username, "equals"))) + 1));
        setField(username, "games", String.valueOf(Integer.parseInt
                (Objects.requireNonNull(getUserField(username, "games"))) + 1));

        int highestScore = Integer.parseInt(Objects.requireNonNull
                (getUserField(username, "highestScore")));
        if (Integer.parseInt(meT) > highestScore)
            setField(username, "highestScore", String.valueOf(Integer.parseInt(meT)));
    }

    public static String getLastGameID(String username) {
        File directory = new File("src/test/resources/Games");
        File[] files = directory.listFiles();

        if (files == null) {
            System.out.println("UserController : getLastGameID");
            return null;
        }
        Arrays.sort(files, new Comparator<File>() {
            @Override
            public int compare(File f1, File f2) {
                int num1 = extractNumber(f1.getName());
                int num2 = extractNumber(f2.getName());
                return Integer.compare(num1, num2);
            }

            private int extractNumber(String name) {
                return Integer.parseInt(name.substring(0, name.lastIndexOf('.')));
            }
        });
        System.out.println(Arrays.toString(files));

        for (int i = files.length - 1; i >= 0; i--) {
            String gameNumber = files[i].getName().substring
                    (0, files[i].getName().length() - 4);

            try (FileInputStream fis = new FileInputStream(files[i]);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {

                String line = reader.readLine();
                if (line != null && line.contains(" - ")) {
                    String[] parts = line.split(" - ");
                    if (parts.length == 2) {
                        String playersPart = parts[0];
                        String[] players = playersPart.split(" vs ");

                        String player1 = players[0].trim();
                        String player2 = players[1].trim();

                        if (username.equalsIgnoreCase(player1)
                                || username.equalsIgnoreCase(player2))
                            return gameNumber;
                    }
                }
            } catch (Exception e) {
                System.out.println("UserController : getLastGameID");
                return null;
            }
        }
        return null;
    }

    public static synchronized void removeChampions() {
        String path = "src/test/resources/champions.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            try (FileReader reader = new FileReader(file)) {
                jsonObject = gson.fromJson(reader, JsonObject.class);
                if (!jsonObject.has("champions") || !jsonObject.get("champions").isJsonArray()) {
                    jsonObject.add("champions", new JsonArray());
                    return;
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : removeChampions");
            return;
        }

        JsonArray championsArray = jsonObject.getAsJsonArray("champions");
        for (int i = championsArray.size() - 1; i >= 0; i--)
            championsArray.remove(i);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            System.out.println("UserController : removeChampions");
        }
    }

    public static void addChampion(String username) {
        String path = "src/test/resources/champions.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            if (!file.exists()) {
                Files.createFile(file.toPath());
                jsonObject = new JsonObject();
                jsonObject.add("champions", new JsonArray());
            } else {
                try (FileReader reader = new FileReader(file)) {
                    jsonObject = gson.fromJson(reader, JsonObject.class);
                    if (!jsonObject.has("champions") || !jsonObject.get("champions").isJsonArray())
                        jsonObject.add("champions", new JsonArray());
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : addChampion");
            e.printStackTrace();
            return;
        }

        JsonArray champions = jsonObject.getAsJsonArray("champions");
        champions.add(username);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            System.out.println("UserController : addChampion");
        }
    }

    public static ArrayList<String> getChampions() {
        ArrayList<String> champions = new ArrayList<>();
        String path = "src/test/resources/champions.json";
        File file = new File(path);
        Gson gson = new GsonBuilder().create();
        JsonObject jsonObject;

        try {
            if (!file.exists()) {
                Files.createFile(file.toPath());
                jsonObject = new JsonObject();
                jsonObject.add("champions", new JsonArray());
                return champions;
            }

            try (FileReader reader = new FileReader(file)) {
                jsonObject = gson.fromJson(reader, JsonObject.class);
                if (!jsonObject.has("champions") || !jsonObject.get("champions").isJsonArray()) {
                    jsonObject.add("champions", new JsonArray());
                    return champions;
                }
            }
        } catch (Exception e) {
            System.out.println("UserController : getChampions");
            return champions;
        }

        JsonArray championsArray = jsonObject.getAsJsonArray("champions");
        for (JsonElement element : championsArray)
            champions.add(element.getAsString());

        return champions;
    }
}