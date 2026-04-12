package hmus.logic;

import hmus.model.MemoryFrame;
import hmus.model.SimProcess;
import java.util.List;

/**
 * Interface for page replacement algorithms.
 * Encapsulates the logic for choosing a victim frame during a page fault.
 */
public interface ReplacementPolicy {
    /**
     * Choose a victim frame from the occupied frames.
     * @param occupied  List of currently occupied physical frames.
     * @param tick      Current simulation tick.
     * @param requestor The process requesting a new page (for priority-based logic).
     * @return The frame selected for eviction.
     */
    MemoryFrame selectVictim(List<MemoryFrame> occupied, long tick, SimProcess requestor);
    
    /** Returns the human-readable name of the policy. */
    String getName();
}
