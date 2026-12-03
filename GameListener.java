package memorygame.logic;

import java.util.List;

/**
 * The ONLY thing the graphics code must implement to talk to the game logic.
 * All methods are optional (default no-op), so the UI overrides only what it needs.
 *
 * Callbacks happen on whatever thread called the MemoryGame method. With JavaFX
 * that will normally be the FX Application Thread, which is what you want.
 */
public interface GameListener {

    /** New round: show these cards face up, highlight the one at targetPosition. */
    default void onRoundStarted(List<Card> cards, int targetPosition) { }

    /** Memorise time is over: flip all cards face down. */
    default void onCardsHidden() { }

    /**
     * Animate these swaps in order. When the animation finishes, the UI must call
     * game.shuffleAnimationFinished() so the game accepts guesses.
     */
    default void onShuffle(List<Swap> swaps) { }

    /** Shuffle is complete and the game is waiting for guess(). */
    default void onWaitingForGuess() { }

    /**
     * Result of the player's guess. Reveal the cards (use game.getCards()) and
     * highlight guessedPosition vs correctPosition.
     */
    default void onGuessResult(boolean correct, int guessedPosition, int correctPosition) { }

    /** Score changed (fired after every guess). */
    default void onScoreChanged(int correctGuesses, int roundsPlayed) { }
}
