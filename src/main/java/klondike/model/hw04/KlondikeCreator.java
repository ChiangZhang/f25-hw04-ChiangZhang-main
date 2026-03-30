package klondike.model.hw04;

import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;

/**
 * Factory class for creating different variants of Klondike models.
 * Provides a factory method to create model instances based on game type.
 */
public class KlondikeCreator {

  /**
   * Enum representing the different types of Klondike games available.
   */
  public enum GameType {
    /**
     * Basic Klondike solitaire with standard rules.
     */
    BASIC,

    /**
     * Whitehead Klondike with modified rules.
     * - All cascade cards are face-up
     * - Builds must be same color (red on red, black on black)
     * - Multi-card moves must be same suit runs
     * - Any card can be placed on empty cascade pile
     */
    WHITEHEAD
  }

  /**
   * Creates a new Klondike model instance based on the specified game type.
   *
   * @param type the type of Klondike game to create
   * @return a new instance of the appropriate Klondike model
   * @throws IllegalArgumentException if the game type is null
   */
  public static KlondikeModel<Card> create(GameType type) {
    if (type == null) {
      throw new IllegalArgumentException("Game type cannot be null");
    }

    switch (type) {
      case BASIC:
        return new BasicKlondike();
      case WHITEHEAD:
        return new WhiteheadKlondike();
      default:
        throw new IllegalArgumentException("Unknown game type: " + type);
    }
  }
}
