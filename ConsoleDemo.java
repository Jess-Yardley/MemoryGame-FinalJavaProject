package memorygame.logic;

import java.util.List;
import java.util.Scanner;

/**
 * Text-only demo to prove the logic works without any graphics.
 * It also shows how a UI plugs in: implement GameListener, call the game methods.
 */
public class ConsoleDemo {
    public static void main(String[] args) {
        MemoryGame game = new MemoryGame();
        Scanner in = new Scanner(System.in);

        game.addListener(new GameListener() {
            @Override public void onRoundStarted(List<Card> cards, int target) {
                System.out.println("Cards: " + cards);
                System.out.println("Remember: " + cards.get(target) + " (slot " + target + ")");
            }
            @Override public void onCardsHidden() { System.out.println("Cards flipped face down."); }
            @Override public void onShuffle(List<Swap> swaps) {
                for (Swap s : swaps) System.out.println("  swap " + s.positionA() + " <-> " + s.positionB());
            }
            @Override public void onGuessResult(boolean ok, int guessed, int correct) {
                System.out.println(ok ? "Correct!" : "Wrong, it was slot " + correct);
                System.out.println("Final order: " + game.getCards());
            }
            @Override public void onScoreChanged(int right, int rounds) {
                System.out.println("Score: " + right + "/" + rounds);
            }
        });

        boolean playing = true;
        while (playing) {
            game.startRound();
            game.endMemorizePhase();   // a real UI waits a few seconds first
            game.startShuffle();
            game.shuffleAnimationFinished(); // a real UI calls this after animating
            System.out.print("Which slot (0-4)? ");
            game.guess(in.nextInt());
            System.out.print("Again? (y/n) ");
            playing = in.next().equalsIgnoreCase("y");
        }
    }
}
