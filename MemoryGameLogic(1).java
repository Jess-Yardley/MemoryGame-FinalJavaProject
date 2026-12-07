package application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * Game logic for the 10-card (5 pair) memory matching game.
 *
 * This class does NOT build any graphics. It receives the ImageViews and
 * images that the graphics class already created, and it decides which
 * image each card should currently show.
 */
public class MemoryGameLogic {

    // How many pairs are in the game (5 pairs = 10 cards)
    private static final int NUM_PAIRS = 5;
    private static final int NUM_CARDS = NUM_PAIRS * 2;

    // How long (in seconds) a mismatched pair stays visible before flipping back
    private static final double MISMATCH_DELAY_SECONDS = 1.0;

    // ---- References to the graphics objects (owned by the graphics class) ----
    private final ArrayList<ImageView> cardViews;       // the 10 clickable cards
    private final ArrayList<Image> faceImages;          // the 5 face-up images
    private final ArrayList<Image> backImages;          // the 10 face-down images

    // ---- Game state ----

    // cardValues[i] = which face image (0-4) card position i hides.
    // Each value 0-4 appears exactly twice, in a shuffled order.
    private final int[] cardValues = new int[NUM_CARDS];

    // faceUp[i] = true while card i is showing its face
    private final boolean[] faceUp = new boolean[NUM_CARDS];

    // matched[i] = true once card i has been successfully paired (stays face-up)
    private final boolean[] matched = new boolean[NUM_CARDS];

    // Index of the first and second card flipped in the current turn (-1 = none yet)
    private int firstCard = -1;
    private int secondCard = -1;

    // While true, clicks are ignored (used while a mismatched pair is showing)
    private boolean inputLocked = false;

    private int matchesFound = 0;
    private int moves = 0;   // one move = one pair of cards turned over

    // Timer used to flip a mismatched pair back down; kept so reset can cancel it
    private PauseTransition mismatchTimer;

    // Optional code to run when the player wins (e.g. show a "You win!" message)
    private Runnable onWin;

    /**
     * Creates the game logic and starts the first game.
     *
     * @param cardViews  the 10 ImageViews, in board order (index 0-9)
     * @param faceImages the 5 face-up images
     * @param backImages the 10 face-down images (one per card position)
     */
    public MemoryGameLogic(ArrayList<ImageView> cardViews,
                           ArrayList<Image> faceImages,
                           ArrayList<Image> backImages) {
        this.cardViews = cardViews;
        this.faceImages = faceImages;
        this.backImages = backImages;
        showCardsFaceUp();   // the game opens with every card face-up
    }

    /**
     * Called every time the player clicks a card.
     * This replaces the graphics class's old flipCard(...) call.
     */
    public void onCardClicked(int index) {

        // Ignore the click if:
        //  - we are waiting for a mismatched pair to flip back,
        //  - this card is already matched,
        //  - this card is already face-up (can't pick the same card twice).
        if (inputLocked || matched[index] || faceUp[index]) {
            return;
        }

        // Turn the clicked card face-up
        showFace(index);

        if (firstCard == -1) {
            // This is the first card of the turn; just remember it and wait
            firstCard = index;
            return;
        }

        // This is the second card of the turn
        secondCard = index;
        moves++;

        // Compare the hidden values of the two cards
        if (cardValues[firstCard] == cardValues[secondCard]) {
            handleMatch();
        } else {
            handleMismatch();
        }
    }

    /** The two chosen cards match: they stay face-up for the rest of the game. */
    private void handleMatch() {
        matched[firstCard] = true;
        matched[secondCard] = true;
        matchesFound++;

        // Start a fresh turn
        firstCard = -1;
        secondCard = -1;

        // All pairs found? The game is won.
        if (matchesFound == NUM_PAIRS) {
            System.out.println("You won in " + moves + " moves!");
            if (onWin != null) {
                onWin.run();
            }
        }
    }

    /**
     * The two chosen cards do not match. Lock input so the player can't flip
     * a third card, wait briefly so they can see both cards, then flip them
     * back face-down and unlock.
     */
    private void handleMismatch() {
        inputLocked = true;

        // Copy the indexes: firstCard/secondCard are cleared right away so a
        // later reset can't make this delayed code use wrong values.
        final int a = firstCard;
        final int b = secondCard;
        firstCard = -1;
        secondCard = -1;

        mismatchTimer = new PauseTransition(Duration.seconds(MISMATCH_DELAY_SECONDS));
        mismatchTimer.setOnFinished(event -> {
            showBack(a);
            showBack(b);
            inputLocked = false;
        });
        mismatchTimer.play();
    }

    /**
     * Sets up the opening screen: all 10 cards face-up (in a fixed order so the
     * player can look at them) and clicking is disabled. Clicking is enabled
     * once the player presses the Shuffle button, which calls resetGame().
     */
    private void showCardsFaceUp() {

        // Stop any pending flip-back timer
        if (mismatchTimer != null) {
            mismatchTimer.stop();
        }

        // Unshuffled order: 0,1,2,3,4,0,1,2,3,4 (each face appears twice)
        for (int i = 0; i < NUM_CARDS; i++) {
            cardValues[i] = i % NUM_PAIRS;
            matched[i] = false;
            showFace(i);   // also marks the card as face-up
        }

        firstCard = -1;
        secondCard = -1;
        matchesFound = 0;
        moves = 0;
        inputLocked = true;   // no matching allowed until Shuffle is pressed
    }

    /**
     * Starts a new game: stops any pending flip-back, shuffles the cards,
     * turns everything face-down, and clears the score/state.
     * The Shuffle button calls this, both to start the first game and to
     * restart at any time.
     */
    public void resetGame() {

        // Cancel a pending flip-back from the previous game, if any
        if (mismatchTimer != null) {
            mismatchTimer.stop();
        }

        // Build the list 0,0,1,1,2,2,3,3,4,4 and shuffle it.
        // The shuffled order decides which face is hidden at each position.
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < NUM_PAIRS; i++) {
            values.add(i);
            values.add(i);
        }
        Collections.shuffle(values);

        // Copy the shuffled values into the array and reset per-card state
        for (int i = 0; i < NUM_CARDS; i++) {
            cardValues[i] = values.get(i);
            faceUp[i] = false;
            matched[i] = false;
            showBack(i);   // make sure every card starts face-down
        }

        firstCard = -1;
        secondCard = -1;
        matchesFound = 0;
        moves = 0;
        inputLocked = false;
    }

    // ---- Small helpers that change what a card looks like ----

    /** Shows the face image for this card's hidden value. */
    private void showFace(int index) {
        cardViews.get(index).setImage(faceImages.get(cardValues[index]));
        faceUp[index] = true;
    }

    /** Shows this card's face-down image. */
    private void showBack(int index) {
        cardViews.get(index).setImage(backImages.get(index));
        faceUp[index] = false;
    }

    // ---- Optional getters / hooks for the graphics side ----

    public int getMoves() {
        return moves;
    }

    public boolean isGameWon() {
        return matchesFound == NUM_PAIRS;
    }

    /** Lets the graphics class register something to run when the game is won. */
    public void setOnWin(Runnable onWin) {
        this.onWin = onWin;
    }
}
