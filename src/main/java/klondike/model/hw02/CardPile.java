package klondike.model.hw02;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a pile of card in the Klondike game.This can be used for
 * cascade, foundation, or the draw pile.
 */
public class CardPile {
  private final List<KlondikeCard> cards;
  private final PileType type;

  /**
   * Types of card piles in Klondike solitaire.
   */
  public enum PileType {
    CASCADE,
    FOUNDATION,
    DRAW
  }


  /**
   * Constructs an empty card pile of the specified type.
   *
   * @param type the type of the pile
   */
  public CardPile(PileType type) {
    this.cards = new ArrayList<>();
    if (type == null) {
      throw new IllegalArgumentException("type must not be null");
    }
    this.type = type;
  }

  /**
   * Constructs a card pile with the given type and cards.
   *
   * @param cards the initial cards in the pile
   * @param type the tyep of the pile
   */
  public CardPile(List<KlondikeCard> cards, PileType type) {
    if (cards == null) {
      throw new IllegalArgumentException("cards must not be null");
    }
    this.cards = new ArrayList<>(cards);
    if (type == null) {
      throw new IllegalArgumentException("type must not be null");
    }
    this.type = type;
  }

  /**
   * Returns the type of this pile.
   *
   * @return the pile type
   */
  public PileType getType() {
    return this.type;
  }

  /**
   * Returns the number of the pile.
   *
   * @return the number of cards
   */
  public int getSize() {
    return cards.size();
  }

  /**
   * Return whether pile is empty.
   *
   * @return true if the pile is emptu
   */
  public boolean isEmpty() {
    return cards.isEmpty();
  }

  /**
   * Returns the card at the specified place of the pile.
   * Position 0 is the bottom of the pile.
   *
   * @param index the position of the card
   * @return card the card at the specified poistion
   * @throws IllegalArgumentException if the list is null or contains null cards
   */
  public KlondikeCard getCardAt(int index) {
    if (index < 0 || index >= cards.size()) {
      throw new IndexOutOfBoundsException("Invalid card position: " + index);
    }
    return cards.get(index);
  }

  /**
   * Return the top card of the pile.
   *
   * @reutrn the top card, return null if empty
   */
  public KlondikeCard getTopCard() {
    if (cards.isEmpty()) {
      return null;
    }
    return cards.get(cards.size() - 1);
  }

  /**
   * Adds a card to the top of the pile.
   *
   * @param card the card to add
   * @throw IllegalArgumentException if the card is null
   */
  public void addCard(KlondikeCard card) {
    if (card == null) {
      throw new IllegalArgumentException("card must not be null");
    }
    cards.add(card);
  }

  /**
   * Adds multiple cards to the top of the pile.
   *
   * @param cardsToAdd the cards to add
   * @throws IllegalArgumentException if the list is null or contains null cards
   */
  public void addCards(List<KlondikeCard> cardsToAdd) {
    if (cardsToAdd == null || cardsToAdd.contains(null)) {
      throw new IllegalArgumentException("Cards list cannot be null or contain null elements");
    }
    cards.addAll(cardsToAdd);
  }

  /**
   * Adds a card to the bottom of the pile.
   *
   * @param card the card to add to the bottom
   * @throws IllegalArgumentException if the card is null
   */
  public void addCardToBottom(KlondikeCard card) {
    if (card == null) {
      throw new IllegalArgumentException("card must not be null");
    }
    cards.add(0, card);
  }

  /**
   * Remove and return the top card from the pile.
   *
   * @return the removed card
   * @throw IllegalStateException if the pile is empty
   */
  public KlondikeCard removeTopCard() {
    if (cards.isEmpty()) {
      return null;
    }
    return cards.remove(cards.size() - 1);
  }

  /**
   * Removes and returns multiple cards from the top of the pile.
   *
   * @param numCards the number of cards to remove
   * @return the removed cards in order (bottom to top)
   * @throws IllegalArgumentException if numCards is invalid
   * @throws IllegalStateException if there are not enough cards
   */
  public List<KlondikeCard> removeTopCards(int numCards) {
    if (numCards <= 0) {
      throw new IllegalArgumentException("Number of cards to remove must be positive");
    }
    if (numCards > cards.size()) {
      throw new IllegalStateException("Not enough cards in pile");
    }

    List<KlondikeCard> removed = new ArrayList<>();
    for (int i = 0; i < numCards; i++) {
      removed.add(0, cards.remove(cards.size() - 1));
    }
    return removed;
  }

  /**
   * Returns the number of face-up cards at the top of the pile.
   *
   * @return the number face-up cards at the top
   */
  public int getNumFaceUpCards() {
    int count = 0;
    for (int i = cards.size() - 1; i >= 0; i--) {
      if (cards.get(i).isFaceUp()) {
        count++;
      } else {
        break;
      }
    }
    return count;
  }

  /**
   * Turns the top card face up if it is face down.
   */
  public void revealTopCard() {
    if (!cards.isEmpty()) {
      KlondikeCard topCard = cards.get(cards.size() - 1);
      if (!topCard.isFaceUp()) {
        cards.set(cards.size() - 1, topCard.withFaceup(true));
      }
    }
  }

  /**
   * Checks if a move from this pile to another pile is valid according to Klondike rules.
   * This considers the pile types and card values/colors.
   *
   * @param numCards the number of cards to move
   * @param destination the destination pile
   * @return true if the move is valid, false otherwise
   */
  public boolean isValidMove(int numCards, CardPile destination) {
    if (numCards <= 0 || destination == null) {
      return false;
    }

    if (numCards > getNumFaceUpCards() || numCards > cards.size()) {
      return false;
    }

    int bottomIndex = cards.size() - numCards;
    KlondikeCard movingBottomCard = cards.get(bottomIndex);

    switch (destination.getType()) {
      case CASCADE:
        if (destination.isEmpty()) {
          return movingBottomCard.getValue() == KlondikeCard.Value.KING;
        } else {
          KlondikeCard destTopCard = destination.getTopCard();
          return movingBottomCard.canBePlacedOnTop(destTopCard);
        }

      case FOUNDATION:
        if (numCards != 1) {
          return false;
        }
        KlondikeCard destFoundationCard = destination.getTopCard();
        return movingBottomCard.canBePlacedOnFoundation(destFoundationCard);

      case DRAW:
        return false;

      default:
        return false;
    }
  }

  @Override
  public String toString() {
    return type + " Pile: " + cards.toString();
  }
}
