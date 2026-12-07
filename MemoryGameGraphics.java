package application;

import java.util.ArrayList;
import java.util.Collections;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MemoryCardGraphics extends Application {

    private ArrayList<Image> listImages;
    private ArrayList<Image> upsideDownImages;
    private ArrayList<ImageView> listImageViews;
    private ArrayList<Image> deck;

    private Button startButton;
    private Button shuffleButton;

    private boolean gameStarted = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        listImages = new ArrayList<Image>();
        upsideDownImages = new ArrayList<Image>();
        listImageViews = new ArrayList<ImageView>();
        deck = new ArrayList<Image>();

        // Load face-up card images
        listImages.add(new Image("5_card.png"));
        listImages.add(new Image("6_card.png"));
        listImages.add(new Image("9_card.png"));
        listImages.add(new Image("Ace_card.png"));
        listImages.add(new Image("Jack_card.png"));

        // Create five matching pairs
        deck.addAll(listImages);
        deck.addAll(listImages);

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

        // Create ten clickable cards
        for (int i = 0; i < 10; i++) {

            ImageView imgView = new ImageView(
                upsideDownImages.get(i));

            imgView.setFitWidth(150);
            imgView.setPreserveRatio(true);

            listImageViews.add(imgView);

            final int cardIndex = i;

            imgView.setOnMouseClicked(event -> {
                if (gameStarted) {
                    flipCard(cardIndex);
                }
            });

            pane.add(imgView, i % 5, i / 5);
        }

        // Create buttons
        startButton = new Button("Start Game");
        shuffleButton = new Button("Shuffle");

        startButton.setOnAction(event -> startGame());
        shuffleButton.setOnAction(event -> shuffleCards());

        // Arrange buttons horizontally
        HBox buttons = new HBox(20);
        buttons.getChildren().addAll(
            startButton, shuffleButton);
        buttons.setAlignment(Pos.CENTER);

        // Arrange grid and buttons vertically
        VBox mainPane = new VBox(25);
        mainPane.getChildren().addAll(pane, buttons);
        mainPane.setAlignment(Pos.CENTER);

        Scene scene = new Scene(mainPane, 1500, 600);

        primaryStage.setTitle("Memory Card Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Flip an individual card
    public void flipCard(int cardIndex) {

        ImageView card = listImageViews.get(cardIndex);

        if (card.getImage() == upsideDownImages.get(cardIndex)) {
            card.setImage(deck.get(cardIndex));
        } else {
            card.setImage(upsideDownImages.get(cardIndex));
        }
    }

    // Reveal all cards
    public void revealAllCards() {

        for (int i = 0; i < listImageViews.size(); i++) {
            listImageViews.get(i).setImage(deck.get(i));
        }
    }

    // Hide all cards
    public void hideAllCards() {

        for (int i = 0; i < listImageViews.size(); i++) {
            listImageViews.get(i).setImage(
                upsideDownImages.get(i));
        }
    }

    // Shuffle the cards
    public void shuffleCards() {

        hideAllCards();

        Collections.shuffle(deck);
    }

    // Start the game
    public void startGame() {

        gameStarted = false;

        startButton.setDisable(true);
        shuffleButton.setDisable(true);

        // Shuffle before revealing the cards
        shuffleCards();

        // Reveal all cards
        revealAllCards();

        // Give the player three seconds to memorize
        PauseTransition pause =
            new PauseTransition(Duration.seconds(3));

        pause.setOnFinished(event -> {

            // Hide cards without shuffling again
            hideAllCards();

            gameStarted = true;

            startButton.setDisable(false);
            shuffleButton.setDisable(false);
        });

        pause.play();
    }
}
