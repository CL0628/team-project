package entity;


import entity.card.Card;
import entity.card.CardColor;
import entity.card.ColoredCard;
import entity.card.DrawTwoCard;
import entity.card.NumberCard;
import entity.card.ReverseCard;
import entity.card.SkipCard;
import entity.card.WildCard;
import entity.card.WildDrawFourCard;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


/**
 * Represents a single UNO game and maintains its current state.
 *
 * <p>Stores the game configuration, participating players, draw pile,
 * discard pile, current player, turn direction, and active colour.
 * Players may be either human players or computer-controlled bots.
 *
 * <p>The players, deck, first discard, and initial colour are supplied
 * when the game is created. Each game receives a unique identifier.
 *
 * <p>Provides access to game state and supports advancing the turn
 * in the current direction. User interface interactions, bot decisions,
 * and persistent data storage are handled outside this class.
 */

public class Game {
    // Unique identifier for this game.
    private final String gameId;
    // Configuration for this game, such as bot count and initial hand size.
    private final GameSetting settings;
    // Players in seating order, including both humans and bots.
    private final List<Player> players;
    // Manages the draw pile and discard pile.
    private final CardPileManager cardPileManager;
    // Manages turn order, direction and pending skip effects.
    private final TurnManager turnManager;


    // Active color that cards must match, unless another rule allows play.
    private CardColor currentColor;
    // ID of the winning player; null while no winner has been recorded.
    private String winnerId;
    private Player pendingUnoPlayer;
    private String unoWindowId;
    private int pendingDrawCount = 0;

    /**
     * Creates a game using the supplied players, deck and initial discard.
     * The first player starts the game in the clockwise direction.
     *
     * <p>Copies the configuration and player-list structure. The supplied
     * player objects, deck and first discard are shared rather than cloned.
     * Players should already have their initial hands before play begins.
     *
     * @param settings     the configuration used to initialize the game
     * @param players      the human and bot players in turn order
     * @param drawPile     the deck from which players draw cards
     * @param firstDiscard the initial top card, already removed from the deck
     * @param initialColor the active colour established by the starting rules
     * @throws NullPointerException     if a required argument or player is null
     * @throws IllegalArgumentException if there are fewer than two or more than four players
     */
    public Game(GameSetting settings,
                List<Player> players,
                Deck drawPile,
                Card firstDiscard,
                CardColor initialColor) {
        /*to make sure that the inputs are avalible.*/
        Objects.requireNonNull(settings, "Settings cannot be null.");
        Objects.requireNonNull(players, "Players cannot be null.");
        /*to make sure game start with min 2 max 4 players, both human and bot count as a player.*/
        if (players.size() < 2 || players.size() > 4) {
            throw new IllegalArgumentException(
                    "A game needs 2 to 4 players.");
        }
        this.settings = new GameSetting(settings.getNumBots(), settings.getCardsDealt());
        this.players = List.copyOf(players);
        this.gameId = UUID.randomUUID().toString();

        this.cardPileManager = new CardPileManager(drawPile, firstDiscard);

        this.turnManager = new TurnManager(this.players.size());
        this.currentColor = Objects.requireNonNull(initialColor, "Initial color cannot be null.");

    }

    /**
     * Returns the identifier assigned to this game.
     *
     * @return this game's identifier
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns an independent copy of this game's configuration.
     * Changes to the returned object do not change the stored configuration.
     *
     * @return a copy of the game settings
     */
    public GameSetting getSettings() {
        return new GameSetting(settings.getNumBots(),
                settings.getCardsDealt());
    }

    /**
     * Returns the unmodifiable player list in turn order.
     * The player objects themselves remain shared and can change during play.
     *
     * @return the players participating in this game
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns the shared draw pile used by this game.
     *
     * @return the game's deck, not a copy
     */
    public Deck getDrawPile() {
        return cardPileManager.getDrawPile();
    }

    /**
     * Returns an unmodifiable snapshot of the discard-pile list.
     * The last element is the top card; card objects are not cloned.
     *
     * @return a snapshot of the discarded cards
     */
    public List<Card> getDiscardPile() {
        return cardPileManager.getDiscardPile();
    }

    /**
     * Returns the current player's zero-based position in the player list.
     *
     * @return the current player's index
     */
    public int getCurrentPlayerIndex() {
        return turnManager.getCurrentPlayerIndex();
    }

    /**
     * Returns the current direction of play.
     *
     * @return CLOCKWISE or ANTICLOCKWISE
     */
    public Direction getDirection() {
        return turnManager.getDirection();
    }

    /**
     * Returns the active colour used when checking card matches.
     * This may differ from the top card's own colour after a wild card is played.
     *
     * @return the current active colour
     */
    public CardColor getCurrentColor() {
        return currentColor;
    }

    /**
     * Returns the player whose turn it currently is.
     *
     * @return the current human or bot player
     */
    public Player getCurrentPlayer() {
        return players.get(turnManager.getCurrentPlayerIndex());
    }

    public Player getNextPlayer() {
        return players.get(turnManager.getNextPlayerIndex());
    }

    /**
     * Returns the top card of the discard pile without removing it.
     *
     * @return the most recently discarded card
     */
    public Card getTopDiscard() {
        return cardPileManager.getTopDiscard();
    }

    /**
     * Advances to the next player in the current direction.
     * If a skip is pending, moves two positions and then clears the skip flag.
     *
     * <p>This method does not choose or play a card for the next player.
     *
     * @throws IllegalStateException if a player has already won
     */
    public void advanceTurn() {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot advance the turn after the game has finished.");
        }
        turnManager.advanceTurn();
    }

    /**
     * Records the current player as the winner if their hand is empty.
     *
     * <p>Call after applying card effects and before advancing the turn.
     * An already recorded winner is left unchanged.
     *
     * @throws NullPointerException if the winning player's ID is null
     */
    public void checkForWinner() {
        if (winnerId != null) {
            return;
        }

        final Player currentPlayer = getCurrentPlayer();
        if (currentPlayer.getHand().isEmpty()) {
            winnerId = Objects.requireNonNull(
                    currentPlayer.getId(), "Winner ID cannot be null.");
        }
    }

    /**
     * Returns whether a winner has already been recorded.
     *
     * @return true if a winner has been recorded, otherwise false
     */
    public boolean isFinished() {
        return winnerId != null;
    }


    /**
     * Returns the recorded winning player's identifier.
     *
     * @return the winner's ID, or null if no winner has been recorded
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Returns the number of cards owed as a pending draw penalty.
     *
     * @return the accumulated draw penalty, or zero if none is pending
     */
    public int getPendingDrawCount() {
        return pendingDrawCount;
    }

    /**
     * Adds four cards to the pending draw penalty.
     */
    public void stackDrawFour() {
        pendingDrawCount += 4;
    }

    /**
     * Adds two cards to the pending draw penalty.
     */
    public void stackDrawTwo() {
        pendingDrawCount += 2;
    }

    /**
     * Clears the pending draw penalty.
     */
    public void clearPendingDraw() {
        pendingDrawCount = 0;
    }

    /**
     * Marks one player to be skipped on the next call to advanceTurn().
     * The current player is not changed immediately. Repeated calls before
     * advancing still mark only one player to be skipped.
     *
     * @throws IllegalStateException if a winner has already been recorded
     */
    public void skipNextPlayer() {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot skip a player after the game has finished.");
        }

        turnManager.skipNextPlayer();
    }

    /**
     * Reverses the direction of play without immediately advancing the turn.
     * In a two-player game, also marks the opponent to be skipped according
     * to this game's adopted Reverse rule.
     *
     * @throws IllegalStateException if a winner has already been recorded
     */
    public void reverseDirection() {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot reverse direction after the game has finished.");
        }

        turnManager.reverseDirection();
    }

    /**
     * Updates the active color used for matching cards.
     * Does not modify the top card or advance the turn.
     *
     * @param newColor the new active color
     * @throws IllegalStateException if a winner has already been recorded
     * @throws NullPointerException  if newColor is null
     */
    public void changeColor(CardColor newColor) {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot change colour after the game has finished.");
        }

        currentColor = Objects.requireNonNull(
                newColor, "New colour cannot be null.");
    }

    /**
     * Adds an already played card to the discard pile.
     * A colored card becomes the source of the active color. For a wild
     * card, the active color is left unchanged until changeColor() is called.
     *
     * <p>The caller must first validate the play and remove the card from
     * the player's hand. This method does not apply special effects,
     * check for a winner or advance the turn.
     *
     * @param card the card to add to the discard pile
     * @throws IllegalStateException if a winner has already been recorded
     * @throws NullPointerException  if card or a colored card's color is null
     */
    public void addToDiscardPile(Card card) {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot discard a card after the game has finished.");
        }

        Objects.requireNonNull(card, "Card cannot be null.");

        CardColor nextColor = currentColor;

        if (card instanceof ColoredCard) {
            nextColor = Objects.requireNonNull(
                    ((ColoredCard) card).getColor(),
                    "Card colour cannot be null.");
        }

        cardPileManager.addToDiscardPile(card);
        currentColor = nextColor;
    }

    /**
     * Checks whether the current player can play the given card.
     *
     * @param card the card to check
     * @return true if the card is playable
     */
    public boolean canPlayCard(Card card) {
        Objects.requireNonNull(card, "Card cannot be null.");

        if (pendingDrawCount > 0) {

            if (getTopDiscard() instanceof DrawTwoCard) {
                return card instanceof DrawTwoCard
                        || card instanceof WildDrawFourCard;
            }

            return card instanceof WildDrawFourCard;
        }

        Card topCard = getTopDiscard();

        if (card instanceof ColoredCard) {
            ColoredCard coloredCard = (ColoredCard) card;
            if (coloredCard.getColor() == currentColor) {
                return true;
            }
        }

        if (card instanceof NumberCard && topCard instanceof NumberCard) {
            return ((NumberCard) card).getNumber()
                    == ((NumberCard) topCard).getNumber();
        }

        if (card instanceof ReverseCard && topCard instanceof ReverseCard) {
            return true;
        }

        if (card instanceof SkipCard && topCard instanceof SkipCard) {
            return true;
        }

        return card instanceof WildCard;
    }

    /**
     * Draws cards for the current player without advancing the turn.
     *
     * @param count the number of cards to draw
     * @throws IllegalArgumentException if count is negative
     * @throws IllegalStateException    if the game has finished
     *                                  or the draw pile contains too few cards
     */
    public void drawCardsForCurrentPlayer(int count) {
        if (count < 0) {
            throw new IllegalArgumentException(
                    "Card count cannot be negative.");
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot draw cards after the game has finished.");
        }

        if (count == 0) {
            return;
        }

        final Deck drawPile = getDrawPile();

        if (drawPile.size() < count) {
            throw new IllegalStateException(
                    "There are not enough cards to draw.");
        }

        final List<Card> drawnCards = drawPile.drawCards(count);
        getCurrentPlayer().takeCards(drawnCards);
    }

    /**
     * Draws cards for the next player without advancing the turn.
     * Intended for draw-two and draw-four effects.
     *
     * @param count the number of cards to draw
     */
    public void drawCardsForNextPlayer(int count) {
        if (count < 0) {
            throw new IllegalArgumentException(
                    "Card count cannot be negative.");
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot draw cards after the game has finished.");
        }

        if (count == 0) {
            return;
        }

        final Deck drawPile = getDrawPile();

        if (drawPile.size() < count) {
            throw new IllegalStateException(
                    "There are not enough cards to draw.");
        }

        final List<Card> drawnCards = drawPile.drawCards(count);
        getNextPlayer().takeCards(drawnCards);
    }

    /**
     * Opens a UNO declaration window for a player with one card.
     *
     * @param player the player who needs to declare UNO
     */
    public void openUnoWindow(Player player) {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot open a UNO window after the game has finished.");
        }

        if (!players.contains(player)) {
            throw new IllegalArgumentException(
                    "The player is not in this game.");
        }

        if (player.getHand().size() != 1 || player.hasDeclaredUno()) {
            throw new IllegalStateException(
                    "The player does not need to declare UNO.");
        }

        pendingUnoPlayer = player;
        unoWindowId = UUID.randomUUID().toString();
    }

    /**
     * Returns the player waiting to declare UNO.
     *
     * @return the pending player, or null if no window is open
     */
    public Player getPendingUnoPlayer() {
        return pendingUnoPlayer;
    }

    /**
     * Returns the current UNO declaration window's ID.
     *
     * @return the window ID, or null if no window is open
     */
    public String getUnoWindowId() {
        return unoWindowId;
    }

    /**
     * Closes the UNO declaration window.
     */
    public void closeUnoWindow() {
        pendingUnoPlayer = null;
        unoWindowId = null;
    }

    /**
     * Applies a two-card penalty if the pending player has not declared UNO.
     *
     * @return true if a penalty was applied, otherwise false
     */
    public boolean applyPendingUnoPenalty() {
        if (isFinished()) {
            throw new IllegalStateException(
                    "Cannot apply a UNO penalty after the game has finished.");
        }

        if (pendingUnoPlayer == null) {
            return false;
        }

        if (pendingUnoPlayer.hasDeclaredUno()
                || pendingUnoPlayer.getHand().size() != 1) {
            closeUnoWindow();
            return false;
        }

        final Deck drawPile = getDrawPile();

        if (drawPile.size() < 2) {
            throw new IllegalStateException(
                    "There are not enough cards to draw.");
        }

        final List<Card> penaltyCards = drawPile.drawCards(2);
        pendingUnoPlayer.takeCards(penaltyCards);

        closeUnoWindow();
        return true;
    }

}