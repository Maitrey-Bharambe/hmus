package hmus.model;

/**
 * Represents a physical memory frame in RAM.
 * Redesigned for HMUS with MemoryFrame naming to avoid collisions with java.awt.Frame.
 */
public class MemoryFrame {
    public int frameNumber;
    public boolean occupied;
    public int processId;       // Which process owns this frame (-1 = free)
    public int pageNumber;      // Which page number is stored here
    public long loadTime;       // When this frame was loaded
    public long lastUsed;       // Last access time

    public MemoryFrame(int frameNumber) {
        this.frameNumber = frameNumber;
        this.occupied = false;
        this.processId = -1;
        this.pageNumber = -1;
        this.loadTime = 0;
        this.lastUsed = 0;
    }

    public void free() {
        this.occupied = false;
        this.processId = -1;
        this.pageNumber = -1;
        this.loadTime = 0;
        this.lastUsed = 0;
    }

    public void assign(int pid, int page, long time) {
        this.occupied = true;
        this.processId = pid;
        this.pageNumber = page;
        this.loadTime = time;
        this.lastUsed = time;
    }

    @Override
    public String toString() {
        return occupied
            ? String.format("MemoryFrame[%d] -> P%d Pg%d", frameNumber, processId, pageNumber)
            : String.format("MemoryFrame[%d] -> FREE", frameNumber);
    }
}
