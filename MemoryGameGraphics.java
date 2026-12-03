package application;

import java.util.ArrayList;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class MemoryCardGraphics extends Application {

    private ArrayList<Image> listImages;
    private ArrayList<Image> upsideDownImages;
    private ArrayList<ImageView> listImageViews;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        listImages = new ArrayList<Image>();
        upsideDownImages = new ArrayList<Image>();
        listImageViews = new ArrayList<ImageView>();

        // Load face-up card images
        listImages.add(new Image("5_card.png"));
        listImages.add(new Image("6_card.png"));
        listImages.add(new Image("9_card.png"));
        listImages.add(new Image("Ace_card.png"));
        listImages.add(new Image("Jack_card.png"));

        // Load face-down card images
        for (int i = 1; i <= 10; i++) {
            upsideDownImages.add(new Image(
                "Upside_Down_Card" + i + ".png"));
        }

        // Create the grid
        GridPane pane = new GridPane();

        pane.setHgap(15);
        pane.setVgap(15);
        pane.setAlignment(Pos.CENTER);

        // Create and display ten cards
        for (int i = 0; i < 10; i++) {

            ImageView imgView = new ImageView(
                upsideDownImages.get(i));

            imgView.setFitWidth(150);
            imgView.setPreserveRatio(true);

            listImageViews.add(imgView);

            // Store the index of the card
            final int cardIndex = i;

            // Make the card clickable
            imgView.setOnMouseClicked(event -> {
                flipCard(cardIndex);
            });

            // Add the card to the grid
            pane.add(imgView, i % 5, i / 5);
        }

        Scene scene = new Scene(pane, 1500, 600);

        primaryStage.setTitle("Memory Card Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void flipCard(int cardIndex) {

        ImageView card = listImageViews.get(cardIndex);

        if (card.getImage() == upsideDownImages.get(cardIndex)) {

            card.setImage(listImages.get(cardIndex % 5));

        } else {

            card.setImage(upsideDownImages.get(cardIndex));
        }
    }
}
