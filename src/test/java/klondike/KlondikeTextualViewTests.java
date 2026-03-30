package klondike;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;
import klondike.view.KlondikeTextualView;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for KlondikeTextualView to make sure the view is right.
 */
public class KlondikeTextualViewTests {
  private KlondikeModel<Card> model;
  private KlondikeTextualView view;

  /**
   * Set up before tests.
   */
  @Before
  public void setUp() {
    model = new BasicKlondike();
  }

  @Test
  public void testViewBeforeGameStart() {
    view = new KlondikeTextualView(model);
    assertEquals("", view.toString());
  }

  @Test
  public void testViewAfterGameStart() {
    model.startGame(model.createNewDeck(), false, 7, 3);
    view = new KlondikeTextualView(model);

    String result = view.toString();
    assertNotNull(result);
    assertFalse(result.isEmpty());

    assertTrue(result.contains("Draw:"));
    assertTrue(result.contains("Foundation:"));
  }

  @Test
  public void testViewFormatsCorrectly() {
    model.startGame(model.createNewDeck(), false, 3, 1);
    view = new KlondikeTextualView(model);

    String result = view.toString();
    String[] lines = result.split("\n");

    assertTrue(lines.length >= 3);

    assertTrue(lines[0].startsWith("Draw:"));

    assertTrue(lines[1].startsWith("Foundation:"));
  }
}
