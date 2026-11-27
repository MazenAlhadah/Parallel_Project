/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author mmazn
 */
import java.util.ArrayList;
import java.util.List;

public class KMeansResult {

    private List<Cluster> clusters;
    private int iterations;
    private double sse;
    private long executionTimeNanos;
    private long[] iterationTimesNanos;
    private List<List<Point>> centroidHistory;
    

    public KMeansResult(
            List<Cluster> clusters,
            int iterations,double sse,
            long executionTimeNanos,long[] iterationTimesNanos,
            List<List<Point>> centroidHistory) {

        this.clusters = clusters;
        this.iterations = iterations;
        this.sse = sse;
        this.executionTimeNanos = executionTimeNanos;
        this.iterationTimesNanos = iterationTimesNanos;
        this.centroidHistory = copyHistory(centroidHistory);

    }

    public List<Cluster> getClusters() {
        return clusters;
    }

    public int getIterations() {
        return iterations;
    }

    public double getSse() {
        return sse;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTime() {
        return executionTimeNanos / 1_000_000.0;
    }
    
    public long[] getIterationTimesNanos() {
        return iterationTimesNanos.clone();
    }
    public List<List<Point>> getCentroidHistory() {
        return copyHistory(centroidHistory);
    }
    
     private List<List<Point>> copyHistory(
            List<List<Point>> history) {

        List<List<Point>> copiedHistory = new ArrayList<>();

        for (List<Point> snapshot : history) {

            List<Point> copiedSnapshot = new ArrayList<>();

            for (Point point : snapshot) {
                copiedSnapshot.add(
                        new Point(point.getX(), point.getY())
                );
            }

            copiedHistory.add(copiedSnapshot);
        }

        return copiedHistory;
    }
    
}
