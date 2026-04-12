# HMUS — Hybrid Memory Universe Simulator

A high-fidelity Dynamic Memory Management Simulator in Java combining
Segmentation + Paging into a unified, interactive system.

---

## Features

### Memory Management Engine
- **Segmentation** — Code, Heap, Stack segments per process
- **Paging** — each segment divided into fixed 256-byte pages
- **Combined Segmentation + Paging** — full logical address translation
- **Page Replacement Algorithms** — FIFO, LRU, Optimal (switchable live)
- **Segment fault & Page fault handling**

### Simulation Engine
- Java threads simulate concurrent process execution
- Process lifecycle: spawn, run, terminate
- Process personality types: SYSTEM, GAMING, EDITOR, CRITICAL
- Scenarios: Normal, Heavy Load, Thrashing

### UI (Java Swing)
- **RAM Grid** — 64 frames, color-coded per process, fault flash animation
- **Address Translation Log** — step-by-step logical→physical translation
- **Process Panel** — segment bars (Code/Heap/Stack) with resident ratio
- **Disk Panel** — evicted pages in virtual memory / swap space
- **Performance Dashboard** — faults, hit ratio, utilization, fragmentation + sparkline chart

---

## Requirements

- Java 17 or later (uses switch expressions)
- No external libraries required

---

## Build & Run

### Option 1: Using the build script (Linux/macOS)
```bash
chmod +x build.sh
./build.sh
```

### Option 2: Manual compilation (all platforms)
```bash
# Create output directory
mkdir out

# Compile (from project root)
javac -d out -sourcepath src $(find src -name "*.java")

# Run
java -cp out hmus.Main
```

### Option 3: Windows batch
```cmd
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out -sourcepath src @sources.txt
java -cp out hmus.Main
```

### Option 4: IntelliJ IDEA / Eclipse
1. Open the project root as a new Java project
2. Mark `src/` as the Sources Root
3. Run `hmus.Main`

---

## Project Structure

```
HMUS/
├── src/
│   └── hmus/
│       ├── Main.java                        ← Entry point
│       ├── core/
│       │   ├── Page.java                    ← Virtual page
│       │   ├── Frame.java                   ← Physical RAM frame
│       │   ├── Segment.java                 ← Memory segment (Code/Heap/Stack)
│       │   ├── PageTable.java               ← Page → Frame mapping
│       │   ├── SegmentTable.java            ← Segment number → Segment
│       │   ├── Process.java                 ← Process with personality
│       │   ├── AddressTranslation.java      ← Translation result + steps
│       │   └── MemoryManager.java           ← MMU kernel (FIFO/LRU/OPT)
│       ├── simulation/
│       │   └── SimulationEngine.java        ← Threaded simulation loop
│       ├── analytics/
│       │   └── StatsCollector.java          ← Time-series stats + export
│       └── ui/
│           ├── MainWindow.java              ← Main Swing window
│           ├── RAMPanel.java                ← Animated frame grid
│           ├── ProcessPanel.java            ← Process + segment view
│           ├── DiskPanel.java               ← Virtual memory / swap
│           ├── TranslationLogPanel.java     ← Step-by-step translation log
│           └── DashboardPanel.java          ← Metrics + sparkline
├── build.sh                                 ← Build & run script (Linux/macOS)
└── README.md
```

---

## Controls

| Control        | Action                                           |
|----------------|--------------------------------------------------|
| Pause / Resume | Pause or resume simulation ticks                 |
| Step >         | Advance exactly one tick (for step-by-step mode) |
| + Process      | Manually spawn a process of chosen type          |
| Algorithm      | Switch replacement algorithm live (FIFO/LRU/OPT) |
| Scenario       | Switch simulation load scenario                  |
| Export Log     | Save full simulation log to a text file          |

---

## Address Translation (Step-by-Step)

```
Logical Address: (segmentNumber=1, offset=512)
  -> SEGMENT LOOKUP    SegmentTable[1]
  -> SEGMENT FOUND     "Heap" base=0x10000 limit=1536
  -> PAGING            page=2 offset=0  (512 / 256)
  -> PAGE HIT          Frame 17 (cached)    [or PAGE FAULT -> evict -> load]
  -> PHYSICAL ADDR     0x011000  (frame 17 * 256 + 0)
```

---

## OS Concepts Demonstrated

| Concept                  | Where                                  |
|--------------------------|----------------------------------------|
| Segmentation             | Segment.java, SegmentTable.java        |
| Paging                   | Page.java, PageTable.java              |
| Combined Seg + Paging    | MemoryManager.translate()              |
| Page Fault Handling      | MemoryManager.allocateFrame/evict()    |
| FIFO Replacement         | MemoryManager.evict() case FIFO        |
| LRU Replacement          | MemoryManager.evict() case LRU         |
| Optimal Approximation    | MemoryManager.evict() case OPTIMAL     |
| Virtual Memory / Swap    | MemoryManager.DiskPage, DiskPanel      |
| Process Isolation        | Each process has its own SegmentTable  |
| Thrashing                | SimulationEngine THRASHING mode        |
| Intelligent Allocation   | SimulationEngine.intelligentAllocation |
| Multithreading           | SimulationEngine (ScheduledExecutor)   |
