/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author mmazn
 */
import java.util.List;
import model.Point;
import model.KMeansConfig;
import model.KMeansResult;
import model.Cluster;
import data.DataGenerator;
import algorithm.KMeansSequential;

public class SequentialTest {

    public static void main(String[] args) {

        long seed = System.nanoTime();

        List<Point> points =
                DataGenerator.generateData(10000, seed,3);

        KMeansConfig config =
                new KMeansConfig(3, 100, 0.001, seed);

        KMeansSequential kmeans =
                new KMeansSequential();

        KMeansResult result =
                kmeans.fit(points, config);

        System.out.println("Sequential K-Means Results");
        System.out.println("--------------------------");

        System.out.println("Dataset Size: " + points.size());

        System.out.println("Number of Clusters: "
                + config.getK());

        System.out.println("Iterations: "
                + result.getIterations());

        System.out.println("SSE: "
                + result.getSse());

        System.out.println("Execution Time: "
                + result.getExecutionTime() + " ms");

        
        long[] times = result.getIterationTimesNanos();

        System.out.println("\nIteration Times:");

        for (int i = 0; i < times.length; i++) {
            System.out.printf(
                "Iteration %d: %.4f ms%n",
                i + 1,
                times[i] / 1_000_000.0
            );
        }
        
        System.out.println("\nCluster Details:");

        int index = 1;

        for (Cluster cluster : result.getClusters()) {

            System.out.println("Cluster " + index);

            System.out.println("Centroid: ("
                    + cluster.getCentroid().getX()
                    + ", "
                    + cluster.getCentroid().getY()
                    + ")");

            System.out.println("Points: "
                    + cluster.getPoints().size());

            index++;
        }
    }
}
