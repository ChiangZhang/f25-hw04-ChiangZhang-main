package klondike.model.hw04;

import java.util.ArrayList;
import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw02.CardPile;
import klondike.model.hw02.KlondikeCard;

/**
 * Abstract base class for Klondike Solitaire implementations.
 * Provides common functionality that can be shared between different variants.
 */
public abstract class AbstractKlondike implements klondike.model.hw02.KlondikeModel<Card> {
  protected boolean gameStarted;
  protected int numPiles;
  protected int numDraw;

  /**
   * Constructs a new AbstractKlondike game in a pre-start state.
   */
  protected AbstractKlondike() {
    this.gameStarted = false;
  }

  @Override
  public List<Card> createNewDeck() {
    List<Card> deck = new ArrayList<>();

    for (KlondikeCard.Suit suit : KlondikeCard.Suit.values()) {
      for (KlondikeCard.Value value : KlondikeCard.Value.values()) {
        deck.add(new KlondikeCard(suit, value, false));
      }
    }

    return deck;
  }

  @Override
  public int getNumPiles() {
    checkGameStarted();
    return numPiles;
  }

  @Override
  public int getNumDraw() {
    checkGameStarted();
    return numDraw;
  }

  @Override
  public int getNumFoundations() {
    checkGameStarted();
    return 4;
  }

  /**
   * Checks if the game has been started, throwing an exception if not.
   */
  protected void checkGameStarted() {
    if (!gameStarted) {
      throw new IllegalStateException("Game not started");
    }
  }

  /**
   * Checks if the game has not been started, throwing an exception if it has.
   */
  protected void checkGameNotStarted() {
    if (gameStarted) {
      throw new IllegalStateException("Game already started");
    }
  }

  /**
   * Checks if the pile index is valid, throwing an exception if not.
   */
  protected void checkPileIndex(int pileNum) {
    if (pileNum < 0 || pileNum >= numPiles) {
      throw new IllegalArgumentException("Invalid pile index");
    }
  }

  /**
   * Checks if the foundation pile index is valid, throwing an exception if not.
   */
  protected void checkFoundationIndex(int foundationPile) {
    if (foundationPile < 0 || foundationPile >= 4) {
      throw new IllegalArgumentException("Invalid foundation pile");
    }
  }

  /**
   * Validates that the deck has the correct size for the given number of piles.
   */
  protected void validateDeckSize(List<Card> deck, int numPiles) {
    if (deck.size() != 52) {
      throw new IllegalArgumentException("Deck must contain exactly 52 cards");
    }
  }

  /**
   * Calculates the total score based on foundation piles.
   */
  protected int calculateScore(List<CardPile> foundationPiles) {
    int score = 0;
    for (CardPile foundation : foundationPiles) {
      score += foundation.getSize();
    }
    return score;
  }

  /**
   * Refreshes the visible draw cards based on current draw pile and numDraw.
   */
  protected void refreshVisibleDrawCards(
      List<Card> drawPile, List<Card> visibleDrawCards, int numDraw) {
    visibleDrawCards.clear();
    int cardsToShow = Math.min(numDraw, drawPile.size());
    for (int i = 0; i < cardsToShow; i++) {
      visibleDrawCards.add(drawPile.get(i));
    }
  }
}