package hmus.engine;

import hmus.model.*;
import hmus.logic.*;
import hmus.analytics.StatsCollector;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Simulation Engine — drives the entire OS memory simulation.
 */
public class SimulationEngine {

    public enum SimulationMode { NORMAL, HEAVY_LOAD, THRASHING }

    // ---- Core Systems ----
    private final MemoryManager memoryManager;
    private final StatsCollector statsCollector;
    private final List<SimProcess> processes = new CopyOnWriteArrayList<>();

    // ---- Simulation State ----
    private final AtomicLong tick = new AtomicLong(0);
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean paused  = new AtomicBoolean(false);
    private SimulationMode mode = SimulationMode.NORMAL;

    // ---- Threading ----
    private ScheduledExecutorService scheduler;
    private final Object stepLock = new Object();

    // ---- PID Counter ----
    private final AtomicInteger pidCounter = new AtomicInteger(1);

    // ---- Random ----
    private final Random rng = new Random();

    // ---- UI Callbacks ----
    private Runnable onTickComplete;
    private java.util.function.Consumer<String> onLog;

    // ---- Scenario Tuning ----
    private static final Map<SimulationMode, Integer> TICK_INTERVAL_MS = Map.of(
        SimulationMode.NORMAL,     800,
        SimulationMode.HEAVY_LOAD, 500,
        SimulationMode.THRASHING,  300
    );

    public SimulationEngine(MemoryManager mm, StatsCollector sc) {
        this.memoryManager = mm;
        this.statsCollector = sc;
    }

    public void start() {
        if (running.get()) return;
        running.set(true);
        paused.set(false);
        log("Simulation started in " + mode + " mode");
        startScheduler();
    }

    public void pause() {
        paused.set(true);
        log("Simulation paused at tick " + tick.get());
    }

    public void resume() {
        paused.set(false);
        synchronized (stepLock) { stepLock.notifyAll(); }
        log("Simulation resumed");
    }

    public void stop() {
        running.set(false);
        if (scheduler != null) scheduler.shutdownNow();
    }

    public void step() {
        paused.set(true);
        executeTick();
    }

    private void startScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) scheduler.shutdownNow();
        int interval = TICK_INTERVAL_MS.getOrDefault(mode, 800);
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "HMUS-Scheduler");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            if (running.get() && !paused.get()) {
                executeTick();
            }
        }, 0, interval, TimeUnit.MILLISECONDS);
    }

    private void executeTick() {
        long t = tick.incrementAndGet();
        memoryManager.setCurrentTick(t);

        spawnIfNeeded(t);

        for (SimProcess proc : processes) {
            if (proc.alive) {
                int accesses = computeAccessCount(proc);
                for (int i = 0; i < accesses; i++) {
                    performRandomAccess(proc, t);
                }
            }
        }

        terminateIfNeeded(t);
        intelligentAllocation();

        statsCollector.snapshot(t, memoryManager, processes);

        if (onTickComplete != null) {
            SwingUtilities_invoke(onTickComplete);
        }
    }

    private void performRandomAccess(SimProcess proc, long tick) {
        List<MemorySegment> segs = proc.getSegments();
        if (segs.isEmpty()) return;

        int segIdx = (rng.nextDouble() < proc.localityFactor) ? 0 : rng.nextInt(segs.size());
        MemorySegment seg = segs.get(segIdx);
        if (seg.limit <= 0) return;

        int offset;
        if (mode == SimulationMode.THRASHING) {
            offset = rng.nextInt(seg.limit);
        } else {
            int hotPage = rng.nextInt(seg.pages.size());
            int hotBase = hotPage * MemorySegment.PAGE_SIZE;
            int spread  = (int)(seg.limit * (1.0 - proc.localityFactor));
            offset = Math.min(seg.limit - 1, Math.max(0, hotBase + rng.nextInt(Math.max(1, spread)) - spread / 2));
        }

        memoryManager.translate(proc, segIdx, offset);
    }

    private int computeAccessCount(SimProcess proc) {
        int base = proc.burstSize;
        return switch (mode) {
            case THRASHING -> base * 4 + rng.nextInt(3);
            case HEAVY_LOAD -> base * 2 + rng.nextInt(2);
            default -> base + rng.nextInt(2);
        };
    }

    private void spawnIfNeeded(long tick) {
        double spawnRate = switch (mode) {
            case THRASHING -> 0.75;
            case HEAVY_LOAD -> 0.50;
            default -> 0.25;
        };
        int maxProcs = switch (mode) {
            case THRASHING -> 12;
            case HEAVY_LOAD -> 8;
            default -> 5;
        };

        if (processes.size() < maxProcs && rng.nextDouble() < spawnRate) {
            SimProcess.ProcessType type = SimProcess.ProcessType.values()[rng.nextInt(SimProcess.ProcessType.values().length)];
            spawnProcess(type, tick);
        }
    }

    private void terminateIfNeeded(long tick) {
        if (processes.size() > 1 && tick % 15 == 0) {
            List<SimProcess> killable = processes.stream()
                .filter(p -> p.alive && p.type != SimProcess.ProcessType.CRITICAL)
                .toList();
            if (!killable.isEmpty()) {
                SimProcess victim = killable.get(rng.nextInt(killable.size()));
                terminateProcess(victim);
            }
        }
    }

    public SimProcess spawnProcess(SimProcess.ProcessType type, long atTick) {
        int pid = pidCounter.getAndIncrement();
        SimProcess p = new SimProcess(pid, type, atTick);
        processes.add(p);
        log(String.format("+ Process spawned: PID=%d TYPE=%s pages=%d", pid, type, p.getTotalPages()));
        return p;
    }

    public void terminateProcess(SimProcess proc) {
        if (!proc.alive) return;
        proc.alive = false;
        memoryManager.freeProcess(proc);
        processes.remove(proc);
        log(String.format("- Process terminated: PID=%d TYPE=%s accesses=%d faults=%d",
            proc.pid, proc.type, proc.accessCount, proc.faultCount));
    }

    private void intelligentAllocation() {
        double hitRatio = memoryManager.getHitRatio();
        if (hitRatio < 0.2 && !(memoryManager.getPolicyName().contains("Optimal"))) {
            memoryManager.setPolicy(new OptimalReplacement());
            log("[Smart] Hit ratio critical (" + (int)(hitRatio*100) + "%) -> switching to OPTIMAL");
        } else if (hitRatio < 0.4 && memoryManager.getPolicyName().equals("FIFO")) {
            memoryManager.setPolicy(new LRUReplacement());
            log("[Smart] Hit ratio low (" + (int)(hitRatio*100) + "%) -> switching to LRU");
        }
    }

    public void setMode(SimulationMode mode) {
        this.mode = mode;
        if (running.get() && !paused.get()) startScheduler();
        log("Mode changed to: " + mode);
    }

    public List<SimProcess> getProcesses() { return processes; }
    public long getTick() { return tick.get(); }
    public boolean isRunning() { return running.get(); }
    public boolean isPaused() { return paused.get(); }
    public SimulationMode getMode() { return mode; }

    public void setOnTickComplete(Runnable r) { this.onTickComplete = r; }
    public void setOnLog(java.util.function.Consumer<String> c) { this.onLog = c; }

    private void log(String msg) {
        if (onLog != null) onLog.accept("[T" + tick.get() + "] " + msg);
    }

    private void SwingUtilities_invoke(Runnable r) {
        if (javax.swing.SwingUtilities.isEventDispatchThread()) r.run();
        else javax.swing.SwingUtilities.invokeLater(r);
    }
}
