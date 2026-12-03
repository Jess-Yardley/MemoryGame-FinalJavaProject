package memorygame.logic;

/**
 * An immutable playing card. The graphics code can use rank() and suit()
 * to decide which image to show (e.g. "KING_SPADES.png").
 */
public record Card(Rank rank, Suit suit) {
    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol();
    }
}
