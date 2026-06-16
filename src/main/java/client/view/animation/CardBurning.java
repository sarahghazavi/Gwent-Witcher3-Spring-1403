package client.view.animation;

import client.view.CardNode;
import javafx.animation.Transition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.Objects;

public class CardBurning extends Transition {
    private final ImageView imageView;

    public CardBurning(CardNode card) {
        setCycleDuration(Duration.millis(1500));
        setCycleCount(1);

        imageView = new ImageView(new Image(Objects.requireNonNull(getClass().
                getResource("/Images/icons/anim_scorch.png")).toExternalForm()));
        imageView.setFitHeight(70);
        imageView.setFitWidth(45);
        card.getChildren().add(imageView);
    }

    public ImageView getImageView() {
        return imageView;
    }

    @Override
    protected void interpolate(double v) {
    }
}