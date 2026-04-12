package hmus.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Segment Table: maps a segment number to a MemorySegment descriptor.
 */
public class SegmentTable {
    private final Map<Integer, MemorySegment> segmentMap = new LinkedHashMap<>();

    public void addSegment(MemorySegment segment) {
        segmentMap.put(segment.segmentNumber, segment);
    }

    public MemorySegment getSegment(int segmentNumber) {
        return segmentMap.get(segmentNumber);
    }

    public boolean hasSegment(int segmentNumber) {
        return segmentMap.containsKey(segmentNumber);
    }

    public Map<Integer, MemorySegment> getAllSegments() {
        return segmentMap;
    }

    public int getSegmentCount() {
        return segmentMap.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("SegmentTable{\n");
        segmentMap.values().forEach(s -> sb.append("  ").append(s).append("\n"));
        sb.append("}");
        return sb.toString();
    }
}
