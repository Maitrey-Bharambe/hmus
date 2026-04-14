<div align="center">
  <img src="assets/hero_banner.png" alt="HMUS Hero Banner" width="800">

  # 🌌 HMUS — Hybrid Memory Universe Simulator
  
  **A high-fidelity, interactive simulator for modern Operating System Memory Management.**
  
  [![Java Version](https://img.shields.io/badge/Java-17%2B-blue.svg?style=for-the-badge&logo=java)](https://www.oracle.com/java/)
  [![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](https://opensource.org/licenses/MIT)
  [![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Linux%20%7C%20macOS-orange.svg?style=for-the-badge)](https://github.com/Maitrey-Bharambe/hmus)

  ---

  *Combining Segmentation and Paging into a unified, glassmorphic visual experience.*
</div>

## 📑 Overview

HMUS (Hybrid Memory Universe Simulator) is a Java-based educational tool designed to visualize the complexities of **Hybrid Memory Management**. It provides a real-time, threaded simulation of process lifecycles, address translations, and page replacement strategies.

## 🖼️ Visual Dashboard

> [!NOTE]
> **Developer Setup:** To see the live preview below, please ensure you have saved the screenshot as `assets/dashboard.png`.

<div align="center">
  <img src="assets/dashboard.png" alt="HMUS Dashboard Preview" width="900" style="border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.5);">
  <p><i>The "Shiny Blue Glass" dashboard in action during a Thrashing scenario.</i></p>
</div>

---

## 🚀 Key Features

### 🧠 Advanced MMU Engine
- **Hybrid Paging + Segmentation** — Full logical-to-physical address translation pipeline.
- **Dynamic Segments** — Each process manages its own `Code`, `Heap`, and `Stack`.
- **Intelligent Paging** — 256-byte fixed pages with full fault handling.
- **Live Algorithm Hot-Swap** — Switch between **FIFO**, **LRU**, and **Optimal** algorithms on the fly.

### 🌐 Simulation Ecosystem
- **Process Personalities** — Different memory patterns for `GAMING`, `EDITOR`, `SYSTEM`, and `CRITICAL` tasks.
- **Load Scenarios** — Experience `Heavy Load` and `Thrashing` effects in real-time.
- **Threaded Execution** — Asynchronous simulation loop ensures a smooth 60fps UI.

### 💎 Premium Interface
- **Animated RAM Grid** — 64 physical frames with color-coded process allocation and fault "flash" alerts.
- **Logical Pipeline Log** — Step-by-step breakdown of every memory access.
- **Sparkline Metrics** — Real-time performance tracking (Faults, Hit Ratio, RAM Load).

---

## 🛠️ Installation & Run Guide

To get started with HMUS, follow these simple steps:

### 1. Prerequisites
- **Java Development Kit (JDK) 17** or higher.
- A terminal (PowerShell, CMD, or Bash).

### 2. Launching the Simulator

#### 💻 Windows (Recommended)
Simply run the provided batch script from the project root:
```powershell
.\build.bat
```

#### 🍎 Linux / macOS
Grant execution permissions and run the shell script:
```bash
chmod +x build.sh
./build.sh
```

#### ⌨️ Manual Compilation
If you prefer to compile manually from the source:
```powershell
# Create output folder
mkdir out

# Compile all source files
dir /s /b src\*.java > sources.txt
javac -d out -sourcepath src @sources.txt

# Launch the simulator
java -cp out hmus.Main
```

---

## 🕹️ Simulation Controls

| Control | Description |
| :--- | :--- |
| **▶️ Resume / ⏸️ Pause** | Toggle the simulation tick engine. |
| **⏩ Step** | Advance exactly one tick for granular debugging. |
| **➕ Spawn** | Manually inject a process of a specific personality type. |
| **🕵️ Probe** | Interactively translate a logical address for any active process. |
| **📊 Inspect** | View detailed segment tables and page tables for a selected PID. |

---

## 🏗️ Architecture Stack

| Module | Core Responsibility |
| :--- | :--- |
| **`hmus.core`** | Memory models: Page, Frame, Segment, Pagetable, MMU. |
| **`hmus.engine`** | Threaded simulation loop and process lifecycle management. |
| **`hmus.ui`** | High-performance Swing implementation with custom "Blue Glass" theme. |
| **`hmus.analytics`** | Time-series data collection for live dashboard stats. |

---

<div align="center">
  Built with ❤️ for the OS Lab Presentation.<br>
  <b>HMUS v2.0 — The Future of Memory Visualization.</b>
</div>
