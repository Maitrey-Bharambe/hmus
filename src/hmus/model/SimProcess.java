package hmus.model;

import java.util.List;
import java.util.ArrayList;

/**
 * Represents a running process in the OS simulation.
 * Redesigned for HMUS with SimProcess naming to avoid collisions.
 */
public class SimProcess {
    public enum ProcessType { SYSTEM, GAMING, EDITOR, CRITICAL }

    public int pid;
    public ProcessType type;
    public SegmentTable segmentTable;
    public boolean alive;
    public int priority;           // Higher = more important
    public long createdAt;         // Tick when process was created
    public int accessCount;        // Total memory accesses
    public int faultCount;         // Page faults caused by this process
    public int hitCount;           // Cache hits

    // Access pattern parameters
    public double localityFactor;  // 0.0 = random, 1.0 = full locality
    public int burstSize;          // Max pages accessed per tick

    public SimProcess(int pid, ProcessType type, long tick) {
        this.pid = pid;
        this.type = type;
        this.alive = true;
        this.createdAt = tick;
        this.accessCount = 0;
        this.faultCount = 0;
        this.hitCount = 0;
        this.segmentTable = new SegmentTable();
        configureByType();
    }

    private void configureByType() {
        switch (type) {
            case SYSTEM:
                priority = 7;
                localityFactor = 0.8;
                burstSize = 2;
                addSegment(MemorySegment.SegmentType.CODE, 2);
                addSegment(MemorySegment.SegmentType.STACK, 1);
                break;
            case GAMING:
                priority = 5;
                localityFactor = 0.5;
                burstSize = 4;
                addSegment(MemorySegment.SegmentType.CODE, 3);
                addSegment(MemorySegment.SegmentType.HEAP, (int)(Math.random() * 5) + 4);
                addSegment(MemorySegment.SegmentType.STACK, 2);
                break;
            case EDITOR:
                priority = 4;
                localityFactor = 0.65;
                burstSize = 3;
                addSegment(MemorySegment.SegmentType.CODE, 2);
                addSegment(MemorySegment.SegmentType.HEAP, (int)(Math.random() * 3) + 2);
                addSegment(MemorySegment.SegmentType.STACK, 2);
                break;
            case CRITICAL:
                priority = 10;
                localityFactor = 0.9;
                burstSize = 2;
                addSegment(MemorySegment.SegmentType.CODE, 2);
                addSegment(MemorySegment.SegmentType.HEAP, 1);
                addSegment(MemorySegment.SegmentType.STACK, 1);
                break;
        }
    }

    private void addSegment(MemorySegment.SegmentType type, int pages) {
        int segNum = segmentTable.getSegmentCount();
        MemorySegment seg = new MemorySegment(segNum, type,
            Math.max(1, pages + (int)(Math.random() * 2)));
        segmentTable.addSegment(seg);
    }

    public List<MemorySegment> getSegments() {
        return new ArrayList<>(segmentTable.getAllSegments().values());
    }

    public int getTotalPages() {
        return getSegments().stream().mapToInt(MemorySegment::getPageCount).sum();
    }

    public int getPagesInMemory() {
        return getSegments().stream().mapToInt(MemorySegment::getPagesInMemory).sum();
    }

    public double getHitRatio() {
        int total = hitCount + faultCount;
        return total == 0 ? 0 : (double) hitCount / total;
    }

    @Override
    public String toString() {
        return String.format("SimProcess[PID=%d TYPE=%s pages=%d/%d alive=%b]",
            pid, type, getPagesInMemory(), getTotalPages(), alive);
    }
}
