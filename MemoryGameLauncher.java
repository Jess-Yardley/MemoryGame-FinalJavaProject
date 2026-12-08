package application;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * *** RUN THIS FILE TO START THE GAME ***
 *
 * Project files:
 *   MemoryGameLauncher.java  - the file you run (this one)
 *   MemoryGameGraphics.java  - builds the window, cards and buttons
 *   MemoryGameLogic.java     - the game rules (shuffle, matching, winning)
 */
public class MemoryGameLauncher extends Application {

    public static void main(String[] args) {
        // Starts JavaFX, which then calls start(...) below
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Hand the window over to the graphics class, which builds the
        // game screen and connects it to the game logic
        new MemoryGameGraphics().start(primaryStage);
    }
}
