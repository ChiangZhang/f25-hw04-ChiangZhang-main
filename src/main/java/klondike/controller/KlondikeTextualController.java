package klondike.controller;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;
import klondike.view.KlondikeTextualView;
import klondike.view.TextualView;

/**
 * Textual controller for Klondike solitaire game.
 * Handles user input and game flow.
 */
public class KlondikeTextualController implements KlondikeController {
  private final Readable readable;
  private final Appendable appendable;

  /**
   * Constructs a textual controller with the given input and output.
   *
   * @param rd the input source
   * @param ap the output destination
   * @throws IllegalArgumentException if either parameter is null
   */
  public KlondikeTextualController(Readable rd, Appendable ap) throws IllegalArgumentException {
    if (rd == null || ap == null) {
      throw new IllegalArgumentException("Readable and Appendable cannot be null");
    }
    this.readable = rd;
    this.appendable = ap;
  }

  @Override
  public <C extends Card> void playGame(KlondikeModel<C> model, List<C> deck,
                                        boolean shuffle, int numPiles, int numDraw) {
    if (model == null) {
      throw new IllegalArgumentException("Model cannot be null");
    }

    try {
      model.startGame(deck, shuffle, numPiles, numDraw);
    } catch (Exception e) {
      throw new IllegalStateException("Could not start game: " + e.getMessage());
    }

    Scanner scanner = new Scanner(readable);
    TextualView view = new KlondikeTextualView(model, appendable);

    try {
      renderGameState(view, model);

      while (!model.isGameOver()) {
        if (!scanner.hasNext()) {
          throw new IllegalStateException("Ran out of input");
        }

        String input = scanner.next();

        if ("q".equalsIgnoreCase(input)) {
          handleQuit(model, view);
          return;
        }

        try {
          boolean commandProcessed = processCommand(input, scanner, model);
          if (commandProcessed) {
            if (model.isGameOver()) {
              break;
            }
            renderGameState(view, model);
          }
        } catch (QuitException e) {
          handleQuit(model, view);
          return;
        } catch (IllegalArgumentException | IllegalStateException e) {
          appendable.append("Invalid move. Play again.\n");
        }
      }

      if (model.isGameOver()) {
        renderGameState(view, model);
        if (isGameWon(model)) {
          appendable.append("You win!\n");
        } else {
          appendable.append("Game over. Score: ").append(
              String.valueOf(model.getScore())).append("\n");
        }
      }

    } catch (IOException e) {
      throw new IllegalStateException("Error reading input or writing output", e);
    }
  }

  /**
   * Renders the current game state.
   */
  private <C extends Card> void renderGameState(TextualView view, KlondikeModel<C> model)
      throws IOException {
    view.render();
    appendable.append("\n");
    appendable.append("Score: ").append(String.valueOf(model.getScore())).append("\n");
  }

  /**
   * Custom exception to handle quit during command processing.
   */
  private static class QuitException extends Exception {
    public QuitException(String message) {
      super(message);
    }
  }

  private <C extends Card> boolean processCommand(
      String command, Scanner scanner, KlondikeModel<C> model) throws IOException, QuitException {

    if (!isValidCommand(command)) {
      appendable.append("Invalid move. Play again.\n");
      return false;
    }

    switch (command.toLowerCase()) {
      case "mpp":
        return processMovePile(scanner, model);
      case "md":
        return processMoveDraw(scanner, model);
      case "mpf":
        return processMoveToFoundation(scanner, model);
      case "mdf":
        return processMoveDrawToFoundation(scanner, model);
      case "dd":
        return processDiscardDraw(model);
      default:
        throw new IllegalStateException("Unknown command: " + command);
    }
  }

  /**
   * Checks if the command is valid.
   */
  private boolean isValidCommand(String command) {
    String cmd = command.toLowerCase();
    return cmd.equals("mpp") || cmd.equals("md") || cmd.equals("mpf")
        || cmd.equals("mdf") || cmd.equals("dd");
  }

  private <C extends Card> boolean processMovePile(Scanner scanner, KlondikeModel<C> model)
      throws IOException, QuitException {
    int srcPile = readNumber(scanner, "source pile");
    int numCards = readNumber(scanner, "number of cards");
    int destPile = readNumber(scanner, "destination pile");
    model.movePile(srcPile - 1, numCards, destPile - 1);
    return true;
  }

  private <C extends Card> boolean processMoveDraw(Scanner scanner, KlondikeModel<C> model)
      throws IOException, QuitException {
    int destPile = readNumber(scanner, "destination pile");
    model.moveDraw(destPile - 1);
    return true;
  }

  private <C extends Card> boolean processMoveToFoundation(Scanner scanner, KlondikeModel<C> model)
      throws IOException, QuitException {
    int srcPile = readNumber(scanner, "source pile");
    int foundation = readNumber(scanner, "foundation pile");
    model.moveToFoundation(srcPile - 1, foundation - 1);
    return true;
  }

  private <C extends Card> boolean processMoveDrawToFoundation(
      Scanner scanner, KlondikeModel<C> model) throws IOException, QuitException {
    int foundation = readNumber(scanner, "foundation pile");
    model.moveDrawToFoundation(foundation - 1);
    return true;
  }

  private <C extends Card> boolean processDiscardDraw(KlondikeModel<C> model) {
    model.discardDraw();
    return true;
  }

  private int readNumber(Scanner scanner, String fieldName) throws IOException, QuitException {
    while (scanner.hasNext()) {
      String token = scanner.next();

      if ("q".equalsIgnoreCase(token)) {
        throw new QuitException("User quit");
      }

      try {
        int value = Integer.parseInt(token);
        if (value >= 0) {
          return value;
        }
      } catch (NumberFormatException e) {
        // ignore and retry reading this number
      }
    }
    throw new IOException("No more input available");
  }

  private <C extends Card> void handleQuit(KlondikeModel<C> model, TextualView view)
      throws IOException {
    appendable.append("Game quit!\n");
    appendable.append("State of game when quit:\n");
    view.render();
    appendable.append("\n");
    appendable.append("Score: ").append(String.valueOf(model.getScore())).append("\n");
  }

  private <C extends Card> boolean isGameWon(KlondikeModel<C> model) {
    int numFoundations = model.getNumFoundations();
    for (int i = 0; i < numFoundations; i++) {
      try {
        if (model.getCardAt(i) == null) {
          return false;
        }
      } catch (Exception e) {
        return false;
      }
    }
    return true;
  }
}