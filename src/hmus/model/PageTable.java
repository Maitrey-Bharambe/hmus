package hmus.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Page Table: maps a virtual page number to a physical frame number.
 */
public class PageTable {
    // pageNumber -> frameNumber (-1 = not in memory / on disk)
    private final Map<Integer, Integer> pageToFrameMap = new LinkedHashMap<>();

    public void addEntry(int pageNumber, int frameNumber) {
        pageToFrameMap.put(pageNumber, frameNumber);
    }

    public void updateEntry(int pageNumber, int frameNumber) {
        pageToFrameMap.put(pageNumber, frameNumber);
    }

    /** Returns frame number, or -1 if page is not in memory (page fault) */
    public int getFrame(int pageNumber) {
        return pageToFrameMap.getOrDefault(pageNumber, -1);
    }

    public boolean isInMemory(int pageNumber) {
        return getFrame(pageNumber) != -1;
    }

    public void invalidate(int pageNumber) {
        pageToFrameMap.put(pageNumber, -1);
    }

    public Map<Integer, Integer> getAll() {
        return pageToFrameMap;
    }

    @Override
    public String toString() {
        return "PageTable" + pageToFrameMap.toString();
    }
}
