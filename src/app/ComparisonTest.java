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

import model.Point;
import model.KMeansConfig;
import model.KMeansResult;

import data.DataGenerator;

import algorithm.KMeansSequential;
import algorithm.KMeansParallel;

public class ComparisonTest {

    public static void main(String[] args) {

        long seed = System.nanoTime();

        List<Point> points = DataGenerator.generateData(10000,seed,3);

        KMeansConfig config = new KMeansConfig(
                3,
                100,
                0.001,
                seed
        );

        KMeansSequential sequential = new KMeansSequential();
        KMeansParallel parallel = new KMeansParallel();

        KMeansResult seqResult = sequential.fit(points, config);

        KMeansResult parResult = parallel.fit(points, config);

        System.out.println("K-Means Performance Comparison");
        System.out.println("--------------------------------");

        System.out.println("Dataset Size: " + points.size());

        System.out.println("\nSequential Results");
        System.out.println("Iterations: " + seqResult.getIterations());
        System.out.println("SSE: " + seqResult.getSse());
        System.out.println("Time: " + seqResult.getExecutionTime() + " ms");

        System.out.println("\nParallel Results");
        System.out.println("Iterations: " + parResult.getIterations());
        System.out.println("SSE: " + parResult.getSse());
        System.out.println("Time: " + parResult.getExecutionTime() + " ms");

        double speedup =
                (double) seqResult.getExecutionTime()
                / parResult.getExecutionTime();

        System.out.println("\nSpeedup: " + speedup);
        
        List<List<Point>> seqHistory =
        seqResult.getCentroidHistory();

        List<List<Point>> parHistory =
                parResult.getCentroidHistory();

        System.out.println("Sequential History Size: "
                + seqHistory.size());

        System.out.println("Parallel History Size: "
                + parHistory.size());

        System.out.println("Expected History Size: "
                + (seqResult.getIterations() + 1));
    }
}

