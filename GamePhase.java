package memorygame.logic;

public enum GamePhase {
    /** No round running yet (or the last one is over). Call startRound(). */
    IDLE,
    /** Cards are face up and the target card is highlighted. Player memorises it. */
    MEMORIZE,
    /** Cards have been turned face down. Waiting for startShuffle(). */
    HIDDEN,
    /** Shuffle swaps have been issued; UI is animating them. */
    SHUFFLING,
    /** Animation done. Waiting for the player to pick a slot via guess(). */
    GUESSING,
    /** Player guessed; result has been reported. */
    ROUND_OVER
}
