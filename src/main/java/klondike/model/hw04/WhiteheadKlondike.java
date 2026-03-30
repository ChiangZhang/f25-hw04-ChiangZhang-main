package klondike.model.hw04;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw02.CardPile;
import klondike.model.hw02.KlondikeCard;

/**
 * Implementation of Whitehead Klondike Solitaire variant.
 * Extends AbstractKlondike to reuse common functionality.
 * This variant has modified rules:
 * - All cascade cards are dealt face-up
 * - Builds must be same color (red on red, black on black)
 * - Multi-card moves must be same suit runs
 * - Any card can be placed on empty cascade pile
 */
public class WhiteheadKlondike extends AbstractKlondike {
  private List<WhiteheadCardPile> cascadePiles;
  private List<CardPile> foundationPiles;
  private List<Card> drawPile;
  private List<Card> visibleDrawCards;

  /**
   * Constructs a new WhiteheadKlondike game.
   */
  public WhiteheadKlondike() {
    super();
    this.cascadePiles = new ArrayList<>();
    this.foundationPiles = new ArrayList<>();
    this.drawPile = new ArrayList<>();
    this.visibleDrawCards = new ArrayList<>();
  }

  @Override
  public int getNumRows() {
    checkGameStarted();
    int maxHeight = 0;
    for (WhiteheadCardPile pile : cascadePiles) {
      if (pile.getSize() > maxHeight) {
        maxHeight = pile.getSize();
      }
    }
    return maxHeight;
  }

  @Override
  public void discardDraw() {
    checkGameStarted();
    if (drawPile.isEmpty()) {
      throw new IllegalStateException("No draw cards");
    }
    Card topCard = drawPile.remove(0);
    drawPile.add(topCard);
    refreshVisibleDrawCards(drawPile, visibleDrawCards, numDraw);
  }

  @Override
  public void startGame(List<Card> deck, boolean shuffle, int numPiles, int numDraw) {
    checkGameNotStarted();
    this.numPiles = numPiles;
    this.numDraw = numDraw;

    List<Card> deckCopy = new ArrayList<>(deck);
    if (shuffle) {
      Collections.shuffle(deckCopy);
    }

    cascadePiles.clear();
    foundationPiles.clear();
    drawPile.clear();
    visibleDrawCards.clear();

    for (int i = 0; i < numPiles; i++) {
      cascadePiles.add(new WhiteheadCardPile(CardPile.PileType.CASCADE));
    }

    for (int i = 0; i < 4; i++) {
      foundationPiles.add(new CardPile(CardPile.PileType.FOUNDATION));
    }

    int[] pileHeights = new int[numPiles];
    for (int i = 0; i < numPiles; i++) {
      pileHeights[i] = i + 1;
    }

    int deckIndex = 0;
    for (int row = 0; row < numPiles; row++) {
      for (int pile = 0; pile < numPiles; pile++) {
        if (row < pileHeights[pile]) {
          if (deckIndex >= deckCopy.size()) {
            throw new IllegalArgumentException("Deck too small for given number of piles");
          }
          KlondikeCard card = (KlondikeCard) deckCopy.get(deckIndex++);
          cascadePiles.get(pile).addCard(card.withFaceup(true));
        }
      }
    }

    while (deckIndex < deckCopy.size()) {
      drawPile.add(deckCopy.get(deckIndex++));
    }

    refreshVisibleDrawCards(drawPile, visibleDrawCards, numDraw);
    gameStarted = true;
  }

  @Override
  public void movePile(int srcPile, int numCards, int destPile) {
    checkGameStarted();
    checkPileIndex(srcPile);
    checkPileIndex(destPile);

    WhiteheadCardPile srcPileObj = cascadePiles.get(srcPile);
    WhiteheadCardPile destPileObj = cascadePiles.get(destPile);

    if (numCards <= 0 || numCards > srcPileObj.getSize()) {
      throw new IllegalArgumentException("Invalid number of cards to move");
    }

    if (srcPileObj.isValidMove(numCards, destPileObj)) {
      List<Card> cardsToMove = new ArrayList<>();

      for (int i = 0; i < numCards; i++) {
        cardsToMove.add(srcPileObj.removeTopCard());
      }

      Collections.reverse(cardsToMove);
      for (Card card : cardsToMove) {
        destPileObj.addCard((KlondikeCard) card);
      }
    } else {
      throw new IllegalStateException("Invalid Whitehead move");
    }
  }

  @Override
  public void moveToFoundation(int srcPile, int foundationPile) {
    checkGameStarted();
    checkPileIndex(srcPile);
    if (foundationPile < 0 || foundationPile >= foundationPiles.size()) {
      throw new IllegalArgumentException("Invalid foundation pile");
    }

    WhiteheadCardPile srcPileObj = cascadePiles.get(srcPile);
    if (srcPileObj.isEmpty()) {
      throw new IllegalStateException("Source pile is empty");
    }

    Card cardToMove = srcPileObj.getTopCard();
    CardPile foundation = foundationPiles.get(foundationPile);

    boolean isValidMove = false;
    if (foundation.isEmpty()) {
      KlondikeCard kc = (KlondikeCard) cardToMove;
      isValidMove = (kc.getValue() == KlondikeCard.Value.ACE);
    } else {
      Card topFoundationCard = foundation.getTopCard();
      KlondikeCard cardKlondike = (KlondikeCard) cardToMove;
      KlondikeCard foundationKlondike = (KlondikeCard) topFoundationCard;

      isValidMove = (cardKlondike.getSuit() == foundationKlondike.getSuit()
          && cardKlondike.getNumericalValue()
          == foundationKlondike.getNumericalValue() + 1);
    }

    if (!isValidMove) {
      throw new IllegalStateException("Invalid move: cannot move card to foundation");
    }

    KlondikeCard card = srcPileObj.removeTopCard();
    foundation.addCard(card);
  }

  @Override
  public void moveDraw(int destPile) {
    checkGameStarted();
    checkPileIndex(destPile);

    if (drawPile.isEmpty()) {
      throw new IllegalStateException("No draw cards");
    }

    Card drawCard = drawPile.get(0);
    WhiteheadCardPile destPileObj = cascadePiles.get(destPile);

    if (destPileObj.isEmpty()) {
      destPileObj.addCard((KlondikeCard) drawCard);
      drawPile.remove(0);
      refreshVisibleDrawCards(drawPile, visibleDrawCards, numDraw);
    } else {
      Card topCard = destPileObj.getTopCard();
      KlondikeCard drawKlondikeCard = (KlondikeCard) drawCard;
      KlondikeCard topKlondikeCard = (KlondikeCard) topCard;

      if (drawKlondikeCard.getColor().equals(topKlondikeCard.getColor())
          && drawKlondikeCard.getNumericalValue() == topKlondikeCard.getNumericalValue() - 1) {
        destPileObj.addCard(drawKlondikeCard);
        drawPile.remove(0);
        refreshVisibleDrawCards(drawPile, visibleDrawCards, numDraw);
      } else {
        throw new IllegalStateException("Invalid Whitehead move");
      }
    }
  }

  @Override
  public void moveDrawToFoundation(int foundationPile) {
    checkGameStarted();
    if (foundationPile < 0 || foundationPile >= foundationPiles.size()) {
      throw new IllegalArgumentException("Invalid foundation pile");
    }

    if (drawPile.isEmpty()) {
      throw new IllegalStateException("No draw cards");
    }

    Card drawCard = drawPile.get(0);
    CardPile foundation = foundationPiles.get(foundationPile);

    boolean isValidMove = false;
    if (foundation.isEmpty()) {
      KlondikeCard kc = (KlondikeCard) drawCard;
      isValidMove = (kc.getValue() == KlondikeCard.Value.ACE);
    } else {
      Card topFoundationCard = foundation.getTopCard();
      KlondikeCard drawKlondike = (KlondikeCard) drawCard;
      KlondikeCard foundationKlondike = (KlondikeCard) topFoundationCard;

      isValidMove = (drawKlondike.getSuit() == foundationKlondike.getSuit()
          && drawKlondike.getNumericalValue()
          == foundationKlondike.getNumericalValue() + 1);
    }

    if (!isValidMove) {
      throw new IllegalStateException("Invalid move: cannot move draw card to foundation");
    }

    drawPile.remove(0);
    foundation.addCard((KlondikeCard) drawCard);
    refreshVisibleDrawCards(drawPile, visibleDrawCards, numDraw);
  }

  @Override
  public boolean isGameOver() {
    checkGameStarted();

    boolean allFoundationsFull = true;
    for (int i = 0; i < foundationPiles.size(); i++) {
      if (foundationPiles.get(i).getSize() < 13) {
        allFoundationsFull = false;
        break;
      }
    }
    if (allFoundationsFull) {
      return true;
    }

    for (int src = 0; src < cascadePiles.size(); src++) {
      WhiteheadCardPile srcPile = cascadePiles.get(src);
      if (srcPile.isEmpty()) {
        continue;
      }

      for (int dest = 0; dest < cascadePiles.size(); dest++) {
        if (src == dest) {
          continue;
        }
        WhiteheadCardPile destPile = cascadePiles.get(dest);

        if (srcPile.isValidMove(1, destPile)) {
          return false;
        }

        for (int numCards = 2; numCards <= srcPile.getSize(); numCards++) {
          if (srcPile.isValidMove(numCards, destPile)) {
            return false;
          }
        }
      }

      for (int foundation = 0; foundation < foundationPiles.size(); foundation++) {
        Card topCard = srcPile.getTopCard();
        CardPile foundationPile = foundationPiles.get(foundation);

        boolean canMoveToFoundation = false;
        if (foundationPile.isEmpty()) {
          KlondikeCard kc = (KlondikeCard) topCard;
          canMoveToFoundation = (kc.getValue() == KlondikeCard.Value.ACE);
        } else {
          Card topFoundationCard = foundationPile.getTopCard();
          KlondikeCard cardKlondike = (KlondikeCard) topCard;
          KlondikeCard foundationKlondike = (KlondikeCard) topFoundationCard;

          canMoveToFoundation = (cardKlondike.getSuit() == foundationKlondike.getSuit()
              && cardKlondike.getNumericalValue()
              == foundationKlondike.getNumericalValue() + 1);
        }

        if (canMoveToFoundation) {
          return false;
        }
      }
    }

    if (!drawPile.isEmpty()) {
      for (int i = 0; i < drawPile.size(); i++) {
        Card drawCard = drawPile.get(i);

        for (int dest = 0; dest < cascadePiles.size(); dest++) {
          WhiteheadCardPile destPile = cascadePiles.get(dest);

          if (destPile.isEmpty()) {
            return false;
          }

          Card topCard = destPile.getTopCard();
          KlondikeCard drawKlondikeCard = (KlondikeCard) drawCard;
          KlondikeCard topKlondikeCard = (KlondikeCard) topCard;

          if (drawKlondikeCard.getColor().equals(topKlondikeCard.getColor())
              && drawKlondikeCard.getNumericalValue()
              == topKlondikeCard.getNumericalValue() - 1) {
            return false;
          }
        }

        for (int foundation = 0; foundation < foundationPiles.size(); foundation++) {
          CardPile foundationPile = foundationPiles.get(foundation);

          boolean canMoveToFoundation = false;
          if (foundationPile.isEmpty()) {
            KlondikeCard kc = (KlondikeCard) drawCard;
            canMoveToFoundation = (kc.getValue() == KlondikeCard.Value.ACE);
          } else {
            Card topFoundationCard = foundationPile.getTopCard();
            KlondikeCard drawKlondike = (KlondikeCard) drawCard;
            KlondikeCard foundationKlondike = (KlondikeCard) topFoundationCard;

            canMoveToFoundation = (drawKlondike.getSuit() == foundationKlondike.getSuit()
                && drawKlondike.getNumericalValue()
                == foundationKlondike.getNumericalValue() + 1);
          }

          if (canMoveToFoundation) {
            return false;
          }
        }
      }
    }

    return true;
  }

  @Override
  public int getScore() {
    checkGameStarted();
    return calculateScore(foundationPiles);
  }

  @Override
  public int getPileHeight(int pileNum) {
    checkGameStarted();
    if (pileNum < cascadePiles.size()) {
      return cascadePiles.get(pileNum).getSize();
    }
    int foundationIndex = pileNum - cascadePiles.size();
    if (foundationIndex >= 0 && foundationIndex < foundationPiles.size()) {
      return foundationPiles.get(foundationIndex).getSize();
    }
    throw new IllegalArgumentException("Invalid pile index");
  }

  @Override
  public boolean isCardVisible(int pileNum, int card) {
    checkGameStarted();
    if (pileNum < cascadePiles.size()) {
      return true;
    }
    int foundationIndex = pileNum - cascadePiles.size();
    if (foundationIndex >= 0 && foundationIndex < foundationPiles.size()) {
      return true;
    }
    throw new IllegalArgumentException("Invalid pile index");
  }

  @Override
  public Card getCardAt(int pileNum, int card) {
    checkGameStarted();
    if (pileNum < cascadePiles.size()) {
      return cascadePiles.get(pileNum).getCardAt(card);
    }
    int foundationIndex = pileNum - cascadePiles.size();
    if (foundationIndex >= 0 && foundationIndex < foundationPiles.size()) {
      CardPile foundation = foundationPiles.get(foundationIndex);
      if (card == 0 && !foundation.isEmpty()) {
        return foundation.getTopCard();
      }
      return null;
    }
    throw new IllegalArgumentException("Invalid pile index");
  }

  @Override
  public Card getCardAt(int foundationPile) {
    checkGameStarted();
    if (foundationPile < 0 || foundationPile >= foundationPiles.size()) {
      throw new IllegalArgumentException("Invalid foundation pile index");
    }
    CardPile foundation = foundationPiles.get(foundationPile);
    return foundation.isEmpty() ? null : foundation.getTopCard();
  }

  @Override
  public List<Card> getDrawCards() {
    checkGameStarted();
    return new ArrayList<>(visibleDrawCards);
  }
}