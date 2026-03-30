package klondike;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw04.WhiteheadKlondike;
import org.junit.Before;
import org.junit.Test;

/**
 * Key tests for WhiteheadKlondike variant.
 */
public class WhiteheadKlondikeTests {
  private WhiteheadKlondike model;
  private List<Card> deck;

  /**
   * Set up before the tests.
   */
  @Before
  public void setUp() {
    model = new WhiteheadKlondike();
    deck = model.createNewDeck();
  }

  @Test
  public void testWhiteheadGameStart() {
    model.startGame(deck, false, 7, 3);
    assertEquals(7, model.getNumPiles());
    assertEquals(3, model.getNumDraw());

    for (int pile = 0; pile < 7; pile++) {
      for (int card = 0; card < model.getPileHeight(pile); card++) {
        assertTrue(model.isCardVisible(pile, card));
      }
    }
  }

  @Test
  public void testWhiteheadDeckCreation() {
    List<Card> newDeck = model.createNewDeck();
    assertNotNull(newDeck);
    assertEquals(52, newDeck.size());
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveBeforeWhiteheadStart() {
    model.movePile(0, 1, 1);
  }

  @Test
  public void testInitialFoundationState() {
    model.startGame(deck, false, 7, 3);
    for (int foundation = 0; foundation < 4; foundation++) {
      assertNull(model.getCardAt(foundation));
    }
  }

  @Test
  public void testGameNotOverAtStart() {
    model.startGame(deck, false, 7, 3);
    assertFalse(model.isGameOver());
  }

  @Test
  public void testWhiteheadSpecificRules() {
    model.startGame(deck, false, 7, 3);

    for (int pile = 0; pile < model.getNumPiles(); pile++) {
      int height = model.getPileHeight(pile);
      for (int card = 0; card < height; card++) {
        assertTrue(model.isCardVisible(pile, card));
      }
    }
  }
}