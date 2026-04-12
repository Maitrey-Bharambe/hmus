package hmus.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a memory segment for a process.
 * Redesigned for HMUS with MemorySegment naming.
 */
public class MemorySegment {
    public enum SegmentType { CODE, HEAP, STACK }

    public int segmentNumber;
    public SegmentType type;
    public String name;
    public int base;            // Base address in virtual space
    public int limit;           // Maximum valid offset (in bytes)
    public List<MemoryPage> pages;    // Pages within this segment
    public PageTable pageTable; // Maps page numbers to frame numbers

    public static final int PAGE_SIZE = 256; // bytes per page

    public MemorySegment(int segmentNumber, SegmentType type, int sizeInPages) {
        this.segmentNumber = segmentNumber;
        this.type = type;
        this.name = type.name().charAt(0) + type.name().substring(1).toLowerCase();
        this.base = segmentNumber * 0x10000; // virtual base address
        this.limit = sizeInPages * PAGE_SIZE;
        this.pages = new ArrayList<>();
        this.pageTable = new PageTable();
        for (int i = 0; i < sizeInPages; i++) {
            MemoryPage p = new MemoryPage(i);
            pages.add(p);
            pageTable.addEntry(i, -1); // not yet mapped
        }
    }

    /** Returns page count in this segment */
    public int getPageCount() { return pages.size(); }

    /** Returns how many pages are currently in RAM */
    public int getPagesInMemory() {
        return (int) pages.stream().filter(p -> p.inMemory).count();
    }

    /** Resident ratio: pages in RAM / total pages */
    public double getResidentRatio() {
        return pages.isEmpty() ? 0 : (double) getPagesInMemory() / pages.size();
    }

    @Override
    public String toString() {
        return String.format("MemorySegment[%d:%s base=0x%X limit=%d pages=%d/%d in RAM]",
            segmentNumber, name, base, limit, getPagesInMemory(), getPageCount());
    }
}
