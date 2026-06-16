package client.controller;

import client.model.Card;
import client.model.DropArea;
import javafx.scene.shape.Rectangle;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.regex.Matcher;

import static org.junit.Assert.assertEquals;

public class Testcases {
    @Test
    public void testRandomPassword() {
        String randomPassword = UserController.getRandomPassword();
        boolean isRandomPasswordStrong = UserController.isPasswordInvalid(randomPassword);
        assert !isRandomPasswordStrong;
    }

    @Test
    public void testIsPasswordInvalid() {
        String lengthError = "Slfkw8%";
        String noDigitError = "LKEFs)(kj#^";
        String noUpperLetterError = "lwkj^&4534gdr";
        String noSpecialCharError = "lkjsLKJe874";
        String correctPassword = "lkefLIJe756&&";
        assert UserController.isPasswordWeak(lengthError) == 1;
        assert UserController.isPasswordWeak(noDigitError) == 2;
        assert UserController.isPasswordWeak(noUpperLetterError) == 3;
        assert UserController.isPasswordWeak(noSpecialCharError) == 4;
        assert UserController.isPasswordWeak(correctPassword) == 0;
    }

    @Test
    public void testIsUsernameInvalid() {
        String invalidUsername = "lkjw opwe7@";
        String validUsername = "sara83";
        assert UserController.isUsernameInvalid(invalidUsername);
        assert !UserController.isUsernameInvalid(validUsername);
    }

    @Test
    public void testIsEmailInvalid() {
        String invalidEmail1 = "kjsdl@.com";
        String invalidEmail2 = "K734_@lksv.com";
        String invalidEmail3 = "lsfllav48.com";
        String invalidEmail4 = "vslklg@yahoo.ir";
        String validEmail = "sarahghazavi83@gmail.com";
        assert UserController.isEmailInvalid(invalidEmail1);
        assert UserController.isEmailInvalid(invalidEmail2);
        assert UserController.isEmailInvalid(invalidEmail3);
        assert UserController.isEmailInvalid(invalidEmail4);
        assert !UserController.isEmailInvalid(validEmail);
    }

    @Test
    public void testGetFactionCard() {
        ArrayList<String> skelligeCards = UserController.getFactionCards("Skellige");
        ArrayList<String> scoiataelCards = UserController.getFactionCards("Scoia'tael");
        ArrayList<String> nilfgaardianCards = UserController.getFactionCards("Empire Nilfgaardian");
        ArrayList<String> monstersCards = UserController.getFactionCards("Monsters");
        ArrayList<String> northernCards = UserController.getFactionCards("Realms Northern");
        ArrayList<String> neutralCards = UserController.getFactionCards("Neutral");
        assertEquals(skelligeCards.size(), 25);
        assertEquals(scoiataelCards.size(), 23);
        assertEquals(nilfgaardianCards.size(), 29);
        assertEquals(monstersCards.size(), 35);
        assertEquals(northernCards.size(), 25);
        assertEquals(neutralCards.size(), 21);
        assert neutralCards.contains("Dandelion");
    }

    @Test
    public void testIsUnitCard() {
        String spellCard1 = "Biting Frost";
        String spellCard2 = "Scorch";
        String unitCard1 = "Cow";
        String unitCard2 = "Arachas";
        assert !UserController.isUnitCard(spellCard1);
        assert !UserController.isUnitCard(spellCard2);
        assert UserController.isUnitCard(unitCard1);
        assert UserController.isUnitCard(unitCard2);
    }

    @Test
    public void testGetCardFields() {
        ArrayList<String> cockatriceFields = UserController.getCardFields("Cockatrice", 1);
        ArrayList<String> griffinFields = UserController.getCardFields("Griffin", 3);
        ArrayList<String> mardroemeFields = UserController.getCardFields("Mardroeme", 2);
        assertEquals(cockatriceFields.get(1), "Unit Card");
        assertEquals(mardroemeFields.get(1), "Special Card");
        assertEquals(griffinFields.get(2), "Close Combat Unit");
        assertEquals(mardroemeFields.get(3), "Special");
        assertEquals(Integer.parseInt(cockatriceFields.get(6)), 2);
    }

    @Test
    public void testCanSaveDeck() throws IOException {
        String address = "src/test/resources";
        String deckName = "someDeck";
        Path path = Paths.get(address, deckName + ".json");
        Files.createFile(path);
        assert UserController.canSaveDeck(address, deckName);
        Files.deleteIfExists(path);
        assert UserController.deckNotExists(path.toString());
    }

    @Test
    public void testGetLeaderFactionCards() {
        ArrayList<String> skelligeLeaders = UserController.getFactionLeaders("Skellige");
        ArrayList<String> scoiataelLeaders = UserController.getFactionLeaders("Scoia'tael");
        ArrayList<String> nilfgaardianLeaders = UserController.getFactionLeaders("Empire Nilfgaardian");
        ArrayList<String> monstersLeaders = UserController.getFactionLeaders("Monsters");
        ArrayList<String> northernLeaders = UserController.getFactionLeaders("Realms Northern");
        assertEquals(skelligeLeaders.size(), 2);
        assertEquals(scoiataelLeaders.size(), 5);
        assertEquals(nilfgaardianLeaders.size(), 5);
        assertEquals(monstersLeaders.size(), 5);
        assertEquals(northernLeaders.size(), 5);
        assert monstersLeaders.contains("Destroyer of Worlds");
    }

    @Test
    public void testGetPosition() {
        Card card1 = new Card("Leshen", 0); // close combat
        Card card2 = new Card("Kayran", 1); // agile
        Card card3 = new Card("Commander's Horn", 2); // commander's horn
        ArrayList<DropArea> drop1 = GameController.getPosition(card1, false);
        ArrayList<DropArea> drop2 = GameController.getPosition(card2, true);
        ArrayList<DropArea> drop3 = GameController.getPosition(card3, false);
        assertEquals(drop1.get(0).getIndex(), 0);
        assertEquals(drop2.size(), 2);
        assertEquals(drop3.size(), 3);
    }

    @Test
    public void testGetHighlightArea() {
        Rectangle closeRec = GameController.getHighlightArea("Close Combat Unit", false);
        Rectangle weather = GameController.getHighlightArea("Weather", true);
        assertEquals(closeRec.getWidth(), 428, 1.0);
        assertEquals(weather.getX(), 70, 1.0);
    }

    @Test
    public void testGetMatched() {
        String command = "IGNORE sara add board Skellige Storm sara 54 4";
        Matcher matcher = GameController.getMatched(command, GameController.ADD_TO_BOARD);
        matcher.find();
        assertEquals("Skellige Storm", matcher.group("cardName"));
        assertEquals("sara", matcher.group("playerName"));
        assertEquals(54, Integer.parseInt(matcher.group("id")));
        assertEquals(4, Integer.parseInt(matcher.group("index")));
    }
}
