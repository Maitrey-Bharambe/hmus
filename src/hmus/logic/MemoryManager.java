package hmus.logic;

import hmus.model.*;
import java.util.*;

/**
 * The central Memory Management Unit (MMU) logic.
 * Orchestrates address translation and page replacement.
 */
public class MemoryManager {

    // ---- Configuration ----
    public static final int FRAME_COUNT = 64;
    public static final int PAGE_SIZE   = 256; 

    // ---- Physical Memory ----
    private final MemoryFrame[] frames = new MemoryFrame[FRAME_COUNT];

    // ---- Disk / Swap Space ----
    private final List<DiskPage> diskPages = new ArrayList<>();

    // ---- State ----
    private ReplacementPolicy policy = new FIFOReplacement();
    private long currentTick = 0;

    // ---- Stats ----
    private long totalFaults = 0;
    private long totalHits   = 0;

    // ---- Listeners ----
    private final List<MemoryEventListener> listeners = new ArrayList<>();

    public interface MemoryEventListener {
        void onPageFault(int pid, int segNum, int pageNum, int frameNum);
        void onPageHit(int pid, int segNum, int pageNum, int frameNum);
        void onPageEvicted(int pid, int pageNum, int fromFrame);
        void onTranslation(AddressTranslation result);
    }

    public static class DiskPage {
        public int processId;
        public int pageNumber;
        public SimProcess.ProcessType processType;
        public DiskPage(int pid, int page, SimProcess.ProcessType t) {
            processId = pid; pageNumber = page; processType = t;
        }
    }

    public MemoryManager() {
        for (int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = new MemoryFrame(i);
        }
    }

    // ========== Address Translation ==========

    public AddressTranslation translate(SimProcess proc, int segmentNum, int offset) {
        AddressTranslation result = new AddressTranslation();
        result.pid = proc.pid;
        result.processType = proc.type;
        result.segmentNumber = segmentNum;
        result.offset = offset;
        result.tick = currentTick;

        result.addStep("SEGMENT LOOKUP", String.format("Segment table[%d]", segmentNum), AddressTranslation.Step.StepType.INFO);

        MemorySegment seg = proc.segmentTable.getSegment(segmentNum);
        if (seg == null) {
            result.segmentFault = true;
            result.addStep("SEGMENT FAULT", "Segment not found", AddressTranslation.Step.StepType.ERROR);
            totalFaults++;
            proc.faultCount++;
            notifyTranslation(result);
            return result;
        }

        if (offset >= seg.limit) {
            result.segmentFault = true;
            result.addStep("BOUNDS VIOLATION", "Offset exceeded limit", AddressTranslation.Step.StepType.ERROR);
            totalFaults++;
            proc.faultCount++;
            notifyTranslation(result);
            return result;
        }

        int pageNum = offset / PAGE_SIZE;
        int pageOffset = offset % PAGE_SIZE;
        result.pageNumber = pageNum;
        result.pageOffset = pageOffset;

        MemoryPage page = seg.pages.get(pageNum);

        if (!page.inMemory) {
            result.pageFault = true;
            totalFaults++;
            proc.faultCount++;
            result.addStep("PAGE FAULT", "Page not in RAM", AddressTranslation.Step.StepType.FAULT);

            MemoryFrame frame = allocateFrame(proc, pageNum, currentTick);
            page.frameNumber = frame.frameNumber;
            page.inMemory = true;
            page.loadTime = currentTick;
            page.lastUsed = currentTick;
            seg.pageTable.updateEntry(pageNum, frame.frameNumber);
            diskPages.removeIf(d -> d.processId == proc.pid && d.pageNumber == pageNum);

            result.frameNumber = frame.frameNumber;
            result.addStep("PAGE LOADED", "Frame " + frame.frameNumber + " assigned", AddressTranslation.Step.StepType.HIT);
            notifyFault(proc.pid, segmentNum, pageNum, frame.frameNumber);
        } else {
            totalHits++;
            proc.hitCount++;
            page.lastUsed = currentTick;
            MemoryFrame frame = frames[page.frameNumber];
            if (frame != null) frame.lastUsed = currentTick;

            result.frameNumber = page.frameNumber;
            result.addStep("PAGE HIT", "Frame " + page.frameNumber + " accessed", AddressTranslation.Step.StepType.HIT);
            notifyHit(proc.pid, segmentNum, pageNum, page.frameNumber);
        }

        result.physicalAddress = result.frameNumber * PAGE_SIZE + pageOffset;
        result.addStep("PHYSICAL ADDR", String.format("0x%05X", result.physicalAddress), AddressTranslation.Step.StepType.RESULT);

        proc.accessCount++;
        notifyTranslation(result);
        return result;
    }

    private MemoryFrame allocateFrame(SimProcess proc, int pageNum, long tick) {
        for (MemoryFrame f : frames) {
            if (!f.occupied) {
                f.assign(proc.pid, pageNum, tick);
                return f;
            }
        }
        return evict(proc, pageNum, tick);
    }

    private MemoryFrame evict(SimProcess proc, int newPageNum, long tick) {
        List<MemoryFrame> occupied = new ArrayList<>();
        for (MemoryFrame f : frames) if (f.occupied) occupied.add(f);

        MemoryFrame victim = policy.selectVictim(occupied, tick, proc);

        notifyEvicted(victim.processId, victim.pageNumber, victim.frameNumber);
        diskPages.add(new DiskPage(victim.processId, victim.pageNumber, SimProcess.ProcessType.SYSTEM));

        victim.assign(proc.pid, newPageNum, tick);
        return victim;
    }

    public void freeProcess(SimProcess proc) {
        for (MemoryFrame f : frames) {
            if (f.occupied && f.processId == proc.pid) f.free();
        }
        diskPages.removeIf(d -> d.processId == proc.pid);
        for (MemorySegment seg : proc.getSegments()) {
            seg.pages.forEach(p -> { p.inMemory = false; p.frameNumber = -1; });
            seg.pageTable.getAll().replaceAll((k, v) -> -1);
        }
    }

    // ========== Accessors ==========
    public MemoryFrame[] getFrames() { return frames; }
    public List<DiskPage> getDiskPages() { return diskPages; }
    public long getTotalFaults() { return totalFaults; }
    public long getTotalHits() { return totalHits; }
    public long getCurrentTick() { return currentTick; }
    public String getPolicyName() { return policy.getName(); }

    public void setPolicy(ReplacementPolicy policy) { this.policy = policy; }
    public void setCurrentTick(long tick) { this.currentTick = tick; }

    public double getHitRatio() {
        long total = totalHits + totalFaults;
        return total == 0 ? 0 : (double) totalHits / total;
    }

    public void addListener(MemoryEventListener l) { listeners.add(l); }
    private void notifyFault(int pid, int seg, int page, int frame) { listeners.forEach(l -> l.onPageFault(pid, seg, page, frame)); }
    private void notifyHit(int pid, int seg, int page, int frame) { listeners.forEach(l -> l.onPageHit(pid, seg, page, frame)); }
    private void notifyEvicted(int pid, int page, int frame) { listeners.forEach(l -> l.onPageEvicted(pid, page, frame)); }
    private void notifyTranslation(AddressTranslation t) { listeners.forEach(l -> l.onTranslation(t)); }
}
