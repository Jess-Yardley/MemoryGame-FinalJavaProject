package memorygame.logic;

/**
 * One step of the shuffle: the cards in slot positionA and positionB trade places.
 * Positions are slot indexes 0..4, left to right on screen.
 */
public record Swap(int positionA, int positionB) { }
