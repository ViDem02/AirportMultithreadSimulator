package com.Utilities.Statistics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SimulationStatistics {

    public enum Resource {
        RUNWAY,
        GATE
    }

    private final int aircraftConfigured;
    private final AtomicInteger aircraftStarted = new AtomicInteger();
    private final AtomicInteger aircraftCompleted = new AtomicInteger();
    private final AtomicInteger aircraftActive = new AtomicInteger();
    private final AtomicInteger maxConcurrentAircraft = new AtomicInteger();
    private final Map<Resource, WaitTotals> waits = new EnumMap<>(Resource.class);
    private final AtomicLong startedAtNanos = new AtomicLong();
    private volatile long completedAtNanos;

    public SimulationStatistics(int aircraftConfigured) {
        this.aircraftConfigured = aircraftConfigured;
        for (Resource resource : Resource.values()) {
            waits.put(resource, new WaitTotals());
        }
    }

    public void aircraftStarted() {
        startedAtNanos.compareAndSet(0, System.nanoTime());
        aircraftStarted.incrementAndGet();
        int active = aircraftActive.incrementAndGet();
        maxConcurrentAircraft.accumulateAndGet(active, Math::max);
    }

    public void aircraftCompleted() {
        aircraftActive.decrementAndGet();
        if (aircraftCompleted.incrementAndGet() == aircraftConfigured) {
            completedAtNanos = System.nanoTime();
        }
    }

    public void resourceWaited(Resource resource, int simulatedTicks, long waitedNanos) {
        waits.get(resource).add(simulatedTicks, waitedNanos);
    }

    public boolean isComplete() {
        return aircraftCompleted.get() == aircraftConfigured;
    }

    public String toCsv() {
        long end = completedAtNanos == 0 ? System.nanoTime() : completedAtNanos;
        long start = startedAtNanos.get();
        double executionSeconds = start == 0 ? 0 : (end - start) / 1_000_000_000.0;
        double throughput = executionSeconds == 0 ? 0 : aircraftCompleted.get() / executionSeconds;

        StringBuilder csv = new StringBuilder();
        csv.append("metric,value,unit\n");
        csv.append("aircraft_configured,").append(aircraftConfigured).append(",aircraft\n");
        csv.append("aircraft_started,").append(aircraftStarted.get()).append(",aircraft\n");
        csv.append("aircraft_completed,").append(aircraftCompleted.get()).append(",aircraft\n");
        csv.append("max_concurrent_aircraft,").append(maxConcurrentAircraft.get()).append(",threads\n");
        csv.append("execution_time,").append(executionSeconds).append(",wall_seconds\n");
        csv.append("throughput_aircraft_per_second,").append(throughput).append(",aircraft_per_second\n");
        for (Resource resource : Resource.values()) {
            WaitTotals total = waits.get(resource);
            double averageTicks = total.acquisitions == 0 ? 0 : (double) total.simulatedTicks / total.acquisitions;
            double averageMillis = total.acquisitions == 0 ? 0 : total.waitedNanos / 1_000_000.0 / total.acquisitions;
            csv.append(resource.name().toLowerCase()).append("_wait_count,").append(total.acquisitions).append(",acquisitions\n");
            csv.append(resource.name().toLowerCase()).append("_average_wait,").append(averageTicks).append(",simulated_ticks\n");
            csv.append(resource.name().toLowerCase()).append("_median_wait,").append(total.percentileTicks(0.50)).append(",simulated_ticks\n");
            csv.append(resource.name().toLowerCase()).append("_p95_wait,").append(total.percentileTicks(0.95)).append(",simulated_ticks\n");
            csv.append(resource.name().toLowerCase()).append("_max_wait,").append(total.maxSimulatedTicks).append(",simulated_ticks\n");
            csv.append(resource.name().toLowerCase()).append("_average_wait_wall,").append(averageMillis).append(",milliseconds\n");
            csv.append(resource.name().toLowerCase()).append("_median_wait_wall,").append(total.percentileWallMillis(0.50)).append(",milliseconds\n");
            csv.append(resource.name().toLowerCase()).append("_p95_wait_wall,").append(total.percentileWallMillis(0.95)).append(",milliseconds\n");
        }
        return csv.toString();
    }

    public void writeCsv(String fileName) {
        Path path = Paths.get(fileName);
        try {
            Files.write(path, toCsv().getBytes(StandardCharsets.UTF_8));
            System.out.println("Statistics written to " + path.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Unable to write statistics to " + path.toAbsolutePath() + ": " + e.getMessage());
        }
    }

    private static class WaitTotals {
        private int acquisitions;
        private int simulatedTicks;
        private int maxSimulatedTicks;
        private long waitedNanos;
        private final List<Integer> simulatedWaits = new ArrayList<>();
        private final List<Long> wallWaitsNanos = new ArrayList<>();

        private synchronized void add(int ticks, long nanos) {
            acquisitions++;
            simulatedTicks += ticks;
            maxSimulatedTicks = Math.max(maxSimulatedTicks, ticks);
            waitedNanos += nanos;
            simulatedWaits.add(ticks);
            wallWaitsNanos.add(nanos);
        }

        private synchronized double percentileTicks(double percentile) {
            if (simulatedWaits.isEmpty()) return 0;
            List<Integer> sorted = new ArrayList<>(simulatedWaits);
            Collections.sort(sorted);
            int index = Math.min(sorted.size() - 1, (int) Math.ceil(percentile * sorted.size()) - 1);
            return sorted.get(index);
        }

        private synchronized double percentileWallMillis(double percentile) {
            if (wallWaitsNanos.isEmpty()) return 0;
            List<Long> sorted = new ArrayList<>(wallWaitsNanos);
            Collections.sort(sorted);
            int index = Math.min(sorted.size() - 1, (int) Math.ceil(percentile * sorted.size()) - 1);
            return sorted.get(index) / 1_000_000.0;
        }
    }
}
