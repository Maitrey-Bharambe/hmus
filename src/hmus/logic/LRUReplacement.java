package hmus.logic;

import hmus.model.MemoryFrame;
import hmus.model.SimProcess;
import java.util.Comparator;
import java.util.List;

public class LRUReplacement implements ReplacementPolicy {
    @Override
    public MemoryFrame selectVictim(List<MemoryFrame> occupied, long tick, SimProcess requestor) {
        return occupied.stream()
            .min(Comparator.comparingLong(f -> f.lastUsed))
            .orElse(occupied.get(0));
    }

    @Override
    public String getName() { return "LRU"; }
}
