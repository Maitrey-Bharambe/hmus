package hmus.logic;

import hmus.model.MemoryFrame;
import hmus.model.SimProcess;
import java.util.Comparator;
import java.util.List;

public class FIFOReplacement implements ReplacementPolicy {
    @Override
    public MemoryFrame selectVictim(List<MemoryFrame> occupied, long tick, SimProcess requestor) {
        return occupied.stream()
            .min(Comparator.comparingLong(f -> f.loadTime))
            .orElse(occupied.get(0));
    }

    @Override
    public String getName() { return "FIFO"; }
}
