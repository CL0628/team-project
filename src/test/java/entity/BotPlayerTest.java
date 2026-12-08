package entity;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.NumberCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the bot's card and colour choices.
 */
public class BotPlayerTest {

    @Test
    void chooseCardReturnsTheOnlyPlayableCard() {
        final Card card = new NumberCard(CardColor.BLUE, 5);
        final BotPlayer bot = new BotPlayer("bot1", List.of(card));

        assertSame(card, bot.chooseCard(List.of(card)));
    }

    @Test
    void chooseCardRejectsEmptyOptionsWithoutChangingHand() {
        final Card card = new NumberCard(CardColor.BLUE, 5);
        final BotPlayer bot = new BotPlayer("bot1", List.of(card));

        assertThrows(IllegalArgumentException.class, () -> bot.chooseCard(List.of()));
        assertEquals(List.of(card), bot.getHand());
    }

    @Test
    void chooseColourReturnsMostCommonColourWithoutChangingHand() {
        final List<Card> hand = List.of(
                new NumberCard(CardColor.RED, 1),
                new NumberCard(CardColor.BLUE, 2),
                new NumberCard(CardColor.BLUE, 3),
                new NumberCard(CardColor.GREEN, 4));
        final BotPlayer bot = new BotPlayer("bot1", hand);

        assertEquals(CardColor.BLUE, bot.chooseColour());
        assertEquals(hand, bot.getHand());
    }

    @Test
    void chooseColourBreaksTiesUsingEnumOrderRatherThanHandOrder() {
        final BotPlayer bot = new BotPlayer("bot1", List.of(
                new NumberCard(CardColor.BLUE, 1),
                new NumberCard(CardColor.GREEN, 2)));

        assertEquals(CardColor.GREEN, bot.chooseColour());
    }

    @Test
    void chooseColourIgnoresWildCards() {
        final BotPlayer bot = new BotPlayer("bot1", List.of(
                new WildCard(), new WildDrawFourCard(),
                new NumberCard(CardColor.YELLOW, 2)));

        assertEquals(CardColor.YELLOW, bot.chooseColour());
    }

    @Test
    void chooseColourDefaultsToRedWithOnlyWildCards() {
        final BotPlayer bot = new BotPlayer("bot1",
                List.of(new WildCard(), new WildDrawFourCard()));

        assertEquals(CardColor.RED, bot.chooseColour());
    }

    @Test
    void chooseColourDefaultsToRedWithEmptyHand() {
        final BotPlayer bot = new BotPlayer("bot1", List.of());

        assertEquals(CardColor.RED, bot.chooseColour());
    }

    @Test
    void chooseColourUsesTheCurrentHandAfterCardsAreTakenAndPlayed() {
        final BotPlayer bot = new BotPlayer("bot1",
                List.of(new NumberCard(CardColor.RED, 1)));
        bot.takeCards(List.of(new NumberCard(CardColor.BLUE, 2),
                new NumberCard(CardColor.BLUE, 3)));

        assertEquals(CardColor.BLUE, bot.chooseColour());

        bot.playCard(1);
        bot.playCard(1);

        assertEquals(CardColor.RED, bot.chooseColour());
    }
}
