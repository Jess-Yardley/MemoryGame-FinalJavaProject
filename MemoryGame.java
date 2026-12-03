package memorygame.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Pure game logic for the 5-card "follow the card" memory game.
 * Contains no graphics or JavaFX code.
 *
 * Round flow (UI calls the methods, logic calls back the listener):
 *   1. startRound()               -> onRoundStarted(cards, targetPosition)
 *   2. endMemorizePhase()         -> onCardsHidden()
 *   3. startShuffle()             -> onShuffle(swaps)
 *   4. shuffleAnimationFinished() -> onWaitingForGuess()
 *   5. guess(position)            -> onGuessResult(...), onScoreChanged(...)
 *
 * Timing (how long to show cards, animation speed) is deliberately left to the UI.
 */
public class MemoryGame {

    public static final int CARD_COUNT = 5;
    public static final int DEFAULT_SWAP_COUNT = 8;

    private final Random random;
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();

    private final List<Card> slots = new ArrayList<>(CARD_COUNT); // card at each position
    private Card targetCard;
    private GamePhase phase = GamePhase.IDLE;

    private int swapCount = DEFAULT_SWAP_COUNT;
    private int correctGuesses = 0;
    private int roundsPlayed = 0;

    public MemoryGame() {
        this(new Random());
    }

    /** Pass a seeded Random for repeatable games (useful for testing). */
    public MemoryGame(Random random) {
        this.random = random;
    }

    // ---------------------------------------------------------------- listeners

    public void addListener(GameListener listener) { listeners.add(listener); }

    public void removeListener(GameListener listener) { listeners.remove(listener); }

    // ---------------------------------------------------------------- settings

    /** Number of swaps per shuffle. More swaps = harder. Applies from the next shuffle. */
    public void setSwapCount(int swapCount) {
        if (swapCount < 1) throw new IllegalArgumentException("swapCount must be >= 1");
        this.swapCount = swapCount;
    }

    public int getSwapCount() { return swapCount; }

    // ---------------------------------------------------------------- round flow

    /** Deals 5 different cards, picks one as the target. Allowed from IDLE or ROUND_OVER. */
    public void startRound() {
        requirePhase("startRound", GamePhase.IDLE, GamePhase.ROUND_OVER);

        List<Card> deck = new ArrayList<>();
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                deck.add(new Card(r, s));
            }
        }
        Collections.shuffle(deck, random);

        slots.clear();
        slots.addAll(deck.subList(0, CARD_COUNT));
        targetCard = slots.get(random.nextInt(CARD_COUNT));
        phase = GamePhase.MEMORIZE;

        for (GameListener l : listeners) l.onRoundStarted(getCards(), getTargetPosition());
    }

    /** Call when the memorise time is up. Cards should now be flipped face down. */
    public void endMemorizePhase() {
        requirePhase("endMemorizePhase", GamePhase.MEMORIZE);
        phase = GamePhase.HIDDEN;
        for (GameListener l : listeners) l.onCardsHidden();
    }

    /**
     * Shuffles the cards. The internal order is updated immediately; the listener is
     * given the swaps so it can animate them in order.
     */
    public void startShuffle() {
        requirePhase("startShuffle", GamePhase.HIDDEN);

        List<Swap> swaps = new ArrayList<>(swapCount);
        Swap previous = null;
        while (swaps.size() < swapCount) {
            int a = random.nextInt(CARD_COUNT);
            int b = random.nextInt(CARD_COUNT);
            if (a == b) continue;                       // must be two different slots
            Swap swap = new Swap(a, b);
            if (previous != null && sameSlots(previous, swap)) continue; // don't undo last swap
            Collections.swap(slots, a, b);
            swaps.add(swap);
            previous = swap;
        }

        phase = GamePhase.SHUFFLING;
        List<Swap> readOnly = Collections.unmodifiableList(swaps);
        for (GameListener l : listeners) l.onShuffle(readOnly);
    }

    /** UI calls this when the shuffle animation has finished. */
    public void shuffleAnimationFinished() {
        requirePhase("shuffleAnimationFinished", GamePhase.SHUFFLING);
        phase = GamePhase.GUESSING;
        for (GameListener l : listeners) l.onWaitingForGuess();
    }

    /**
     * Player picks a slot (0..4, left to right).
     * @return true if that slot holds the target card
     */
    public boolean guess(int position) {
        requirePhase("guess", GamePhase.GUESSING);
        if (position < 0 || position >= CARD_COUNT) {
            throw new IllegalArgumentException("position must be 0.." + (CARD_COUNT - 1));
        }

        int correctPosition = getTargetPosition();
        boolean correct = position == correctPosition;

        roundsPlayed++;
        if (correct) correctGuesses++;
        phase = GamePhase.ROUND_OVER;

        for (GameListener l : listeners) {
            l.onGuessResult(correct, position, correctPosition);
            l.onScoreChanged(correctGuesses, roundsPlayed);
        }
        return correct;
    }

    /** Resets the score and returns to IDLE. */
    public void reset() {
        slots.clear();
        targetCard = null;
        correctGuesses = 0;
        roundsPlayed = 0;
        phase = GamePhase.IDLE;
        for (GameListener l : listeners) l.onScoreChanged(0, 0);
    }

    // ---------------------------------------------------------------- queries

    public GamePhase getPhase() { return phase; }

    /** Cards in their current slot order (index 0 = leftmost). Read-only copy. */
    public List<Card> getCards() { return List.copyOf(slots); }

    public Card getTargetCard() { return targetCard; }

    /** Current slot index of the target card, or -1 if no round is active. */
    public int getTargetPosition() {
        return targetCard == null ? -1 : slots.indexOf(targetCard);
    }

    public int getCorrectGuesses() { return correctGuesses; }

    public int getRoundsPlayed() { return roundsPlayed; }

    // ---------------------------------------------------------------- helpers

    private static boolean sameSlots(Swap x, Swap y) {
        return (x.positionA() == y.positionA() && x.positionB() == y.positionB())
            || (x.positionA() == y.positionB() && x.positionB() == y.positionA());
    }

    private void requirePhase(String action, GamePhase... allowed) {
        for (GamePhase p : allowed) {
            if (phase == p) return;
        }
        throw new IllegalStateException(action + "() not allowed during phase " + phase);
    }
}
