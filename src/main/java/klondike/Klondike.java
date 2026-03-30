package klondike;

import java.io.InputStreamReader;
import java.util.List;
import klondike.controller.KlondikeController;
import klondike.controller.KlondikeTextualController;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeCard;
import klondike.model.hw02.KlondikeModel;
import klondike.model.hw04.KlondikeCreator;
import klondike.view.KlondikeTextualView;
import klondike.view.TextualView;

/**
 * Main class for running Klondike solitaire games.
 * Supports both basic and Whitehead variants through command-line arguments.
 *
 * <p>Usage:
 * - basic [numPiles] [numDraw] - starts a basic Klondike game
 * - whitehead [numPiles] [numDraw] - starts a Whitehead Klondike game
 *
 * <p>Default values: 7 piles, 3 draw cards
 */
public final class Klondike {

  /**
   * Main method that parses command-line arguments and starts the appropriate game.
   *
   * @param args command-line arguments
   *             args[0]: game type ("basic" or "whitehead")
   *             args[1]: number of cascade piles (optional, default: 7)
   *             args[2]: number of draw cards (optional, default: 3)
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      throw new IllegalArgumentException("Must specify game type: 'basic' or 'whitehead'");
    }

    String gameTypeStr = args[0].toLowerCase();
    KlondikeCreator.GameType gameType;

    switch (gameTypeStr) {
      case "basic":
        gameType = KlondikeCreator.GameType.BASIC;
        break;
      case "whitehead":
        gameType = KlondikeCreator.GameType.WHITEHEAD;
        break;
      default:
        throw new IllegalArgumentException(
            "Invalid game type: '" + gameTypeStr + "'. Must be 'basic' or 'whitehead'");
    }

    int numPiles = 7;
    int numDraw = 3;

    if (args.length >= 2) {
      try {
        numPiles = Integer.parseInt(args[1]);
      } catch (NumberFormatException e) {
        // Invalid number format
      }
    }

    if (args.length >= 3) {
      try {
        numDraw = Integer.parseInt(args[2]);
      } catch (NumberFormatException e) {
        // Invalid number format
      }
    }

    if (numPiles <= 0 || numDraw <= 0) {
      numPiles = 7;
      numDraw = 3;
    }


    try {
      KlondikeModel<Card> model = KlondikeCreator.create(gameType);

      List<Card> deck = model.createNewDeck();
      KlondikeController controller = new KlondikeTextualController(
          new InputStreamReader(System.in), System.out);
      controller.playGame(model, deck, true, numPiles, numDraw);
    } catch (IllegalStateException e) {
      // Not crash the program
    } catch (Exception e) {
      System.err.println("Error starting game: " + e.getMessage());
      System.exit(1);
    }
  }
}


