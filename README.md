# Team Project

# Project Name: UNO Desktop!

## Team Information

### Team Members
- Catherine Li
- Judy Dai
- Hejie Guan
- Yunjie Zhu
---

## Project Description

### Domain: Entertainment

Project Description: a digital version of UNO game!

---

## User Stories

### MVP User Stories

#### Account Management and Game Statistics

1. As a player, I want to sign up and log in to my account so that the games I play will be recorded in my account statistics.
2. As a player, I want to play with a computer bot so that I can play UNO even when I can't find other players.
3. As a player, I want my gameplay statistics and rank to be stored so that I can check them later on the "Game Stats" page.

#### Gameplay UI Features

4. As a player, I want to see the winner when a round ends so that I know the results.
5. As a player, I want an indicator of whose turn it is so that I can keep track of what is happening in the game.
6. As a player, I want to know the direction of turns so that I know who I can play cards against.
7. As a player, I want to see the winner when a round ends so that I know the results.

#### UNO Rules

8. As a player, I should be able to declare "UNO" when I only have one card left so that I do not have to draw a penalty card.
9. As a player, I want to draw a card when I have no playable cards so that I can continue playing.
10. As a player, if I have any playable cards, I should be able to play one on my turn so that I can get rid of cards.

**Playable cards include:**
- Playing a card that matches the colour (red, blue, green, or yellow).
- Playing a card that matches the number (0–9).
- Playing a card that matches the symbol or action (Wild, Skip, Reverse, +2, or Wild +4).

**Additional card actions:**
- As a player, I want to choose the colour of a Wild or Wild +4 card when I play one so that other players have to play a card of that colour, or draw 4 cards if it is a Wild +4.
- As a player, I want to play a +2 card when it is playable so that the next player draws 2 cards.
- As a player, I want to play a Skip card when it is playable so that the next player's turn is skipped.
- As a player, I want to play a Reverse card when it is playable so that the turn direction is reversed, and play goes to the previous player instead of the next.

### Additional User Story

#### Online Gameplay

1. As a player, I want to play with other users online so that I can play with my friends.
2. As a player, I want a countdown timer that displays how much time is left in my turn.

#### Interactive Features

3. As a player, I want to throw eggs and tomatoes at other players' avatars so that the game feels more interactive.

#### Customization

4. As a player, I want to be able to draw or upload my own avatar so that I can customize my gaming experience.
5. As a player, I want to customize my game lobby music so that I can enjoy music that matches my preferences.
6. As a player, I want to customize the UNO background so that I can personalize the game's appearance.
7. As a player, I want to modify the "UNO" audio so that I can customize my gaming experience.

#### Accessibility

8. As a player, I want to view the game rules so that I can learn how to play.
9. As a player who has difficulty distinguishing colours, I want cards to display colour labels or symbols so that I can identify them easily.

---

## Use Cases

# UNO Game – Use Cases

### 1. LoginUseCase

- **Primary Actor:** User
- **Precondition:** User account exists.
- **Trigger:** User opens the app.
- **Main Success Scenario:**
    1. User inputs their username and password.
    2. System checks the account information.
    3. Login is successful.
    4. User enters the game lobby.
- **Extensions:**
    - **User does not have an account:** User clicks the sign-up button.
    - **User inputs an incorrect username or password:** System displays a notification, and the user retries logging in.

### 2. LogOutUseCase

- **Primary Actor** — Player
- **Precondition** — The player is logged in and is in the game lobby.
- **Trigger** — The player clicks their username in the lobby to log out.
- **Main Success Scenario**
    1. The system clears the current login session.
    2. The system resets the login form and clears the player-specific information displayed in the lobby, statistics, and game results views.
    3. The system returns the player to the login screen.
- **Success Outcome** — The player is logged out and their account and saved statistics are retained.
- **Extensions** — None.

### 3. SignUpUseCase

- **Primary Actor** — User
- **Precondition** — The user is on the login screen.
- **Trigger** — The user clicks the "Sign Up" link.
- **Main Success Scenario**
    1. The system displays the sign-up form.
    2. The user enters a username, a password, and the same password again, then clicks "Sign Up."
    3. The system checks that the username and password are present, the username has no leading or trailing whitespace, the passwords match, and the username is available.
    4. The system creates and saves the account with zero games played.
    5. The system returns the user to the login screen with their new username filled in.
- **Success Outcome** — The new account is ready to log in.
- **Extensions**
    - **Invalid details or username already taken** — The system displays an error on the sign-up form, and the user can correct the details and try again.
    - **User chooses to log in instead** — The user clicks "Log in" to return to the login screen without creating an account.

### 4. StartGame

- **Primary Actor:** User
- **Precondition:** The user is on the main menu.
- **Trigger:** The user selects "Start Game" (or "Play with Bots" if multiplayer is added).
- **Main Success Scenario:**
    1. The player clicks "Start Game."
  2. The system creates a new game with the player and bots.
  3. The system shuffles and deals the cards.
  4. The system starts the first turn.
- **Success Outcome:** Game begins.

### 5. CompleteGame

- **Primary Actor:** None (event-triggered use case)
- **Preconditions:**
    - A game is currently in progress.
    - A player has met the winning condition.
- **Trigger:** A player plays their final card, causing the game to end.
- **Main Success Scenario:**
    1. The game determines the winner.
    2. The system calculates the statistics resulting from the game.
    3. The system updates the relevant player's statistics.
    4. The system saves the updated statistics.
    5. The system displays the game results.
- **Success Outcome:** The app successfully updates player statistics and displays the round result.

### 6. ViewPlayerStats

- **Primary Actor:** Player
- **Preconditions:**
    - Player account exists.
    - Player is logged in.
- **Trigger:** Player clicks the "Check Stats" button in the lobby view.
- **Main Success Scenario:**
    1. Player clicks the "Check Stats" button.
    2. Player enters the Player Stats view.
- **Success Outcome:** Statistics of the currently logged-in player are displayed in the app.
- **Extensions:**
    1. Player clicks the "Exit" button.
    2. Player returns to the lobby view.
    3. Use case ends.

### 7. Play Card

- **Primary Actor:** User
- **Precondition:** The user has a playable card.
    - **Playable cards include:**
        1. A card that matches the current colour (red, blue, green, or yellow).
        2. A card that matches the current number (0–9).
        3. A card that matches the current symbol or action (Wild, Skip, Reverse, +2, or Wild +4).
- **Trigger:** Player plays a card from their hand.
- **Main Success Scenario:**
    1. User picks a card.
    2. System assesses whether the card is playable.
       1. System checks 
    3. If the card is playable, the system allows the player to play it.
- **Extensions:**
    - **Wild / Wild +4 Card:**
        - As a player, I want to decide the colour of a Wild or Wild +4 card when I play one so that other players have to play a card of that colour.
        - **Success:**
            - Wild +4: The player going next picks up 4 cards, their turn is skipped, and the player who played the card selects a colour.
            - Wild: The player selects a colour.
    - **+2 Card:**
        - As a player, I want to place down a +2 card when it is playable so that the next player picks up 2 cards.
        - **Success:** The player going next picks up 2 cards, and their turn is skipped.
    - **Skip Card:**
        - As a player, I want to place down a Skip card when it is playable so that it skips the next player's turn.
        - **Success:** The next player's turn is skipped.
    - **Reverse Card:**
        - As a player, I want to place down a Reverse card when it is playable so that the turn goes to the previous player instead of the next.
        - **Success:** The turn switches to the previous player, and the direction of play is reversed.
    - **Unplayable Card:**
        - User picks an unplayable card.
        - System displays an error message.
        - [Incomplete: remaining steps not provided.]

### 8. Draw Card

- **Primary Actor:** User
- **Precondition:** The player has no playable cards, or they wish to draw a card for strategic purposes.
- **Trigger:** The user clicks the deck.
- **Main Success Scenario:**
    1. The player picks up one card.
- **Extensions:** N/A
- **Success Outcome:** The player picks up one card.

### 9. Declare UNO

- **Primary Actor:** User
- **Precondition:** The player has only one card left in their hand.
- **Trigger:** User clicks the UNO button that appears when they have one card left in their hand.
- **Main Success Scenario:**
    1. The user declares UNO.
- **Extensions:**
    - Another player calls UNO before the user does.
    - The user picks up 2 penalty cards.
    - The game continues.
- **Success Outcome:** User wins the game.

### 10. BotTurns

- **Primary Actor** — Computer-controlled player
- **Preconditions**
    - A game is in progress and the current player is a bot.
    - No UNO declaration window is open.
- **Trigger** — The game schedules the bot's turn after a short delay.
- **Main Success Scenario**
    1. The system checks the bot's hand for playable cards, taking any pending draw penalty into account.
    2. The bot plays the first playable card in its hand. For a Wild card, it chooses the colour it has most often in its hand.
    3. The system applies the card's effects and checks whether the bot won. If the game continues, the system advances the turn. The bot declares UNO automatically if it has one card left.
    4. The system saves the updated game state and refreshes the table with a message describing the bot's action.
- **Extensions**
    - **No playable card** — The bot draws one card or the full pending draw penalty. The system clears the penalty and passes the turn.
    - **Another bot is next** — The game schedules that bot's turn automatically.
- **Success Outcome** — The table shows the result of the bot's turn, and play continues with the next player or ends if the bot won.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Catherine | playcard, startGame <br/> Entities: Card, Deck|
| Judy | signup, login, leaderboard <br/> Entities:  |
| Eric | viewplayerstats, completegame, logout <br/> Entities: Game, GameSettings|
| Yunjie Zhu   | botturns, declareUno, drawCard <br/> Entities: Player, BotPlayer|

---

## Entities

### Card
![card.png](diagrams/card.png)

Represents an individual UNO card and serves as the abstract base entity for all card types.

- Class Relationships:
  - ColoredCard and WildCard directly extend Card.
  - NumberCard, DrawTwoCard, SkipCard, and ReverseCard extend ColoredCard.
  - WildDrawFourCard extends WildCard.

### Deck
![deck.png](diagrams/deck.png)

Represents the draw pile of cards.# Deck Class
- **Purpose:** Manages the UNO deck and card availability.
- **Representation:** Stores cards in `cardPile`; the list's end is the top of the deck, and its front is the bottom.
- **`shuffle()`** — Randomly shuffles the cards.
- **`drawCards(int n)`** — Removes and returns `n` cards from the top of the deck.
- **`addCard(Card card)`** — Adds a card to the top of the deck.
- **`DealCards(int numCards, List<Player> players)`** — Deals the specified number of cards to each player.

### Player

![player.png](diagrams/player.png)

Represents an individual UNO player.

- Stores the player's ID, hand of cards, and whether UNO has been declared.
- `takeCards(List<Card>)`: Adds cards to the hand and resets UNO declaration.
- `playCard(int)`: Removes and returns a card by hand index; resets UNO declaration.
- `getId()`, `getHand()`: Returns the ID and a copy of the hand.
- `hasDeclaredUno()`, `declareUno()`: Checks or records UNO declaration.

### BotPlayer

Extends `Player` and represents a bot player.

- Constructor initializes the bot with an ID and starting hand.
- `chooseCard(List<Card>)`: Selects the first playable card; throws an exception if none are available.
- `chooseColour()`: Chooses the colour most common in the bot's hand; ties follow the order in `CardColor`.

### Game

![game.png](diagrams/game.png)

Represents a single UNO game and manages its current state, including players, card piles, turn order, direction, and active colour.

- **Class Relationships:**
    - Uses `Player`, `Deck`, `Card`, `CardColor`, `Direction`, and `GameSetting`.
    - Supports both human players and bot players.

- **Game State:**
    - Stores a unique game ID, game settings, players, draw pile, and discard pile.
    - Tracks the current player, direction of play, active colour, pending skip, and winner.
    - Supports 2–4 players.

- **Turn Management:**
    - `getCurrentPlayer()`, `getNextPlayer()`: Returns the current or next player.
    - `advanceTurn()`: Advances the turn according to the current direction and pending skip.
    - `reverseDirection()`: Reverses the direction of play; skips the opponent in a two-player game.
    - `skipNextPlayer()`: Marks the next player to be skipped.

- **Card Management:**
    - `canPlayCard(Card)`: Checks whether a card can be played.
    - `addToDiscardPile(Card)`: Adds a played card and updates the active colour for coloured cards.
    - `getTopDiscard()`: Returns the top card of the discard pile.
    - `drawCardsForCurrentPlayer(int)`, `drawCardsForNextPlayer(int)`: Intended to draw cards for the current or next player; not yet implemented.

- **Game Status:**
    - `checkForWinner()`: Records the current player as the winner if their hand is empty.
    - `isFinished()`, `getWinnerId()`: Checks whether the game has finished and returns the winner's ID.

- **Accessors:**
    - Provides getters for game ID, settings, players, draw pile, discard pile, current player index, direction, and active colour.

### GameSettings

![gameSetting.png](diagrams/gameSetting.png)

Represents the configuration of a UNO game, used to initialize a new game.

- **Attributes:**
    - `numBots`: Stores the number of bot players.
    - `cardsDealt`: Stores the number of cards dealt to each player at the start of the game.

- **Constructor:**
    - `gameSetting(int numBots, int cardsDealt)`: Initializes the game settings with the specified number of bots and cards dealt.

- **Methods:**
    - `getNumBots()`, `getCardsDealt()`: Returns the current number of bots and cards dealt.
    - `setNumBots(int)`, `setCardsDealt(int)`: Updates the number of bots and cards dealt.

---

## API Usage

UNO Desktop uses the LootLocker Game API for a shared wins leaderboard. When the online leaderboard is configured and a player opens it, the app submits their saved win total if it is greater than zero, then loads the top nine entries and the signed-in player's rank. LootLocker guest sessions identify leaderboard players by username. UNO Desktop account credentials and game statistics are stored locally in `players.csv`.

Guest sessions, score submission, and rank lookups are documented in the [LootLocker Game API reference](https://ref.lootlocker.com/game-api/).

### Enable the online leaderboard

1. In the LootLocker Web Console, create a Player Leaderboard with the key `uno_leaderboard`. Sort scores in descending order and allow score submissions from the Game API. [LootLocker leaderboard setup](https://docs.lootlocker.com/game-systems/leaderboards/how-to/configure-leaderboard-in-web-console/)
2. Set `LOOTLOCKER_GAME_KEY` in the app's environment or create `lootlocker.properties` in the app's working directory with `game_key=YOUR_LOOTLOCKER_GAME_KEY`. The environment variable takes precedence.

If neither setting supplies a game key, the app ranks the accounts in `players.csv` locally.

---

## How to Run

Install JDK 11 or newer and Maven. From the project root, run the following command to open UNO Desktop.

```sh
mvn compile exec:java -Dexec.mainClass=Main
```

Sign up or log in, then select **Start Game** in the lobby to play against bots.

### Screenshots

![Login and sign-up screen](diagrams/loginSignupView.png)

![Game lobby](diagrams/lobbyView.png)

![Game setup screen](diagrams/startgameView.png)

![UNO game in progress](diagrams/ingameView.png)

![Game results screen](diagrams/gameCompleteView.png)

![Player statistics screen](diagrams/playerstatsview.png)

![Wins leaderboard](diagrams/leaderboardView.png)
