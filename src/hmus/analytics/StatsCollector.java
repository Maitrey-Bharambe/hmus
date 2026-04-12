package hmus.analytics;

import hmus.model.*;
import hmus.logic.MemoryManager;
import java.util.*;

/**
 * Collects and maintains a time-series of simulation statistics.
 */
public class StatsCollector {

    public static class Snapshot {
        public long tick;
        public long faults;
        public long hits;
        public double hitRatio;
        public double utilization;
        public double fragmentation;
        public int processCount;
        public int framesUsed;
        public int diskPageCount;
        public int tickFaults; // faults in this specific tick

        public Snapshot(long tick) { this.tick = tick; }
    }

    private final List<Snapshot> history = new ArrayList<>();
    private long lastFaultCount = 0;
    public static final int MAX_HISTORY = 200;

    public void snapshot(long tick, MemoryManager mm, List<SimProcess> procs) {
        Snapshot s = new Snapshot(tick);
        s.faults       = mm.getTotalFaults();
        s.hits         = mm.getTotalHits();
        s.hitRatio     = mm.getHitRatio();
        
        // Calculate Utilization
        int used = 0;
        Map<Integer, Integer> pidCounts = new HashMap<>();
        for (MemoryFrame f : mm.getFrames()) {
            if (f.occupied) {
                used++;
                pidCounts.merge(f.processId, 1, Integer::sum);
            }
        }
        s.framesUsed = used;
        s.utilization = (double) used / MemoryManager.FRAME_COUNT;
        
        // Calculate Fragmentation (crude metric: 1 - inverse of active pids)
        s.fragmentation = pidCounts.isEmpty() ? 0 : 1.0 - (1.0 / pidCounts.size());
        
        s.processCount = (int) procs.stream().filter(p -> p.alive).count();
        s.diskPageCount= mm.getDiskPages().size();
        s.tickFaults   = (int)(s.faults - lastFaultCount);
        lastFaultCount = s.faults;

        history.add(s);
        if (history.size() > MAX_HISTORY) history.remove(0);
    }

    public List<Snapshot> getHistory() { return Collections.unmodifiableList(history); }

    public Snapshot getLatest() {
        return history.isEmpty() ? null : history.get(history.size() - 1);
    }

    public int[] getRecentFaults(int n) {
        int[] arr = new int[n];
        int start = Math.max(0, history.size() - n);
        for (int i = start; i < history.size(); i++) {
            arr[i - start] = history.get(i).tickFaults;
        }
        return arr;
    }

    public String exportLog(List<String> eventLog) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== HMUS Simulation Export ===\n");
        sb.append(String.format("Total ticks: %d\n", history.size()));
        if (!history.isEmpty()) {
            Snapshot last = getLatest();
            sb.append(String.format("Total faults: %d | Total hits: %d\n", last.faults, last.hits));
            sb.append(String.format("Final hit ratio: %.1f%%\n", last.hitRatio * 100));
            sb.append(String.format("Final utilization: %.1f%%\n", last.utilization * 100));
        }
        sb.append("\n--- Tick History ---\n");
        for (Snapshot s : history) {
            sb.append(String.format("T%d: faults=%d hits=%d util=%.0f%% frag=%.0f%% procs=%d\n",
                s.tick, s.faults, s.hits,
                s.utilization * 100, s.fragmentation * 100, s.processCount));
        }
        sb.append("\n--- Event Log ---\n");
        eventLog.forEach(e -> sb.append(e).append("\n"));
        return sb.toString();
    }
}
