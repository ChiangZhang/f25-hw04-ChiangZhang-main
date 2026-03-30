package klondike;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import klondike.controller.KlondikeTextualController;
import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for KlondikeTextualController basic function.
 */
public class KlondikeTextualControllerTests {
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

  /**
   * Test game starts and can be quit.
   */
  @Test
  public void testGameStartAndQuit() throws IOException {
    StringReader input = new StringReader("q");
    StringWriter output = new StringWriter();
    KlondikeTextualController controller = new KlondikeTextualController(input, output);

    controller.playGame(model, deck, false, 7, 3);

    assertTrue(output.toString().contains("Game quit!"));
    assertTrue(output.toString().contains("Score:"));
  }

  /**
   * Test invalid command handling.
   */
  @Test
  public void testInvalidCommandHandling() throws IOException {
    StringReader input = new StringReader("invalid\nq");
    StringWriter output = new StringWriter();
    KlondikeTextualController controller = new KlondikeTextualController(input, output);

    controller.playGame(model, deck, false, 7, 3);

    assertTrue(output.toString().contains("Invalid move. Play again."));
  }

  /**
   * Test quitting mid-command.
   */
  @Test
  public void testQuitMidCommand() throws IOException {
    StringReader input = new StringReader("mpp 1 q");
    StringWriter output = new StringWriter();
    KlondikeTextualController controller = new KlondikeTextualController(input, output);

    controller.playGame(model, deck, false, 7, 3);

    assertTrue(output.toString().contains("Game quit!"));
  }

  /**
   * Test all command types are recognized.
   */
  @Test
  public void testAllCommandsRecognized() throws IOException {
    StringReader input = new StringReader("md 1\nmpf 1 1\nmdf 1\ndd\nq");
    StringWriter output = new StringWriter();
    KlondikeTextualController controller = new KlondikeTextualController(input, output);

    controller.playGame(model, deck, false, 7, 3);

    String result = output.toString();
    assertTrue(result.contains("Game quit!"));
  }
}