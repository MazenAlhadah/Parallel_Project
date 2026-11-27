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
import java.util.List;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

import model.Point;
import model.Cluster;
import model.KMeansConfig;
import model.KMeansResult;

public class KMeansSequential implements KMeans {

    @Override
    public KMeansResult fit(
            List<Point> points,
            KMeansConfig config) {
        
        List<List<Point>> centroidHistory = new ArrayList<>();
        
        
        validateInput(points, config);

        long startTime = System.nanoTime();



        List<Cluster> clusters = initializeClusters(
                points, config
        );

        centroidHistory.add(snapshotCentroids(clusters));

        int iterations = 0;
        long[] iterationTimes = new long[config.getMaxIterations()];

        for (int iteration = 0;
                iteration < config.getMaxIterations();
                iteration++) {
            
            long iterationStart = System.nanoTime();
            
            for (Cluster cluster : clusters) {
                cluster.clearPoints();
            }

            for (Point point : points) {

                int nearestIndex = 0;
                double minDistance = Double.MAX_VALUE;

                for (int i = 0; i < clusters.size(); i++) {

                    Point centroid = clusters.get(i).getCentroid();

                    double dx = point.getX() - centroid.getX();
                    double dy = point.getY() - centroid.getY();

                    double distance = dx * dx + dy * dy;

                    if (distance < minDistance) {
                        minDistance = distance;
                        nearestIndex = i;
                    }
                }

                clusters.get(nearestIndex).addPoint(point);
            }

            double maxMovement = 0;

            for (Cluster cluster : clusters) {

                if (cluster.getPoints().isEmpty()) {
                    continue;
                }

                double sumX = 0;
                double sumY = 0;

                for (Point point : cluster.getPoints()) {
                    sumX += point.getX();
                    sumY += point.getY();
                }

                double newX = sumX / cluster.getPoints().size();
                double newY = sumY / cluster.getPoints().size();

                Point oldCentroid = cluster.getCentroid();

                Point newCentroid = new Point(newX, newY);

                double dx = newX - oldCentroid.getX();
                double dy = newY - oldCentroid.getY();

                double movement = Math.sqrt(dx * dx + dy * dy);

                if (movement > maxMovement) {
                    maxMovement = movement;
                }

                cluster.setCentroid(newCentroid);
            }

            iterations = iteration + 1;

            iterationTimes[iteration] = System.nanoTime() - iterationStart;
            
            centroidHistory.add(snapshotCentroids(clusters));

            
            if (maxMovement < config.getTolerance()) {
                break;
            }
        }
        long[] actualIterationTimes = new long[iterations];

        System.arraycopy(
            iterationTimes, 0,
            actualIterationTimes, 0,
            iterations
        );

        for (Cluster cluster : clusters) {
            cluster.clearPoints();
        }

        for (Point point : points) {

            int nearestIndex = 0;
            double minDistance = Double.MAX_VALUE;

            for (int i = 0; i < clusters.size(); i++) {

                Point centroid = clusters.get(i).getCentroid();

                double dx = point.getX() - centroid.getX();
                double dy = point.getY() - centroid.getY();

                double distance = dx * dx + dy * dy;

                if (distance < minDistance) {
                    minDistance = distance;
                    nearestIndex = i;
                }
            }

            clusters.get(nearestIndex).addPoint(point);
        }
        

        double sse = calculateSSE(clusters);

        long endTime = System.nanoTime();

        long executionTime = endTime - startTime;

        return new KMeansResult(
                clusters,
                iterations,
                sse,
                executionTime,actualIterationTimes,centroidHistory
        );
    }

    
    private List<Point> snapshotCentroids(List<Cluster> clusters) {

        List<Point> snapshot = new ArrayList<>();

        for (Cluster cluster : clusters) {

            Point centroid = cluster.getCentroid();

            snapshot.add(new Point(
                    centroid.getX(),
                    centroid.getY()
            ));
        }

        return snapshot;
    }
    
    
    private List<Cluster> initializeClusters(
            List<Point> points,
            KMeansConfig config) {

        List<Point> uniquePoints = new ArrayList<>();

        Set<String> seen = new HashSet<>();

        for (Point point : points) {

            String key = Double.toString(point.getX())
                    + ","
                    + Double.toString(point.getY());

            if (seen.add(key)) {
                uniquePoints.add(point);
            }
        }

        if (config.getK() > uniquePoints.size()) {
            throw new IllegalArgumentException(
                    "K cannot exceed the number of unique points"
            );
        }

        List<Point> availablePoints =
                new ArrayList<>(uniquePoints);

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
