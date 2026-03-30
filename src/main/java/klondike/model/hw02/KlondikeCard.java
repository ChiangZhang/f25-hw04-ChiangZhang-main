package klondike.model.hw02;

import java.util.Objects;

/**
 * Represents a playing card in Klondike solitaire game.
 * Implements the Card interface with suit, value, and face-up status.
 */
public class KlondikeCard implements Card {
  private final Suit suit;
  private final Value value;
  private final boolean isFaceup;

  /**
   * Representing 4 uits of playing cards.
   */
  public enum Suit {
    CLUBS("♣", "black"),
    DIAMONDS("♢", "red"),
    HEARTS("♡", "red"),
    SPADES("♠", "black");

    private final String symbol;
    private final String color;

    Suit(String symbol, String color) {
      this.symbol = symbol;
      this.color = color;
    }

    public String getSymbol() {
      return symbol;
    }

    public String getColor() {
      return color;
    }
  }

  /**
   * Representing the value of playing cards.
   */
  public enum Value {
    ACE("A", 1),
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 11),
    QUEEN("Q", 12),
    KING("K", 13);

    private final String representation;
    private final int numericalValue;

    Value(String representation, int numericalValue) {
      this.representation = representation;
      this.numericalValue = numericalValue;
    }

    public String getRepresentation() {
      return representation;
    }

    public int getNumericalValue() {
      return numericalValue;
    }
  }


  /**
   * Constructs a new card with the specified suit and value.
   *
   * @param suit of the card
   * @param value of the card
   */
  public KlondikeCard(Suit suit, Value value, boolean isFaceUp) {
    if (suit == null) {
      throw new NullPointerException("Suit cannot be null");
    }
    if (value == null) {
      throw new NullPointerException("Value cannot be null");
    }
    this.suit = suit;
    this.value = value;
    this.isFaceup = isFaceUp;
  }


  /**
   * Returns the suit of this card.
   *
   * @return the suit of this card.
   */
  public Suit getSuit() {
    return suit;
  }

  /**
   * Returns the value of this card.
   *
   * @return the value of this card.
   */
  public Value getValue() {
    return value;
  }

  /**
   * Reutrns wether the card is face up.
   *
   * @return whetehr this card is face up
   */
  public boolean isFaceUp() {
    return isFaceup;
  }

  /**
   * Returns a new identical card that is only has a different isFaceup.
   *
   * @param faceUp status
   * @return a new card the specified face-up status
   */
  public KlondikeCard withFaceup(boolean faceUp) {
    return new KlondikeCard(this.suit, this.value, faceUp);
  }

  /**
   * Returns the color of this card.
   *
   * @return the color of this card
   */
  public String getColor() {
    return suit.getColor();
  }

  /**
   *Returns the numeric value of this card.
   *
   * @return the numeric value of this card
   */
  public int getNumericalValue() {
    return value.getNumericalValue();
  }

  /**
   * Checks if this card can be placed on top of another card according to Klondike rules.
   * Cards must be opposite color and one value lower. Only KING can be placed on null space.
   *
   * @param other the card to check again
   * @return ture if this card can be laced on the given card
   */
  public boolean canBePlacedOnTop(KlondikeCard other) {
    if (other  == null) {
      return this.value == Value.KING;
    }

    if (this.suit.getColor().equals(other.suit.getColor())) {
      return false;
    }

    return this.getNumericalValue() == other.getNumericalValue() - 1;
  }

  /**
   * Check if this card can be placed on a foundation pile with the given card.
   * Cards must be same suit and one value higher.If the file is empty, only Ace
   * can be placed on it.
   *
   * @param foundationTop the current top card of the pile.
   * @return ture if the card can be placed on the pile.
   */
  public boolean canBePlacedOnFoundation(KlondikeCard foundationTop) {
    if (foundationTop == null) {
      return this.value == Value.ACE;
    }

    return this.suit == foundationTop.suit
        && this.getNumericalValue() == foundationTop.getNumericalValue() + 1;
  }

  @Override
  public String toString() {
    return value.getRepresentation() + suit.getSymbol();
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (obj instanceof KlondikeCard) {
      KlondikeCard other = (KlondikeCard) obj;
      return this.suit == other.suit && this.value == other.value;
    }
    return false;
  }



  @Override
  public int hashCode() {
    return Objects.hash(suit, value);
  }
}