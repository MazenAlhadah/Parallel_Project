/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author mmazn
 */
import java.util.List;
import java.util.Arrays;

import model.Point;
import model.KMeansConfig;
import model.KMeansResult;

import data.DataGenerator;

import algorithm.KMeansSequential;
import algorithm.KMeansParallel;

public class PerformanceTest {

    public static void main(String[] args) {

        System.out.println(
                "Available CPU Cores: "
                + Runtime.getRuntime().availableProcessors()
        );

        int[] datasetSizes = {
            10000,
            50000,
            100000,
            250000
        };

        int[] kValues = {3, 5, 8};

        int repetitions = 15;
        int warmUpRuns = 3;

        KMeansSequential sequential = new KMeansSequential();
        KMeansParallel parallel = new KMeansParallel();

        System.out.printf(
                "%-12s %-5s %-18s %-18s %-12s%n",
                "Dataset", "K", "Sequential(ms)",
                "Parallel(ms)", "Speedup"
        );

        for (int size : datasetSizes) {

            List<Point> points =
                    DataGenerator.generateData(size, 42);

            for (int k : kValues) {

                KMeansConfig config = new KMeansConfig(
                        k, 100, 0.001, 42
                );

                for (int i = 0; i < warmUpRuns; i++) {
                    sequential.fit(points, config);
                    parallel.fit(points, config);
                }

                long[] sequentialTimes = new long[repetitions];
                long[] parallelTimes = new long[repetitions];

                int seqIterations = 0;
                int parIterations = 0;

                double seqSSE = 0;
                double parSSE = 0;

                boolean resultsMatch = true;

                for (int run = 0; run < repetitions; run++) {

                    KMeansResult seqResult;
                    KMeansResult parResult;

                    if (run % 2 == 0) {

                        seqResult = sequential.fit(points, config);
                        parResult = parallel.fit(points, config);

                    } else {

                        parResult = parallel.fit(points, config);
                        seqResult = sequential.fit(points, config);
                    }

                    sequentialTimes[run] =
                            seqResult.getExecutionTimeNanos();

                    parallelTimes[run] =
                            parResult.getExecutionTimeNanos();

                    seqIterations = seqResult.getIterations();
                    parIterations = parResult.getIterations();

                    seqSSE = seqResult.getSse();
                    parSSE = parResult.getSse();

                    if (seqIterations != parIterations ||
                            Math.abs(seqSSE - parSSE) > 0.000001) {

                        resultsMatch = false;
                    }
                }

                double medianSequential =
                        calculateMedian(sequentialTimes);

                double medianParallel =
                        calculateMedian(parallelTimes);

                double speedup =
                        medianSequential / medianParallel;

                System.out.println("\nDataset Size: " + size);
                System.out.println("K: " + k);

                System.out.println(
                        "Sequential Iterations: " + seqIterations
                );

                System.out.println(
                        "Parallel Iterations: " + parIterations
                );

                System.out.println(
                        "Sequential SSE: " + seqSSE
                );

                System.out.println(
                        "Parallel SSE: " + parSSE
                );

                System.out.println(
                        "Validation: "
                        + (resultsMatch ? "Results match" : "WARNING: Results do not match!")
                );

                System.out.println("--------------------------------");

                System.out.printf(
                        "%-12d %-5d %-18.2f %-18.2f %-12.2f%n",
                        size,
                        k,
                        medianSequential,
                        medianParallel,
                        speedup
                );
            }
        }
    }

    private static double calculateMedian(long[] times) {

        long[] sortedTimes = times.clone();

        Arrays.sort(sortedTimes);

        int middle = sortedTimes.length / 2;

        if (sortedTimes.length % 2 == 1) {
            return sortedTimes[middle] / 1_000_000.0;
        }

        return (sortedTimes[middle - 1] + sortedTimes[middle])
                / 2.0 / 1_000_000.0;
    }
}
