package klondike.view;

import java.io.IOException;
import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;

/**
 * A textual view implementation for the Klondike solitaire game.
 * This view displays the game state in a text-based format.
 */
public class KlondikeTextualView implements TextualView {
  private final KlondikeModel<?> model;
  private final Appendable appendable;

  /**
   * Constructs a textual view for the given Klondike model.
   *
   * @param model the Klondike game model
   */
  public KlondikeTextualView(KlondikeModel<?> model, Appendable appendable) {
    this.model = model;
    this.appendable = appendable;
  }

  /**
   * Constructs a textual view for the given Klondike model.
   *
   * @param model the Klondike game model
   */
  public KlondikeTextualView(KlondikeModel<?> model) {
    this.model = model;
    this.appendable = System.out;
  }

  @Override
  public void render() throws IOException {
    appendable.append(this.toString());
  }


  @Override
  public String toString() {
    if (!isGameStarted()) {
      return "";
    }

    StringBuilder sb = new StringBuilder();
    appendDrawCards(sb);
    appendFoundationPiles(sb);
    appendCascadePiles(sb);
    return sb.toString();
  }

  private boolean isGameStarted() {
    try {
      model.getNumPiles();
      return true;
    } catch (IllegalStateException e) {
      return false;
    }
  }

  private void appendDrawCards(StringBuilder sb) {
    sb.append("Draw: ");
    List<? extends Card> drawCards = model.getDrawCards();
    if (drawCards.isEmpty()) {
    } else {
      for (int i = 0; i < drawCards.size(); i++) {
        if (i > 0) {
          sb.append(", ");
        }
        sb.append(drawCards.get(i).toString());
      }
    }
    sb.append("\n");
  }

  private void appendFoundationPiles(StringBuilder sb) {
    sb.append("Foundation: ");
    int numFoundations = model.getNumFoundations();
    for (int i = 0; i < numFoundations; i++) {
      if (i > 0) {
        sb.append(", ");
      }
      Card topCard = model.getCardAt(i);
      if (topCard == null) {
        sb.append("<none>");
      } else {
        sb.append(topCard.toString());
      }
    }
    sb.append("\n");
  }

  private void appendCascadePiles(StringBuilder sb) {
    int numPiles = model.getNumPiles();
    int maxHeight = model.getNumRows();

    for (int row = 0; row < maxHeight; row++) {
      for (int pile = 0; pile < numPiles; pile++) {

        int pileHeight = model.getPileHeight(pile);

        if (row >= pileHeight) {
          if (pileHeight == 0 && row == 0) {
            sb.append("  X");
          } else {
            sb.append("   ");
          }
          continue;
        }

        boolean isVisible = model.isCardVisible(pile, row);

        String cardStr;
        if (!isVisible) {
          cardStr = "  ?";
        } else {
          Card card = model.getCardAt(pile, row);
          String cardText = card.toString();
          if (cardText.length() == 2) {
            cardStr = " " + cardText;
          } else if (cardText.length() == 1) {
            cardStr = "  " + cardText;
          } else {
            cardStr = cardText;
          }
        }

        sb.append(cardStr);
      }

      if (row < maxHeight - 1) {
        sb.append("\n");
      }
    }
  }
}