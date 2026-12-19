package server;

import common.GamePaths;
import com.google.gson.*;
import server.controller.UserController;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Optional fictional accounts for a local, offline demo; never overwrites users. */
public final class DemoData {
    private DemoData() {}
    public static void seed() throws IOException {
        Path players = Path.of(GamePaths.state("Players/"));
        try (var existing = Files.list(players)) {
            if (existing.findAny().isPresent())
                throw new IllegalStateException("Demo seeding requires an empty Players directory.");
        }
        JsonObject catalog = JsonParser.parseString(Files.readString(
                Path.of(GamePaths.asset("Cards/details.json")))).getAsJsonObject();
        JsonArray deck = new JsonArray();
        for (var entry : catalog.entrySet()) {
            JsonObject info = entry.getValue().getAsJsonObject();
            String faction = info.get("faction").getAsString();
            if (!(faction.equals("Monsters") || faction.equals("Neutral"))) continue;
            if (!info.get("position").getAsString().endsWith("Unit")) continue;
            for (int copy = 0; copy < info.get("number").getAsInt() && deck.size() < 22; copy++)
                deck.add(entry.getKey());
            if (deck.size() == 22) break;
        }
        if (deck.size() != 22) throw new IllegalStateException("Incomplete production card catalog");
        JsonObject savedDeck = new JsonObject();
        savedDeck.addProperty("leader", "Bringer of Death");
        savedDeck.addProperty("faction", "Monsters"); savedDeck.add("cards", deck);
        for (String name : new String[]{"DemoAlice", "DemoBob"}) {
            UserController.makeUser(name, "Demo1234@", "demo@example.com", name);
            UserController.setField(name, "isVerified", "true");
            UserController.setField(name, "faction", "Monsters");
            UserController.setField(name, "leader", "Bringer of Death");
            Files.writeString(players.resolve(name).resolve("lastDeck.json"), savedDeck.toString());
        }
    }
    public static void main(String[] args) throws IOException {
        seed();
        System.out.println("Created local-only DemoAlice / DemoBob accounts (password: Demo1234@).");
    }
}
