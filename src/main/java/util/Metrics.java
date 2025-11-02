package util;

public interface Metrics {
    void inc(String key, long amount);
    long get(String key);
    void startTimer(String key);
    void stopTimer(String key);
}
