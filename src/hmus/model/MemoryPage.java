package hmus.model;

/**
 * Represents a single page in a process's virtual address space.
 * Redesigned for HMUS with MemoryPage naming.
 */
public class MemoryPage {
    public int pageNumber;       // Index within the segment's page table
    public int frameNumber;      // Physical frame in RAM (-1 = not in memory)
    public boolean inMemory;     // True = loaded in RAM, False = on disk
    public long loadTime;        // Tick when this page was loaded
    public long lastUsed;        // Last access tick

    public MemoryPage(int pageNumber) {
        this.pageNumber = pageNumber;
        this.frameNumber = -1;
        this.inMemory = false;
        this.loadTime = 0;
        this.lastUsed = 0;
    }

    @Override
    public String toString() {
        return String.format("MemoryPage[%d -> Frame %s]", pageNumber, 
            inMemory ? String.valueOf(frameNumber) : "DISK");
    }
}
