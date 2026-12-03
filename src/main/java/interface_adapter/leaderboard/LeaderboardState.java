package interface_adapter.leaderboard;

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

    public List<PodiumSlot> getPodium() {
        return podium;
    }

    public List<Row> getRows() {
        return rows;
    }

    public Row getYouRow() {
        return youRow;
    }

    public String getMessage() {
        return message;
    }

    /**
     * One of the three podium places.
     */
    public static final class PodiumSlot {
        private final String name;
        private final String winsText;

        public PodiumSlot(String name, String winsText) {
            this.name = name;
            this.winsText = winsText;
        }

        public String getName() {
            return name;
        }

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

        public Row(String rankText, String name, String winsText, boolean currentPlayer) {
            this.rankText = rankText;
            this.name = name;
            this.winsText = winsText;
            this.currentPlayer = currentPlayer;
        }

        public String getRankText() {
            return rankText;
        }

        public String getName() {
            return name;
        }

        public String getWinsText() {
            return winsText;
        }

        public boolean isCurrentPlayer() {
            return currentPlayer;
        }
    }
}
