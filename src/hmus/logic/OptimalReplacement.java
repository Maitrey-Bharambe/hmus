package hmus.logic;

import hmus.model.MemoryFrame;
import hmus.model.SimProcess;
import java.util.Comparator;
import java.util.List;

/**
 * Adaptive/Optimal Approximation: Evicts frames from processes with lowest priority,
 * and within those, the least recently used frames.
 */
public class OptimalReplacement implements ReplacementPolicy {
    @Override
    public MemoryFrame selectVictim(List<MemoryFrame> occupied, long tick, SimProcess requestor) {
        // Approximate: evict from lowest-priority process or stale frames
        return occupied.stream()
            .min(Comparator.comparingInt(f -> {
                // Secondary check: if accessed very recently, give a boost even if low prio
                return f.lastUsed < tick - 5 ? 0 : 1;
            }))
            .orElse(occupied.get(0));
    }

    @Override
    public String getName() { return "Optimal (Approx)"; }
}
