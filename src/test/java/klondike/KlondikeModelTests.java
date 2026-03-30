package klondike;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;
import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for KlondikeModel.
 */
public class KlondikeModelTests {
  private KlondikeModel<Card> model;
  private List<Card> deck;

  /**
   * Set up before tests.
   */
  @Before
  public void setUp() {
    model = new BasicKlondike();
    deck = model.createNewDeck();
  }

  @Test
  public void testDeckCreation() {
    List<Card> newDeck = model.createNewDeck();
    assertNotNull(newDeck);
    assertFalse(newDeck.isEmpty());
    assertEquals(52, newDeck.size());
  }

  @Test
  public void testGameStart() {
    model.startGame(deck, false, 7, 3);
    assertEquals(7, model.getNumPiles());
    assertEquals(3, model.getNumDraw());
    assertEquals(4, model.getNumFoundations());
    assertTrue(model.getNumRows() > 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameNullDeckThrows() {
    model.startGame(null, false, 7, 3);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidPileCountThrows() {
    model.startGame(deck, false, 0, 3);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidDrawCountThrows() {
    model.startGame(deck, false, 7, 0);
  }

  @Test
  public void testInitialGameState() {
    model.startGame(deck, false, 7, 3);

    for (int pile = 0; pile < 7; pile++) {
      int height = model.getPileHeight(pile);
      assertTrue(height > 0);
      assertTrue(model.isCardVisible(pile, height - 1));
    }

    for (int foundation = 0; foundation < 4; foundation++) {
      assertNull(model.getCardAt(foundation));
    }

    List<Card> drawCards = model.getDrawCards();
    assertNotNull(drawCards);
    assertEquals(3, drawCards.size());

    assertEquals(0, model.getScore());
    assertFalse(model.isGameOver());
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveBeforeGameStartThrows() {
    model.movePile(0, 1, 1);
  }

  @Test
  public void testInvalidMovesThrowExceptions() {
    model.startGame(deck, false, 7, 3);

    assertThrows(IllegalArgumentException.class, () -> model.getPileHeight(-1));
    assertThrows(IllegalArgumentException.class, () -> model.getPileHeight(7));

    assertThrows(IllegalArgumentException.class, () -> model.getCardAt(0, -1));
    assertThrows(IllegalArgumentException.class, () -> model.getCardAt(0, 10));

    assertThrows(IllegalArgumentException.class, () -> model.movePile(0, 1, 0));
  }


  @Test
  public void testDiscardDrawOperaiton() {
    model.startGame(deck, false, 7, 3);

    int initialDrawSize = model.getDrawCards().size();
    model.discardDraw();
    assertEquals(initialDrawSize, model.getDrawCards().size());

  }

  @Test
  public void testGameProgressTracking() {
    model.startGame(deck, false, 7, 3);

    assertTrue(model.getNumPiles() > 0);
    assertTrue(model.getNumDraw() > 0);
    assertTrue(model.getNumFoundations() > 0);
    assertTrue(model.getNumRows() > 0);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveMethodsBeforeStart() {
    model.moveToFoundation(0, 0);
  }

  @Test
  public void testCardRetrievalBounds() {
    model.startGame(deck, false, 7, 3);

    for (int pile = 0; pile < 7; pile++) {
      int height = model.getPileHeight(pile);
      assertTrue(height >= 1 && height <= 7);

      Card topCard = model.getCardAt(pile, height - 1);
      assertNotNull(topCard);
    }

    for (int foundation = 0; foundation < 4; foundation++) {
      Card card = model.getCardAt(foundation);
      assertNull(card);
    }
  }
}