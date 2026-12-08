package interfaceadapter.leaderboard;

import java.util.List;

/**
 * Everything the leaderboard screen shows, already formatted as text.
 * Immutable: the presenter makes a new one for each update.
 */
public final class LeaderboardState {

    private final List<PodiumSlot> podium;
    private final List<Row> rows;
    private final Row youRow;
    private final String message;

    /**
     * Creates a state.
     *
     * @param podium  up to three slots, 1st place first
     * @param rows    the players below the podium
     * @param youRow  the logged-in player's row when they aren't already listed, or null
     * @param message text to show in the list (empty board or error), or null
     */
    public LeaderboardState(List<PodiumSlot> podium, List<Row> rows, Row youRow, String message) {
        this.podium = List.copyOf(podium);
        this.rows = List.copyOf(rows);
        this.youRow = youRow;
        this.message = message;
    }

    /**
     * Creates the state shown before anything has loaded.
     *
     * @return an empty state
     */
    public static LeaderboardState empty() {
        return new LeaderboardState(List.of(), List.of(), null, null);
    }

    /**
     * Returns the podium places.
     *
     * @return up to three slots, 1st place first; never null
     */
    public List<PodiumSlot> getPodium() {
        return podium;
    }

    /**
     * Returns the rows listed beside the podium.
     *
     * @return the players below the podium, in rank order; never null
     */
    public List<Row> getRows() {
        return rows;
    }

    /**
     * Returns the logged-in player's own row, shown at the bottom of the list.
     *
     * @return the player's row, or null if they are already listed or have no entry
     */
    public Row getYouRow() {
        return youRow;
    }

    /**
     * Returns the text to show in place of the list.
     *
     * @return a message such as an empty-board notice or an error, or null if there is none
     */
    public String getMessage() {
        return message;
    }

    /**
     * One of the three podium places.
     */
    public static final class PodiumSlot {
        private final String name;
        private final String winsText;

        /**
         * Creates a podium slot.
         *
         * @param name     the player's display name
         * @param winsText the player's wins, formatted for display (for example "12 wins")
         */
        public PodiumSlot(String name, String winsText) {
            this.name = name;
            this.winsText = winsText;
        }

        /**
         * Returns the player's display name.
         *
         * @return the name shown on the podium
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the player's wins as display text.
         *
         * @return the formatted wins text
         */
        public String getWinsText() {
            return winsText;
        }
    }

    /**
     * One row in the list beside the podium.
     */
    public static final class Row {
        private final String rankText;
        private final String name;
        private final String winsText;
        private final boolean currentPlayer;

        /**
         * Creates a row.
         *
         * @param rankText      the rank, formatted for display (for example "#4")
         * @param name          the player's display name
         * @param winsText      the player's wins, formatted for display
         * @param currentPlayer true if this row belongs to the logged-in player
         */
        public Row(String rankText, String name, String winsText, boolean currentPlayer) {
            this.rankText = rankText;
            this.name = name;
            this.winsText = winsText;
            this.currentPlayer = currentPlayer;
        }

        /**
         * Returns the rank as display text.
         *
         * @return the formatted rank
         */
        public String getRankText() {
            return rankText;
        }

        /**
         * Returns the player's display name.
         *
         * @return the name shown in the row
         */
        public String getName() {
            return name;
        }

        /**
         * Returns the player's wins as display text.
         *
         * @return the formatted wins text
         */
        public String getWinsText() {
            return winsText;
        }

        /**
         * Tells whether this row belongs to the logged-in player, so the view can highlight it.
         *
         * @return true if this is the current player's row
         */
        public boolean isCurrentPlayer() {
            return currentPlayer;
        }
    }
}