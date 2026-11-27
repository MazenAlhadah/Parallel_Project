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

import java.util.IdentityHashMap;
import java.util.Map;
import model.Cluster;

public class PerformanceTest {

    public static void main(String[] args) {

        long seed = System.nanoTime();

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
                    DataGenerator.generateData(size, seed);

            for (int k : kValues) {

                KMeansConfig config = new KMeansConfig(
                        k, 100, 0.001, seed
                );

                for (int i = 0; i < warmUpRuns; i++) {
                    sequential.fit(points, config);
                    parallel.fit(points, config);
                }

                long[] sequentialTimes = new long[repetitions];
                long[] parallelTimes = new long[repetitions];

                
                long[][] sequentialIterationTimes = new long[repetitions][];
                long[][] parallelIterationTimes = new long[repetitions][];
                
                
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

                    
                    sequentialIterationTimes[run] =
                            seqResult.getIterationTimesNanos();

                    parallelIterationTimes[run] =
                            parResult.getIterationTimesNanos();
                    
                    
                    seqIterations = seqResult.getIterations();
                    parIterations = parResult.getIterations();

                    seqSSE = seqResult.getSse();
                    parSSE = parResult.getSse();

                    if (!resultsMatch(seqResult, parResult)) {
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
                
                System.out.println("\nIteration Times (Median):");

                System.out.printf(
                        "%-12s %-20s %-20s%n",
                        "Iteration",
                        "Sequential (ms)",
                        "Parallel (ms)"
                );

                int commonIterations = Math.min(
                        seqIterations,
                        parIterations
                );

                for (int i = 0; i < commonIterations; i++) {

                    double seqIterationMedian =
                            calculateIterationMedian(sequentialIterationTimes, i);

                    double parIterationMedian =
                            calculateIterationMedian(parallelIterationTimes, i);

                    System.out.printf(
                            "%-12d %-20.2f %-20.2f%n",
                            i + 1,
                            seqIterationMedian,
                            parIterationMedian
                    );
                }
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
    
    
    private static boolean resultsMatch(
        KMeansResult sequential,
        KMeansResult parallel) {

        if (sequential.getIterations() != parallel.getIterations()) {
            return false;
        }

        if (sequential.getClusters().size() != parallel.getClusters().size()) {
            return false;
        }

        if (Math.abs(sequential.getSse() - parallel.getSse()) > 1e-6) {
            return false;
        }

        for (int i = 0; i < sequential.getClusters().size(); i++) {

            Cluster seqCluster = sequential.getClusters().get(i);
            Cluster parCluster = parallel.getClusters().get(i);

            if (seqCluster.getPoints().size() != parCluster.getPoints().size()) {
                return false;
            }

            double dx = seqCluster.getCentroid().getX()
                    - parCluster.getCentroid().getX();

            double dy = seqCluster.getCentroid().getY()
                    - parCluster.getCentroid().getY();

            if (Math.abs(dx) > 1e-9 || Math.abs(dy) > 1e-9) {
                return false;
            }
        }

        Map<Point, Integer> sequentialAssignments = new IdentityHashMap<>();

        for (int i = 0; i < sequential.getClusters().size(); i++) {

            for (Point point : sequential.getClusters().get(i).getPoints()) {
                sequentialAssignments.put(point, i);
            }
        }

        for (int i = 0; i < parallel.getClusters().size(); i++) {

            for (Point point : parallel.getClusters().get(i).getPoints()) {

                Integer sequentialCluster = sequentialAssignments.get(point);

                if (sequentialCluster == null || sequentialCluster != i) {
                    return false;
                }
            }
        }

        return true;
    }
    
    
    
    private static double calculateIterationMedian(
            long[][] iterationTimes,
            int iterationIndex) {

        long[] times = new long[iterationTimes.length];

        int count = 0;

        for (long[] runTimes : iterationTimes) {

            if (runTimes != null && iterationIndex < runTimes.length) {

                times[count] = runTimes[iterationIndex];
                count++;
            }
        }

        long[] validTimes = Arrays.copyOf(times, count);

        return calculateMedian(validTimes);
    }
}
