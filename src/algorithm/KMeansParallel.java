/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithm;

/**
 *
 * @author mmazn
 */
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;

import model.Cluster;
import model.KMeansConfig;
import model.KMeansResult;
import model.Point;

public class KMeansParallel implements KMeans {

    @Override
    public KMeansResult fit(List<Point> points, KMeansConfig config) {
        validateInput(points, config);

        long startTime = System.nanoTime();

        List<Cluster> clusters = initializeClusters(points, config);
        List<List<Point>> centroidHistory = new ArrayList<>();
        centroidHistory.add(snapshotCentroids(clusters));

        ForkJoinPool pool = new ForkJoinPool();

        int iterations = 0;
        long[] iterationTimes = new long[config.getMaxIterations()];

        try {
            for (int iteration = 0; iteration < config.getMaxIterations(); iteration++) {
                long iterationStart = System.nanoTime();

                KMeansAssignTask task = new KMeansAssignTask(
                        points,
                        clusters,
                        null,
                        0,
                        points.size()
                );

                KMeansAssignTask.PartialResult reduced = pool.invoke(task);

                double maxMovement = 0;

                for (int c = 0; c < clusters.size(); c++) {
                    if (reduced.count[c] == 0) {
                        continue;
                    }

                    double newX = reduced.sumX[c] / reduced.count[c];
                    double newY = reduced.sumY[c] / reduced.count[c];

                    Cluster cluster = clusters.get(c);
                    double dx = newX - cluster.getCentroid().getX();
                    double dy = newY - cluster.getCentroid().getY();
                    double movement = Math.sqrt(dx * dx + dy * dy);

                    if (movement > maxMovement) {
                        maxMovement = movement;
                    }

                    cluster.setCentroid(new Point(newX, newY));
                }

                iterations = iteration + 1;
                iterationTimes[iteration] = System.nanoTime() - iterationStart;
                centroidHistory.add(snapshotCentroids(clusters));

                if (maxMovement < config.getTolerance()) {
                    break;
                }
            }

            long[] actualIterationTimes = new long[iterations];
            System.arraycopy(iterationTimes, 0, actualIterationTimes, 0, iterations);

            for (Cluster cluster : clusters) {
                cluster.clearPoints();
            }

            int[] finalAssignments = new int[points.size()];
            KMeansAssignTask finalTask = new KMeansAssignTask(
                    points,
                    clusters,
                    finalAssignments,
                    0,
                    points.size()
            );

            pool.invoke(finalTask);

            for (int i = 0; i < points.size(); i++) {
                clusters.get(finalAssignments[i]).addPoint(points.get(i));
            }

            double sse = calculateSSE(clusters);
            long endTime = System.nanoTime();
            long executionTime = endTime - startTime;

            return new KMeansResult(
                    clusters,
                    iterations,
                    sse,
                    executionTime,
                    actualIterationTimes,
                    centroidHistory
            );

        } finally {
            pool.shutdown();
        }
    }

    private List<Point> snapshotCentroids(List<Cluster> clusters) {
        List<Point> snapshot = new ArrayList<>();
        for (Cluster cluster : clusters) {
            Point centroid = cluster.getCentroid();
            snapshot.add(new Point(centroid.getX(), centroid.getY()));
        }
        return snapshot;
    }

    private List<Cluster> initializeClusters(List<Point> points, KMeansConfig config) {
        List<Point> uniquePoints = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (Point point : points) {
            String key = Double.toString(point.getX()) + "," + Double.toString(point.getY());
            if (seen.add(key)) {
                uniquePoints.add(point);
            }
        }

        if (config.getK() > uniquePoints.size()) {
            throw new IllegalArgumentException("K cannot exceed the number of unique points");
        }

        List<Point> availablePoints = new ArrayList<>(uniquePoints);
        List<Cluster> clusters = new ArrayList<>();
        Random random = new Random(config.getSeed());

        for (int i = 0; i < config.getK(); i++) {
            int index = random.nextInt(availablePoints.size());
            Point selected = availablePoints.remove(index);
            clusters.add(new Cluster(selected));
        }

        return clusters;
    }

    private double calculateSSE(List<Cluster> clusters) {
        double sse = 0;
        for (Cluster cluster : clusters) {
            Point centroid = cluster.getCentroid();
            for (Point point : cluster.getPoints()) {
                double dx = point.getX() - centroid.getX();
                double dy = point.getY() - centroid.getY();
                sse += dx * dx + dy * dy;
            }
        }
        return sse;
    }
}