package hmus.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the complete result of a logical-to-physical address translation.
 */
public class AddressTranslation {
    public static class Step {
        public String label;
        public String detail;
        public StepType type;

        public enum StepType { INFO, HIT, FAULT, ERROR, RESULT }

        public Step(String label, String detail, StepType type) {
            this.label = label;
            this.detail = detail;
            this.type = type;
        }
    }

    public int pid;
    public SimProcess.ProcessType processType;
    public int segmentNumber;
    public int offset;
    public int pageNumber;
    public int pageOffset;
    public int frameNumber;
    public int physicalAddress;
    public boolean pageFault;
    public boolean segmentFault;
    public long tick;
    public List<Step> steps = new ArrayList<>();

    public boolean isSuccess() {
        return !pageFault && !segmentFault && physicalAddress >= 0;
    }

    public void addStep(String label, String detail, Step.StepType type) {
        steps.add(new Step(label, detail, type));
    }

    @Override
    public String toString() {
        return String.format("[T%d P%d] Seg%d Off%d -> Phys 0x%05X %s",
            tick, pid, segmentNumber, offset, physicalAddress,
            pageFault ? "[PAGE FAULT]" : segmentFault ? "[SEG FAULT]" : "[HIT]");
    }
}
