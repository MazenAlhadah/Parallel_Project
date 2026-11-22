/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author mmazn
 */
import java.util.List;

public class KMeansResult {

    private List<Cluster> clusters;
    private int iterations;
    private double sse;
    private long executionTimeNanos;

    public KMeansResult(
            List<Cluster> clusters,
            int iterations,
            double sse,
            long executionTimeNanos) {

        this.clusters = clusters;
        this.iterations = iterations;
        this.sse = sse;
        this.executionTimeNanos = executionTimeNanos;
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
}
