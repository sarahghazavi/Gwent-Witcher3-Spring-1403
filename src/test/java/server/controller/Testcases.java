package server.controller;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Testcases {
    @Test
    public void testRegisterMethods() {
        UserController.makeUser("pardis", "pvldsn48K%^", "pmoradi419@gmail.com", "par");
        assert UserController.usernameExists("pardis");
        assertEquals(UserController.getUserField("pardis", "nickname"), "par");
        UserController.setUsername("pardis", "sara");
        assert !UserController.usernameExists("pardis");
        assert UserController.isPasswordMatch("sara", "pvldsn48K%^");
        assert UserController.sendEmail("sara") != null;
        assert UserController.sendVerification("sara") != null;
        UserController.loginUser("sara", true);
        assertEquals(UserController.getStayUser(), "sara");
        UserController.removeUser("sara");
        assert !UserController.usernameExists("sara");
    }

    @Test
    public void testChampionsLeague() {
        UserController.makeUser("pardis", "pvldsn48K%^", "pmoradi419@gmail.com", "par");
        assert !UserController.hasGameHistory("pardis");
        assert UserController.getGames("pardis") == null;
        UserController.addChampion("pardis");
        assertEquals(UserController.getChampions().get(0), "pardis");
        UserController.removeChampions();
        assert UserController.getChampions().isEmpty();
        UserController.removeUser("pardis");
    }

}
