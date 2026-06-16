package client.view;

import client.Client;
import client.controller.UserController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.util.*;

public class RegisterView extends Application {
    // Main:
    @FXML
    private Pane pane;
    @FXML
    private Label label;
    @FXML
    private Button goToLogin;
    @FXML
    private Button goToSignUp;
    @FXML
    Button exit;

    // Sign up:
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField passwordConfirmationField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField nicknameField;
    @FXML
    private Button back;
    @FXML
    private Button signUp;
    @FXML
    private ComboBox combo;
    @FXML
    private Label questionLabel;

    // Login:
    @FXML
    private TextField loginUsernameFiled;
    @FXML
    private PasswordField loginPasswordField;
    @FXML
    private CheckBox stay;
    @FXML
    private Button forgetPassword;
    @FXML
    private Button login;
    @FXML
    private Button back1;

    // Forget:
    @FXML
    private TextField forgetUsername;
    @FXML
    private Button questionBringer;
    @FXML
    private Label forgetLabel;
    @FXML
    private TextField forgetAnswer;
    @FXML
    private Button forgetOk;
    @FXML
    private Button back2;

    private Client client;
    private String mainUsername;
    private String previousChoice = null;

    @Override
    public void start(Stage primaryStage) throws Exception {
        pane = FXMLLoader.load(Objects.requireNonNull
                (getClass().getResource("/FXML/Register.fxml")));
        pane.setBackground(new Background(Client.getMenuBackground(pane)));
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.setScene(new Scene(pane));
        primaryStage.setTitle("Register Menu");
        primaryStage.getIcons().add(Client.getIcon());
        pane.requestFocus();
        primaryStage.show();

        client = Client.getRunningClient();
        client.setStage(primaryStage);
        client.setRegisterMenu(this);

        client.sendRequest("server.controller.UserController", "getStayUser");
        String username;
        if ((username = (String) client.getObjectAnswer()) != null) {
            client.setUsername(username);
            client.getMainMenu().start(client.getStage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    @FXML
    public void initialize() {
        client = Client.getRunningClient();
        Client.setRunningClient(client);
        combo.setOnAction(event -> {
            String currentSelection = (String) combo.getValue();
            if (currentSelection != null && !currentSelection.equals(previousChoice)) {
                previousChoice = currentSelection;
                setQuestion();
            }
        });
    }

    public void resetFocus() {
        pane.requestFocus();
    }

    public void goMain() {
        for (Node node : pane.getChildren())
            node.setVisible(false);

        label.setVisible(true);
        goToLogin.setVisible(true);
        goToSignUp.setVisible(true);
        exit.setVisible(true);

        resetFocus();
    }

    private void unGoMain() {
        goToSignUp.setVisible(false);
        goToLogin.setVisible(false);
        exit.setVisible(false);
        label.setVisible(false);

        resetFocus();
    }

    public void goSignUp() {
        goMain();
        unGoMain();

        usernameField.setVisible(true);
        passwordField.setVisible(true);
        passwordConfirmationField.setVisible(true);
        emailField.setVisible(true);
        nicknameField.setVisible(true);
        signUp.setVisible(true);
        back.setVisible(true);

        usernameField.setText("");
        passwordField.setText("");
        passwordConfirmationField.setText("");
        emailField.setText("");
        nicknameField.setText("");

        resetFocus();
    }

    public void goLogin() {
        goMain();
        unGoMain();

        loginUsernameFiled.setVisible(true);
        loginPasswordField.setVisible(true);
        stay.setVisible(true);
        forgetPassword.setVisible(true);
        login.setVisible(true);
        back1.setVisible(true);

        loginUsernameFiled.setText("");
        loginPasswordField.setText("");

        resetFocus();
    }

    private void securityQuestions() {
        goMain();
        unGoMain();

        combo.setVisible(true);
        questionLabel.setVisible(true);

        resetFocus();
    }

    public void goForget() {
        goMain();
        unGoMain();

        forgetUsername.setVisible(true);
        questionBringer.setVisible(true);

        forgetUsername.setText("");

        resetFocus();
    }

    public void bringQuestion() {
        mainUsername = forgetUsername.getText();
        forgetUsername.setVisible(false);
        questionBringer.setVisible(false);

        forgetLabel.setVisible(true);
        forgetAnswer.setVisible(true);
        forgetOk.setVisible(true);
        back2.setVisible(true);
        forgetAnswer.setText("");
        pane.requestFocus();

        try {
            client.sendRequest("server.controller.UserController", "getUserField"
                    , mainUsername, "question");
            forgetLabel.setText(((String) (client.getObjectAnswer())));
        } catch (Exception e) {
            System.out.println("RegisterView : bringQuestion");
        }
    }

    public void signUp() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String passwordConfirmation = passwordConfirmationField.getText();
        String email = emailField.getText();
        String nickName = nicknameField.getText();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            Client.alert(Alert.AlertType.ERROR, "Sign Up",
                    "Please don't leave the fields empty!", "");
            return;
        }

        if (UserController.isUsernameInvalid(username)) {
            Client.alert(Alert.AlertType.ERROR, "Sign Up",
                    "Invalid username!", "Username can have letters, numbers and -");
            return;
        }

        if (UserController.isEmailInvalid(email)) {
            Client.alert(Alert.AlertType.ERROR, "Sign Up",
                    "Invalid email!", "Email should be in format example@example.com");
            return;
        }

        if (UserController.isPasswordInvalid(password)) {
            Client.alert(Alert.AlertType.ERROR, "Sign Up",
                    "Invalid password!", "Password can have letters, numbers, and @#$^&%");
            return;
        }

        if (password.equals("random")) {
            String str = handleRandomPassword();
            if (str == null) return;
            else {
                password = str;
                passwordConfirmation = str;
            }
        }

        if (checkPasswordWeakness(password))
            return;

        client.sendRequest("server.controller.UserController",
                "usernameExists", username);
        if ((Boolean) client.getObjectAnswer()) {
            client.sendRequest("server.controller.UserController",
                    "createUsername", username);
            username = (String) client.getObjectAnswer();
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Username Exists");
            alert.setHeaderText("This username already exists!");
            alert.setContentText("You will use this username: " + username);
            alert.showAndWait();
            if (alert.getResult().getButtonData().isCancelButton()) {
                usernameField.setText("");
                passwordField.setText("");
                return;
            }
        }

        if (!password.equals(passwordConfirmation))
            if (!checkPasswordConfirmation(password))
                return;

        client.sendRequest("server.controller.UserController", "makeUser",
                username, password, email, nickName);
        client.getObjectAnswer();
        mainUsername = username;

//        client.sendRequest("server.controller.UserController", "sendVerification"
//                , username);
//        String token = (String) client.getObjectAnswer();
//        if (token == null) {
//            Client.alert(Alert.AlertType.ERROR, "Email Verification",
//                    "Your email verification has failed!", "Please try again.");
//            client.sendRequest("server.controller.UserController", "removeUser",
//                    username);
//            client.getObjectAnswer();
//        } else {
//            Client.alert(Alert.AlertType.INFORMATION, "Email Verification",
//                    "A link is sent to your email!", "Please verify your account.");
//            Rectangle overlay = new Rectangle(pane.getWidth(), pane.getHeight(), Color.BLACK);
//            overlay.setOpacity(0.8);
//            Label label = new Label("Please verify your account.");
//            label.setLayoutX(300);
//            label.setLayoutY(251);
//            label.setStyle("-fx-font-size: 50; -fx-font-family: 'Gill Sans MT Condensed';" +
//                    "-fx-text-fill: #c9a24f");
//            pane.getChildren().addAll(overlay, label);
//
//            String finalUsername = username;
//            boolean[] verified = {false};
//            Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(15), event -> {
//                client.sendRequest("server.controller.UserController",
//                        "getUserField", finalUsername, "isVerified");
//                verified[0] = Boolean.parseBoolean((String) client.getObjectAnswer());
//
//                if (!verified[0]) {
//                    Alert alert = new Alert(Alert.AlertType.ERROR);
//                    alert.setTitle("Email Verification");
//                    alert.setHeaderText("Your email verification link has expired!");
//                    alert.setContentText("");
//                    alert.show();
//                    client.sendRequest("server.controller.UserController",
//                            "removeUser", finalUsername);
//                    client.getObjectAnswer();
//                } else {
                    securityQuestions();
//                }
//                pane.getChildren().removeAll(overlay, label);
//            }));
//            timeline.setCycleCount(1);
//            timeline.play();
//        }
    }

    public boolean checkPasswordWeakness(String password) {
        switch (UserController.isPasswordWeak(password)) {
            case 1:
                Client.alert(Alert.AlertType.ERROR, "Sign Up",
                        "Password is not long enough!", "Please try again.");
                return true;
            case 2:
                Client.alert(Alert.AlertType.ERROR, "Sign Up",
                        "Password should have a digit!", "Please try again.");
                return true;
            case 3:
                Client.alert(Alert.AlertType.ERROR, "Sign Up",
                        "Password should have a capital letter!", "Please try again.");
                return true;
            case 4:
                Client.alert(Alert.AlertType.ERROR, "Sign Up",
                        "Password should have special characters! (@#$^&%)", "Please try again.");
                return true;
            default:
                return false;
        }
    }

    private boolean checkPasswordConfirmation(String password) {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Password Confirmation");
            dialog.setHeaderText("Confirm your password");
            dialog.setContentText("Please enter your password again:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String confirmation = result.get();
                if (password.equals(confirmation))
                    return true;
                else
                    Client.alert(Alert.AlertType.ERROR, "Password Mismatch",
                            "Passwords do not match!", "Please try again.");
            } else {
                goMain();
                return false;
            }
        }
    }

    public String handleRandomPassword() {
        String password;

        while (true) {
            password = UserController.getRandomPassword();

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Random Password");
            alert.setHeaderText("Do you want to use this random password?");
            alert.setContentText(password);

            ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
            ButtonType backButton = new ButtonType("Back to Register", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(yesButton, noButton, backButton);
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == yesButton)
                return password;
            else if (result.isPresent() && result.get() == backButton) {
                goMain();
                return null;
            }
        }
    }

    public void setQuestion() {
        String choice = (String) combo.getValue();
        if (choice == null || choice.isEmpty())
            return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Security Question");
        dialog.setHeaderText("Enter your answer:");
        dialog.setContentText("");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String answer = result.get();
            try {
                client.sendRequest("server.controller.UserController", "setField",
                        mainUsername, "question", choice);
                client.getObjectAnswer();
                client.sendRequest("server.controller.UserController", "setField",
                        mainUsername, "answer", answer);
                client.getObjectAnswer();
            } catch (Exception e) {
                System.out.println("RegisterView : setQuestion");
            }
            Client.alert(Alert.AlertType.INFORMATION, "Register Successful",
                    "Your account is created successfully!", "Please login.");
            goMain();
            previousChoice = null;
        }
    }

    public void login() throws Exception {
        String username = loginUsernameFiled.getText();
        String password = loginPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            Client.alert(Alert.AlertType.ERROR, "Login",
                    "Please don't leave the fields empty!", "");
            return;
        }

        client.sendRequest("server.controller.UserController", "usernameExists", username);
        if (!(Boolean) client.getObjectAnswer()) {
            Client.alert(Alert.AlertType.ERROR, "Login",
                    "Username doesn't exist!", "Please try again.");
            return;
        }

        client.sendRequest("server.controller.UserController", "isPasswordMatch",
                username, password);
        if (!(Boolean) client.getObjectAnswer()) {
            Client.alert(Alert.AlertType.ERROR, "Login",
                    "Password is incorrect!", "Please try again.");
            return;
        }

//        LocalDateTime codeGeneratedTime = LocalDateTime.now();
//        client.sendRequest("server.controller.UserController", "sendEmail", username);
//
//        String expectedCode = (String) client.getObjectAnswer();
//        if (!showVerificationDialog(expectedCode, codeGeneratedTime)) {
//            Client.alert(Alert.AlertType.ERROR, "Sign Up",
//                    "Invalid verification code!", "Please try again in 2 minutes.");
//            return;
//        }

        client.sendRequest("server.controller.UserController", "loginUser",
                username, stay.isSelected());
        client.getObjectAnswer();
        client.setUsername(username);
        Client.setRunningClient(client);
        client.getMainMenu().start(client.getStage());
    }

    private boolean showVerificationDialog(String expectedCode, LocalDateTime time) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Verification Code");
        dialog.setHeaderText("A verification code has been sent to your email.");
        dialog.setContentText("Please enter the verification code:");

        return dialog.showAndWait().map(code -> {
//             Check if the code has expired (2 minutes)
            LocalDateTime currentTime = LocalDateTime.now();
            long minutesPassed = java.time.Duration.between(time, currentTime).toMinutes();
            return code.equals(expectedCode) && minutesPassed <= 2;
        }).orElse(false);
    }

    public void checkForget() {
        String currentAnswer = forgetAnswer.getText();
        client.sendRequest("server.controller.UserController", "isAnswerMatch",
                mainUsername, currentAnswer);
        if ((Boolean) client.getObjectAnswer()) {
            while (true) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Change Password");
                dialog.setHeaderText("Enter a new password:");
                dialog.setContentText("");

                Optional<String> result = dialog.showAndWait();
                if (result.isPresent()) {
                    String password = result.get();

                    if (password.equalsIgnoreCase("random")) {
                        String str = handleRandomPassword();
                        if (str == null)
                            return;
                        else {
                            client.sendRequest("server.controller.UserController", "setField",
                                    mainUsername, "password", str);
                            client.getObjectAnswer();
                        }
                        Client.alert(Alert.AlertType.INFORMATION, "Change Password",
                                "Your password has changed successfully!", "Please login.");
                        goLogin();
                        return;
                    } else if (UserController.isPasswordInvalid(password))
                        Client.alert(Alert.AlertType.ERROR, "Check Password",
                                "Invalid password!", "Password can have letters, numbers, and @#$^&%");
                    else {
                        if (!checkPasswordWeakness(password)) {
                            client.sendRequest("server.controller.UserController", "setField",
                                    mainUsername, "password", password);
                            client.getObjectAnswer();
                            Client.alert(Alert.AlertType.INFORMATION, "Change Password",
                                    "Your password has changed successfully!", "Please login.");
                            goLogin();
                            return;
                        }
                    }
                } else {
                    goLogin();
                    return;
                }
            }
        } else {
            Client.alert(Alert.AlertType.ERROR, "Security Question",
                    "Your answer is not correct!", "Please try again.");
            bringQuestion();
        }
    }

    public void exit() {
        client.saveDataAndClose();
    }
}