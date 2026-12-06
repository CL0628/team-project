package interface_adapter.ingame;

import entity.card.Card;
import entity.card.CardColor;
import entity.card.CardType;
import entity.card.ColoredCard;
import entity.card.NumberCard;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.Objects;
import javax.imageio.ImageIO;

/**
 * Loads card images from application resources.
 */
public class CardImageProvider {

    /**
     * Loads the image for the given card.
     *
     * @param card the card whose image to load
     * @return the card image
     * @throws NullPointerException if the card is null
     * @throws IllegalStateException if the image is missing or cannot be read
     */
    public BufferedImage getImage(Card card) {
        Objects.requireNonNull(card, "Card cannot be null.");

        final String path = getImagePath(card);
        final URL imageUrl = CardImageProvider.class.getResource(path);
        if (imageUrl == null) {
            throw new IllegalStateException("Card image resource not found: " + path);
        }

        try {
            final BufferedImage image = ImageIO.read(imageUrl);
            if (image == null) {
                throw new IllegalStateException("Card image resource is not a supported image: "
                        + path);
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read card image resource: "
                    + path, exception);
        }
    }


    /**
    * Returns the resource path for the given card's image.
    *
    * @param card the card whose image path to find
    * @return the image resource path
    */
    private String getImagePath(Card card) {
        final CardType cardType = card.getCardType();
        if (cardType == CardType.WILD) {
            return "/cards/wild/wild.png";
        }
        if (cardType == CardType.WILD_DRAW_FOUR) {
            return "/cards/wild/wild_draw_four.png";
        }
        if (!(card instanceof ColoredCard)) {
            throw new IllegalArgumentException("Unsupported card type: " + cardType);
        }

        final CardColor color = ((ColoredCard) card).getColor();
        final String colorName = Objects.requireNonNull(color,
                        "Colored card color cannot be null.")
                .name().toLowerCase(Locale.ROOT);
        final String face = cardType == CardType.NUMBER
                ? Integer.toString(((NumberCard) card).getNumber())
                : cardType.name().toLowerCase(Locale.ROOT);
        return "/cards/" + colorName + "/" + colorName + "_" + face + ".png";
    }
}
