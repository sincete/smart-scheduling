package util;

import java.util.HashMap;
import java.util.Map;

public class SimpleMetrics implements Metrics {
    private final Map<String, Long> counters = new HashMap<>();
    private final Map<String, Long> timers = new HashMap<>();
    private final Map<String, Long> starts = new HashMap<>();

    @Override
    public void inc(String key, long amount) {
        counters.put(key, counters.getOrDefault(key, 0L) + amount);
    }

    @Override
    public long get(String key) {
        return counters.getOrDefault(key, 0L);
    }

    @Override
    public void startTimer(String key) {
        starts.put(key, System.nanoTime());
    }

    @Override
    public void stopTimer(String key) {
        Long s = starts.remove(key);
        if (s != null) {
            long elapsed = System.nanoTime() - s;
            timers.put(key, timers.getOrDefault(key, 0L) + elapsed);
            counters.put(key + ".ns", timers.get(key));
        }
    }
}
