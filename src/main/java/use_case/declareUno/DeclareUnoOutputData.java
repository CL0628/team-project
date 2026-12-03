package use_case.declareUno;

import use_case.ingame.InGameSnapshot;

/**
 * The output data for a successful UNO declaration.
 */
public class DeclareUnoOutputData {

    private final InGameSnapshot inGameSnapshot;

    /**
     * Creates the output data.
     *
     * @param inGameSnapshot the game state after declaring UNO
     */
    public DeclareUnoOutputData(InGameSnapshot inGameSnapshot) {
        this.inGameSnapshot = inGameSnapshot;
    }

    public InGameSnapshot getInGameSnapshot() {
        return inGameSnapshot;
    }
}
