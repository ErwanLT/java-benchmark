import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Client de charge minimal, lancé en fichier source unique : java bench/LoadClient.java <mode> <url> ...
 *
 *   latency <url> <warmup> <n>          : n requêtes séquentielles après warmup → "mean_ms,p50_ms,p95_ms,p99_ms"
 *   throughput <url> <n> <concurrency>  : n requêtes réparties sur concurrency threads → "req_per_s,errors"
 *
 * Mesure au nanoseconde côté client, sans le coût de lancement d'un processus par requête.
 */
public class LoadClient {

    static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        HttpRequest request = HttpRequest.newBuilder(URI.create(args[1])).GET().build();
        switch (mode) {
            case "latency" -> latency(request, Integer.parseInt(args[2]), Integer.parseInt(args[3]));
            case "throughput" -> throughput(request, Integer.parseInt(args[2]), Integer.parseInt(args[3]));
            default -> throw new IllegalArgumentException(mode);
        }
    }

    static void latency(HttpRequest request, int warmup, int n) throws Exception {
        for (int i = 0; i < warmup; i++) {
            send(request);
        }
        long[] durations = new long[n];
        for (int i = 0; i < n; i++) {
            long start = System.nanoTime();
            send(request);
            durations[i] = System.nanoTime() - start;
        }
        Arrays.sort(durations);
        double mean = Arrays.stream(durations).average().orElse(0) / 1e6;
        System.out.printf(java.util.Locale.ROOT, "%.3f,%.3f,%.3f,%.3f%n",
                mean, pct(durations, 50), pct(durations, 95), pct(durations, 99));
    }

    static void throughput(HttpRequest request, int n, int concurrency) throws Exception {
        AtomicInteger remaining = new AtomicInteger(n);
        AtomicInteger errors = new AtomicInteger();
        long start = System.nanoTime();
        try (var executor = Executors.newFixedThreadPool(concurrency)) {
            for (int t = 0; t < concurrency; t++) {
                executor.submit(() -> {
                    while (remaining.getAndDecrement() > 0) {
                        try {
                            if (send(request) != 200) errors.incrementAndGet();
                        } catch (Exception e) {
                            errors.incrementAndGet();
                        }
                    }
                    return null;
                });
            }
        }
        double seconds = (System.nanoTime() - start) / 1e9;
        System.out.printf(java.util.Locale.ROOT, "%.0f,%d%n", n / seconds, errors.get());
    }

    static int send(HttpRequest request) throws Exception {
        HttpResponse<byte[]> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + response.statusCode());
        }
        return response.statusCode();
    }

    static double pct(long[] sorted, int p) {
        int index = (int) Math.ceil(p / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, index)] / 1e6;
    }
}
