/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author mmazn
 */
public class KMeansConfig {

    private int k;
    private int maxIterations;
    private double tolerance;
    private long seed;

    public KMeansConfig(int k, int maxIterations,
                        double tolerance, long seed) {

        this.k = k;
        this.maxIterations = maxIterations;
        this.tolerance = tolerance;
        this.seed = seed;
    }

    public int getK() {
        return k;
    }

    public int getMaxIterations() {
        return maxIterations;
    }

    public double getTolerance() {
        return tolerance;
    }

    public long getSeed() {
        return seed;
    }
}