package klondike.model.hw02;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import klondike.model.hw04.AbstractKlondike;

/**
 * Implementation of the Basic Klondike Solitaire game model.
 * This class manages the game state and implements basic Klondike rules.
 */
public class BasicKlondike extends AbstractKlondike {
  private List<CardPile> cascadePiles;
  private List<CardPile> foundationPiles;
  private CardPile drawPile;
  private List<Card> visibleDrawCards;
  private int score;

  /**
   * Constructs a new BasicKlondike game in a pre-start state.
   * The game must be started with startGame() before playing.
   */
  public BasicKlondike() {
    super();
  }


  @Override
  public void startGame(List<Card> deck, boolean shuffle, int numPiles, int numDraw) {
    checkGameNotStarted();
    if (deck == null) {
      throw new IllegalArgumentException("Deck cannot be null");
    }
    if (numPiles <= 0 || numDraw <= 0) {
      throw new IllegalArgumentException("Invalid pile/draw numbers");
    }

    for (Card c : deck) {
      if (c == null) {
        throw new IllegalArgumentException("Deck contains null card");
      }
    }

    List<KlondikeCard> cards = new ArrayList<>();
    for (Card c : deck) {
      if (!(c instanceof KlondikeCard)) {
        throw new IllegalArgumentException("Model requires KlondikeCard instances in deck");
      }
      cards.add((KlondikeCard) c);
    }
    List<KlondikeCard> deckCopy = new ArrayList<>(cards);
    if (shuffle) {
      Collections.shuffle(deckCopy);
    }

    if (!isValidDeck(deckCopy)) {
      throw new IllegalArgumentException("This is invalid deck.");
    }

    int numAces = 0;
    for (KlondikeCard kc : deckCopy) {
      if (kc.getValue() == KlondikeCard.Value.ACE) {
        numAces++;
      }
    }

    this.numPiles = numPiles;
    this.numDraw = numDraw;
    this.score = 0;
    this.cascadePiles = new ArrayList<>();
    for (int i = 0; i < numPiles; i++) {
      this.cascadePiles.add(new CardPile(CardPile.PileType.CASCADE));
    }
    this.foundationPiles = new ArrayList<>();
    for (int i = 0; i < numAces; i++) {
      this.foundationPiles.add(new CardPile(CardPile.PileType.FOUNDATION));
    }

    int idx = 0;
    int[] pileHeights = new int[numPiles];
    for (int i = 0; i < numPiles; i++) {
      pileHeights[i] = i + 1;
    }
    for (int row = 0; row < numPiles; row++) {
      for (int pile = 0; pile < numPiles; pile++) {
        if (row < pileHeights[pile]) {
          if (idx >= deckCopy.size()) {
            throw new IllegalArgumentException("Deck too small for given number of piles");
          }
          KlondikeCard raw = deckCopy.get(idx++);
          boolean faceUp = (row == pileHeights[pile] - 1);
          cascadePiles.get(pile).addCard(raw.withFaceup(faceUp));
        }
      }
    }


    List<KlondikeCard> remaining = new ArrayList<>();
    while (idx < deckCopy.size()) {
      KlondikeCard rc = deckCopy.get(idx++);
      remaining.add(0, rc.withFaceup(false));
    }
    this.drawPile = new CardPile(remaining, CardPile.PileType.DRAW);

    this.visibleDrawCards = new ArrayList<>();
    for (int i = 0; i < numDraw && !drawPile.isEmpty(); i++) {
      KlondikeCard top = drawPile.removeTopCard();
      this.visibleDrawCards.add(top.withFaceup(true));
    }

    this.gameStarted = true;
  }

  /**
   * Validates that the deck consists of equal-length consecutive runs.
   * Each run must start with an Ace and contain cards of a single suit in consecutive order.
   *
   * @param deck the deck to validate
   * @return true if the deck is valid, false otherwise
   */
  private boolean isValidDeck(List<? extends Card> deck) {
    if (deck == null || deck.isEmpty()) {
      return false;
    }

    List<KlondikeCard> klondikeDeck = new ArrayList<>();
    for (Card c : deck) {
      if (!(c instanceof KlondikeCard)) {
        return false;
      }
      klondikeDeck.add((KlondikeCard) c);
    }

    int aceCount = 0;
    for (KlondikeCard card : klondikeDeck) {
      if (card.getValue() == KlondikeCard.Value.ACE) {
        aceCount++;
      }
    }

    if (aceCount == 0) {
      return false;
    }

    int totalCards = klondikeDeck.size();
    if (totalCards % aceCount != 0) {
      return false;
    }

    int runLength = totalCards / aceCount;

    Map<KlondikeCard.Suit, List<KlondikeCard>> suitsMap = new HashMap<>();
    for (KlondikeCard card : klondikeDeck) {
      KlondikeCard.Suit suit = card.getSuit();
      if (!suitsMap.containsKey(suit)) {
        suitsMap.put(suit, new ArrayList<>());
      }
      suitsMap.get(suit).add(card);
    }

    List<KlondikeCard> aces = new ArrayList<>();
    for (KlondikeCard card : klondikeDeck) {
      if (card.getValue() == KlondikeCard.Value.ACE) {
        aces.add(card);
      }
    }

    for (KlondikeCard ace : aces) {
      KlondikeCard.Suit suit = ace.getSuit();
      int currentValue = 1;

      for (int i = 1; i < runLength; i++) {
        int nextValue = currentValue + 1;
        boolean foundNext = false;

        for (KlondikeCard card : klondikeDeck) {
          if (card.getSuit() == suit && card.getNumericalValue() == nextValue) {
            foundNext = true;
            currentValue = nextValue;
            break;
          }
        }

        if (!foundNext) {
          return false;
        }
      }
    }

    return true;
  }

  @Override
  public int getNumRows() {
    checkGameStarted();

    int maxHeight = 0;
    for (CardPile pile : cascadePiles) {
      if (pile.getSize() > maxHeight) {
        maxHeight = pile.getSize();
      }
    }
    return maxHeight;
  }


  @Override
  public boolean isGameOver() {
    checkGameStarted();

    boolean allFoundationsFull = true;
    for (CardPile foundation : foundationPiles) {
      if (foundation.getSize() < 13) {
        allFoundationsFull = false;
        break;
      }
    }
    if (allFoundationsFull) {
      return true;
    }

    if (!visibleDrawCards.isEmpty()) {
      Card drawCard = visibleDrawCards.get(0);
      KlondikeCard klondikeDrawCard = (KlondikeCard) drawCard;

      for (int i = 0; i < foundationPiles.size(); i++) {
        CardPile tempPile = new CardPile(CardPile.PileType.CASCADE);
        tempPile.addCard(klondikeDrawCard);
        if (tempPile.isValidMove(1, foundationPiles.get(i))) {
          return false;
        }
      }

      for (int i = 0; i < cascadePiles.size(); i++) {
        CardPile tempPile = new CardPile(CardPile.PileType.CASCADE);
        tempPile.addCard(klondikeDrawCard);
        if (tempPile.isValidMove(1, cascadePiles.get(i))) {
          return false;
        }
      }
    }

    for (int src = 0; src < cascadePiles.size(); src++) {
      CardPile srcPile = cascadePiles.get(src);
      if (srcPile.getNumFaceUpCards() > 0) {
        for (int dest = 0; dest < cascadePiles.size(); dest++) {
          if (src != dest && srcPile.isValidMove(1, cascadePiles.get(dest))) {
            return false;
          }
        }
        for (int foundation = 0; foundation < foundationPiles.size(); foundation++) {
          if (srcPile.isValidMove(1, foundationPiles.get(foundation))) {
            return false;
          }
        }
      }
    }

    if (!drawPile.isEmpty() || !visibleDrawCards.isEmpty()) {
      return false;
    }

    return true;
  }

  @Override
  public int getScore() {
    checkGameStarted();
    return score;
  }

  @Override
  public int getPileHeight(int pileNum) {
    checkGameStarted();
    checkPileIndex(pileNum);
    return cascadePiles.get(pileNum).getSize();
  }

  @Override
  public Card getCardAt(int pileNum, int card) {
    checkGameStarted();
    checkPileIndex(pileNum);

    CardPile pile = cascadePiles.get(pileNum);
    int pileSize = pile.getSize();

    if (card < 0 || card >= pileSize) {
      throw new IllegalArgumentException("Invalid card index: " + card);
    }

    if (!isCardVisible(pileNum, card)) {
      throw new IllegalArgumentException("Card is not visible");
    }

    return pile.getCardAt(card);
  }


  @Override
  public Card getCardAt(int foundationPile) {
    checkGameStarted();
    checkFoundationIndex(foundationPile);

    CardPile foundation = foundationPiles.get(foundationPile);
    return foundation.isEmpty() ? null : foundation.getTopCard();
  }

  @Override
  public boolean isCardVisible(int pileNum, int card) {
    checkGameStarted();
    checkPileIndex(pileNum);

    CardPile pile = cascadePiles.get(pileNum);
    int pileSize = pile.getSize();

    if (card < 0 || card >= pileSize) {
      throw new IllegalArgumentException("Invalid card index: " + card);
    }

    Card cardObj = pile.getCardAt(card);

    KlondikeCard klondikeCard = (KlondikeCard) cardObj;
    return klondikeCard.isFaceUp();
  }



  @Override
  public List<Card> getDrawCards() {
    checkGameStarted();
    return new ArrayList<>(visibleDrawCards);
  }

  @Override
  public void movePile(int srcPile, int numCards, int destPile) {
    checkGameStarted();
    checkPileIndex(srcPile);
    checkPileIndex(destPile);

    if (srcPile == destPile) {
      throw new IllegalArgumentException("Source and destination piles cannot be the same");
    }

    if (numCards <= 0) {
      throw new IllegalArgumentException("Number of cards to move must be positive");
    }

    CardPile sourcePile = cascadePiles.get(srcPile);
    CardPile destinationPile = cascadePiles.get(destPile);

    if (numCards > sourcePile.getSize()) {
      throw new IllegalArgumentException("Not enough cards in source pile to move " + numCards);
    }
    if (numCards > sourcePile.getNumFaceUpCards()) {
      throw new IllegalArgumentException("Not enough face-up cards to move " + numCards);
    }
    if (!sourcePile.isValidMove(numCards, destinationPile)) {
      throw new IllegalStateException("Invalid move: cannot move " + numCards
          + " cards from pile " + srcPile + " to pile " + destPile);
    }

    List<KlondikeCard> cardsToMove = sourcePile.removeTopCards(numCards);

    destinationPile.addCards(cardsToMove);

    if (!sourcePile.isEmpty()) {
      sourcePile.revealTopCard();
    }
  }

  @Override
  public void moveToFoundation(int srcPile, int foundationPile) {
    checkGameStarted();
    checkPileIndex(srcPile);
    checkFoundationIndex(foundationPile);

    CardPile sourcePile = cascadePiles.get(srcPile);
    CardPile foundation = foundationPiles.get(foundationPile);

    if (sourcePile.isEmpty()) {
      throw new IllegalStateException("Source pile is empty");
    }

    if (!sourcePile.isValidMove(1, foundation)) {
      throw new IllegalStateException("Invalid move: cannot move card from pile "
          + srcPile + " to foundation " + foundationPile);
    }

    KlondikeCard card = sourcePile.removeTopCard();
    foundation.addCard(card);

    score++;

    if (!sourcePile.isEmpty()) {
      sourcePile.revealTopCard();
    }
  }

  @Override
  public void moveDraw(int destPile) {
    checkGameStarted();
    checkPileIndex(destPile);

    if (visibleDrawCards.isEmpty()) {
      throw new IllegalStateException("No draw cards available");
    }

    CardPile destinationPile = cascadePiles.get(destPile);
    Card drawCard = visibleDrawCards.get(0);
    KlondikeCard klondikeDrawCard = (KlondikeCard) drawCard;

    CardPile tempPile = new CardPile(CardPile.PileType.CASCADE);
    tempPile.addCard(klondikeDrawCard);

    if (!tempPile.isValidMove(1, destinationPile)) {
      throw new IllegalStateException("Invalid move: cannot move draw card to pile "
          + destPile);
    }

    visibleDrawCards.remove(0);
    destinationPile.addCard(klondikeDrawCard);

    refreshVisibleDrawCards();
  }


  @Override
  public void moveDrawToFoundation(int foundationPile) {
    checkGameStarted();
    checkFoundationIndex(foundationPile);

    if (visibleDrawCards.isEmpty()) {
      throw new IllegalStateException("No draw cards available");
    }

    CardPile foundation = foundationPiles.get(foundationPile);
    Card drawCard = visibleDrawCards.get(0);
    KlondikeCard klondikeDrawCard = (KlondikeCard) drawCard;

    CardPile tempPile = new CardPile(CardPile.PileType.CASCADE);
    tempPile.addCard(klondikeDrawCard);

    if (!tempPile.isValidMove(1, foundation)) {
      throw new IllegalStateException("Invalid move: cannot move draw card to foundation "
          + foundationPile);
    }

    visibleDrawCards.remove(0);
    foundation.addCard(klondikeDrawCard);

    score++;

    refreshVisibleDrawCards();
  }

  @Override
  public void discardDraw() {
    checkGameStarted();

    if (visibleDrawCards.isEmpty()) {
      throw new IllegalStateException("No draw cards available to discard");
    }

    Card discardedCard = visibleDrawCards.remove(0);
    KlondikeCard klondikeCard = (KlondikeCard) discardedCard;

    drawPile.addCardToBottom(new KlondikeCard(
        klondikeCard.getSuit(),
        klondikeCard.getValue(),
        false
    ));

    refreshVisibleDrawCards();
  }


  /**
   * Refreshes the visible draw cards by taking cards from the draw pile
   * to maintain the required number of visible cards.
   */
  private void refreshVisibleDrawCards() {
    while (visibleDrawCards.size() < numDraw && !drawPile.isEmpty()) {
      Card card = drawPile.removeTopCard();
      KlondikeCard klondikeCard = (KlondikeCard) card;
      visibleDrawCards.add(new KlondikeCard(klondikeCard.getSuit(), klondikeCard.getValue(), true));
    }
  }

}