package utils;

import java.util.HashMap;
import java.util.Map;

public class Metrics {
    private final Map<String,Long> counters = new HashMap<>();
    private long startNanos;
    public void startTimer() { startNanos = System.nanoTime(); }
    public long stopTimer() { return System.nanoTime() - startNanos; }
    public void count(String key) { counters.put(key, counters.getOrDefault(key,0L)+1); }
    public void put(String key, long value) { counters.put(key, value); }
    public Map<String,Long> snapshot() { return new HashMap<>(counters); }
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (var e : counters.entrySet()) sb.append(e.getKey()).append("=").append(e.getValue()).append(" ");
        return sb.toString().trim();
    }
}
