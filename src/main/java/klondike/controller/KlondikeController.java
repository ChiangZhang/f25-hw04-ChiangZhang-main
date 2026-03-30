package klondike.controller;

import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;

/**
 * Interface for controlling a game of Klondike.
 */
public interface KlondikeController {
  /**
   * Plays a new game of Klondike using the provided model, deck, and game parameters.
   *
   * @param model the game model
   * @param deck the deck of cards
   * @param shuffle whether to shuffle the deck
   * @param numPiles number of cascade piles
   * @param numDraw number of visible draw cards
   * @param <C> the type of card
   * @throws IllegalArgumentException if model is null
   * @throws IllegalStateException if controller cannot receive input or transmit output
   */
  <C extends Card> void playGame(KlondikeModel<C> model, List<C> deck,
                                 boolean shuffle, int numPiles, int numDraw)
      throws IllegalArgumentException, IllegalStateException;
}
