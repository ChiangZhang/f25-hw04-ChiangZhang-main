package klondike.model.hw04;

import java.util.List;
import klondike.model.hw02.CardPile;
import klondike.model.hw02.KlondikeCard;

/**
 * A specialized CardPile for Whitehead Klondike rules.
 */
public class WhiteheadCardPile extends CardPile {

  /**
   * Constructs an empty Whitehead card pile of the specified type.
   *
   * @param type the type of the pile
   */
  public WhiteheadCardPile(PileType type) {
    super(type);
  }

  /**
   * Constructs a Whitehead card pile with the given type and cards.
   *
   * @param cards the initial cards in the pile
   * @param type the type of the pile
   */
  public WhiteheadCardPile(List<KlondikeCard> cards, PileType type) {
    super(cards, type);
  }

  /**
   * Checks if a move from this pile to another pile is valid according to Whitehead rules.
   * Whitehead rules differ from basic Klondike:
   * - Cascade builds must be same color
   * - Multi-card moves must be same suit runs
   * - Any card can be placed on empty cascade pile
   *
   * @param numCards the number of cards to move
   * @param destination the destination pile
   * @return true if the move is valid, false otherwise
   */
  @Override
  public boolean isValidMove(int numCards, CardPile destination) {
    if (numCards <= 0 || destination == null) {
      return false;
    }

    if (numCards > getSize()) {
      return false;
    }

    int bottomIndex = getSize() - numCards;
    KlondikeCard movingBottomCard = getCardAt(bottomIndex);

    switch (destination.getType()) {
      case CASCADE:
        if (destination.isEmpty()) {
          return true;
        } else {
          KlondikeCard destTopCard = destination.getTopCard();
          return isValidWhiteheadCascadeMove(numCards, destTopCard);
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

  /**
   * Validates a Whitehead cascade move.
   * For single cards:need same color and one value lower
   * For multiple cards:need same suit run with consecutive decreasing values
   *
   * @param numCards the number of cards to move
   * @param destTopCard the top card of the destination pile
   * @return true if the move is valid according to Whitehead rules
   */
  private boolean isValidWhiteheadCascadeMove(int numCards, KlondikeCard destTopCard) {
    if (numCards == 1) {
      KlondikeCard movingCard = getCardAt(getSize() - 1);
      return isSameColor(movingCard, destTopCard) 
          && movingCard.getNumericalValue() == destTopCard.getNumericalValue() - 1;
    } else {
      return isValidSameSuitRun(numCards);
    }
  }

  /**
   * Checks if two cards are the same color.
   *
   * @param card1 first card
   * @param card2 second card
   * @return true if both cards have the same color
   */
  private boolean isSameColor(KlondikeCard card1, KlondikeCard card2) {
    return card1.getColor().equals(card2.getColor());
  }

  /**
   * Validates that the top numCards form a valid same-suit run with consecutive decreasing values.
   *
   * @param numCards the number of cards to check
   * @return true if the cards form a valid same-suit run
   */
  private boolean isValidSameSuitRun(int numCards) {
    if (numCards <= 1) {
      return true;
    }

    KlondikeCard.Suit suit = getCardAt(getSize() - numCards).getSuit();
    for (int i = getSize() - numCards + 1; i < getSize(); i++) {
      if (!getCardAt(i).getSuit().equals(suit)) {
        return false;
      }
    }

    for (int i = 0; i < numCards - 1; i++) {
      int currentIndex = getSize() - numCards + i;
      int nextIndex = currentIndex + 1;
      
      KlondikeCard currentCard = getCardAt(currentIndex);
      KlondikeCard nextCard = getCardAt(nextIndex);
      
      if (currentCard.getNumericalValue() != nextCard.getNumericalValue() + 1) {
        return false;
      }
    }

    return true;
  }
}
