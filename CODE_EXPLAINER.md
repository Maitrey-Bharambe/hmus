# 🌌 HMUS: The Architecture of Memory
#### *A Comprehensive Technical Deep Dive into the Hybrid Memory Universe Simulator*

Welcome to the **Master Briefing** for the HMUS project. This document serves as a high-fidelity guide for engineers and researchers who wish to understand the inner workings of our Hybrid Memory Universe.

---

## 🎙️ Meet the Team

1.  **Myself (Core Logic Lead)**: The guardian of the MMU (Memory Management Unit). I oversee the mathematical precision of address translation and the replacement algorithms.
2.  **Om (Performance Architect)**: The conductor of the Simulation Engine. He manages concurrency, thread safety, and the adaptive intelligence of the simulation.
3.  **Harsh (UX & UI Specialist)**: The architect of the "Visual Presence." He ensures that the abstract data of the universe is rendered into a readable, beautiful, and interactive dashboard.

---

## 🏛️ Section I: The Foundation — Core Memory Logic
**Lead Engineer: Myself**

> "Memory is the fabric of space-time in our simulator. If the translation logic fails, the universe collapses into a Segment Fault."

### 1. The Hybrid Memory Model (Segmentation + Paging)
We don't just use simple paging; we use a **Combined Model**. This mirrors modern OS kernels like Linux or Windows.
- **Segmentation**: Provides logical grouping. A process has a **Code** segment (fixed), a **Heap** segment (dynamic), and a **Stack** segment.
- **Paging**: Provides physical efficiency. Each segment is broken into **256-byte pages**.

**The Translation Equation:**
$$PhysicalAddress = (Frame × PageSize) + (Offset \pmod{PageSize})$$

### 2. The `MemoryManager.translate()` Pipeline
Every time a process tries to "think" (access memory), it passes through this logic in `MemoryManager.java`:

1.  **Segment Validation**:
    - The `SegmentTable` is queried. 
    - **Step**: Is `offset < segment.limit`? If not, we throw a **Segment Violation**.
2.  **Paging Computation**:
    - `pageNum = offset / 256`
    - `pageOffset = offset % 256`
3.  **The RAM Check**:
    - We look at the `Page` object's `inMemory` flag.
    - **Page Hit**: We update the `lastUsed` timestamp and return the physical address.
    - **Page Fault**: We trigger the **Allocation & Eviction** logic.

### 3. Eviction Strategies (The "Survivor" Logic)
When the 64 RAM frames are full, the `evict()` method determines which page "dies" to make room for the new one:

- **FIFO (First-In, First-Out)**:
  - Selects the frame with the earliest `loadTime`.
  - Simple, but suffers from **Belady's Anomaly** (adding RAM can actually increase faults in some cases).
- **LRU (Least Recently Used)**:
  - Scans frame metadata for the minimum `lastUsed` timestamp.
  - Efficient for workloads with **Temporal Locality**.
- **The "Universe Optimal" (Approximation)**:
  - Since we can't truly predict the future, this algorithm checks the **Process Priority**.
  - It favors evicting pages from "Low Priority" background tasks (e.g., an Editor) to keep "Critical" system tasks alive.

```java
// Logic Core: The 'Alloc-or-Evict' decision
private Frame allocateFrame(Process proc, int pageNum, long tick) {
    for (Frame f : frames) {
        if (!f.occupied) {
            f.assign(proc.pid, pageNum, tick); // Found a free slot!
            return f;
        }
    }
    return evict(proc, pageNum, tick); // RAM is full, start the eviction
}
```

---

## ⚡ Section II: The Pulse — Simulation & Real-time Dynamics
**Lead Engineer: Om**

> "A simulator that doesn't feel 'real' is just a database. My engine ensures that processes behave like living entities with their own 'personalities'."

### 1. The Concurrency Engine
The `SimulationEngine` runs on a dedicated high-priority thread. 
- **Thread Safety**: We use `CopyOnWriteArrayList` for the process list and `AtomicLong` for the tick counter. This prevents memory corruption when the UI reads stats while the Engine is modifying them.
- **The Tick Pulse**: The interval changes dynamically. In **Thrashing Mode**, the simulation accelerates (300ms intervals) to show the chaotic failure of memory management.

### 2. Process "Personalities" (`ProcessType`)
Every PID is spawned with a profile that dictates how it behaves in the universe:
- **SYSTEM**: High priority, very small footprint, stays in one place (High Locality).
- **GAMING**: Huge memory footprint, unpredictable jumps across pages (Low Locality).
- **EDITOR**: Medium footprints, sequential memory movement (like reading a file).
- **CRITICAL**: Immortal pages that have the highest priority during eviction.

### 3. Adaptive Intelligence & Thrashing Control
In the `intelligentAllocation()` method, the system becomes "self-aware":
- If the **Hit Ratio** falls below **40%**, the universe recognizes a "Stress State" and switches everyone to **LRU**.
- If it falls below **20%**, it detects **Thrashing** (the system is spending more time swapping pages than working). It then forces the **Optimal Approximation** to aggressively protect critical frames.

```mermaid
graph LR
    subgraph "Simulation Engine"
    A[Tick] --> B{Spawn?}
    B --> C[Run Processes]
    C --> D[Access Memory]
    D --> E[Record Stats]
    end
    E --> F[UI Dashboard]
    F --> G{User Input}
    G --> A
```

---

## 🎨 Section III: The Vision — Dashboard & Visual Experience
**Lead Engineer: Harsh**

> "My goal is to make the unseen seen. We transform 16,384 bytes of simulated RAM into a vibrant, interactive ecosystem."

### 1. The Event Bridge (Observer Pattern)
The UI doesn't "poll" the memory logic; it **listens**. We've implemented a `MemoryEventListener` bridge.
- When the `MemoryManager` detects a fault, it fires an event.
- The `RAMPanel` catches this and executes a `flashFault()` animation. This avoids tight coupling between the backend and the frontend.

### 2. High-Fidelity UI Components
- **The RAM Grid (`RAMPanel`)**:
  - Each of the 64 frames is a custom-rendered cell.
  - **Dynamic Highlights**: We cache the Process-Type to quickly color a cell (e.g., Neon Blue for System, Hot Pink for Critical).
- **The Disk / Swap Space (`DiskPanel`)**:
  - Shows the "Banishment" list. When a page is evicted by my logic, it appears here in real-time, showing which process it belongs to.
- **The Pulse Dashboard (`DashboardPanel`)**:
  - Uses the `StatsCollector` to render a living "Heartbeat" graph. It shows the **Hit Ratio** and **Fragmentation** as rolling percentages.

### 3. Aesthetics & Glassmorphism
The UI uses a curated color palette:
- **Background**: `#F1EFE8` (Off-white silk)
- **Borders**: `#D3D1C7` (Frosted glass)
- **Status Badges**: We use compound borders and semi-transparent backgrounds to create a "Premium App" feel.

> "A developer should be able to look at the screen and immediately 'feel' if the system is thrashing by the speed of the red flashes and the drop in the hit-ratio curve."

---

### 📝 Technical Summary Table

| Feature | Detailed Responsibility | Internal Component | Lead |
| :--- | :--- | :--- | :--- |
| **Translation** | Logical Segments → Physical Frames | `MemoryManager` | Myself |
| **Logic Flow** | Bounds Checks & Page Indexing | `AddressTranslation` | Myself |
| **Concurrency** | Thread Scheduling & Ticks | `SimulationEngine` | Om |
| **Behavior** | Process Personality & Locality | `Process` | Om |
| **Visuals** | Frame Grid & Animations | `RAMPanel` | Harsh |
| **Analytics** | Hit Rate & Fragmentation Stats | `StatsCollector` | Harsh |

---
*Deep Dive Documentation for HMUS. Final Revision. © 2026.*
