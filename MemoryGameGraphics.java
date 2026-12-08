package application;

import java.util.ArrayList;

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

public class MemoryGameGraphics extends Application {

    private ArrayList<Image> listImages;
    private ArrayList<Image> upsideDownImages;
    private ArrayList<ImageView> listImageViews;

    private Button startButton;
    private Button shuffleButton;

    // Handles all of the game rules (shuffling, matching, win detection)
    private MemoryGameLogic logic;

    // Tip: run MemoryGameLauncher to start the game. This main() is kept
    // so this file can still be run on its own.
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

        // Create ten clickable cards
        for (int i = 0; i < 10; i++) {

            ImageView imgView = new ImageView(
                upsideDownImages.get(i));

            imgView.setFitWidth(150);
            imgView.setPreserveRatio(true);

            listImageViews.add(imgView);

            final int cardIndex = i;

            // The logic decides whether the click does anything
            // (it ignores clicks before the game starts)
            imgView.setOnMouseClicked(event -> {
                logic.onCardClicked(cardIndex);
            });

            pane.add(imgView, i % 5, i / 5);
        }

        // Create the game logic now that the cards and images exist
        logic = new MemoryGameLogic(
            listImageViews, listImages, upsideDownImages);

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

    // Reveal all cards
    public void revealAllCards() {
        logic.revealAllCards();
    }

    // Hide all cards
    public void hideAllCards() {
        logic.hideAllCards();
    }

    // Shuffle the cards (also clears any progress in the current round)
    public void shuffleCards() {
        logic.shuffleCards();
    }

    // Start the game
    public void startGame() {

        // Block card clicks during the preview
        logic.setGameActive(false);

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

            // Now the player may start clicking cards
            logic.setGameActive(true);

            startButton.setDisable(false);
            shuffleButton.setDisable(false);
        });

        pause.play();
    }
}
