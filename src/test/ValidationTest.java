/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author mmazn
 */
import algorithm.KMeans;
import algorithm.KMeansParallel;
import algorithm.KMeansSequential;
import java.util.ArrayList;
import java.util.List;
import model.KMeansConfig;
import model.KMeansResult;
import model.Point;

public class ValidationTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        KMeans[] algorithms = {new KMeansSequential(), new KMeansParallel()};

        for (KMeans algorithm : algorithms) {
            String name = algorithm.getClass().getSimpleName();
            System.out.println("=== " + name + " ===");

            expectFailure(name + ": null dataset", algorithm, null, new KMeansConfig(2, 10, 0.001, 1));
            expectFailure(name + ": empty dataset", algorithm, new ArrayList<>(), new KMeansConfig(2, 10, 0.001, 1));
            expectFailure(name + ": null config", algorithm, points(3), null);
            expectFailure(name + ": K = 0", algorithm, points(3), new KMeansConfig(0, 10, 0.001, 1));
            expectFailure(name + ": K > number of points", algorithm, points(3), new KMeansConfig(5, 10, 0.001, 1));
            expectFailure(name + ": maxIterations = 0", algorithm, points(3), new KMeansConfig(2, 0, 0.001, 1));
            expectFailure(name + ": negative tolerance", algorithm, points(3), new KMeansConfig(2, 10, -1, 1));

            List<Point> nan = points(3);
            nan.add(new Point(Double.NaN, 1));
            expectFailure(name + ": NaN coordinate", algorithm, nan, new KMeansConfig(2, 10, 0.001, 1));

            List<Point> duplicates = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                duplicates.add(new Point(5, 5));
            }
            expectFailure(name + ": K > unique points", algorithm, duplicates, new KMeansConfig(2, 10, 0.001, 1));

            KMeansResult r = algorithm.fit(points(4), new KMeansConfig(4, 10, 0.001, 1));
            check(name + ": K == n gives SSE 0", Math.abs(r.getSse()) < 1e-9);

            KMeansResult one = algorithm.fit(points(4), new KMeansConfig(1, 10, 0.001, 1));
            double cx = one.getClusters().get(0).getCentroid().getX();
            check(name + ": K = 1 centroid is the mean", Math.abs(cx - 1.5) < 1e-9);
        }

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
    }

    private static List<Point> points(int n) {
        List<Point> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(new Point(i, i * 2));
        }
        return list;
    }

    private static void expectFailure(String label, KMeans algorithm,
                                      List<Point> data, KMeansConfig config) {
        try {
            algorithm.fit(data, config);
            check(label + " (should be rejected)", false);
        } catch (IllegalArgumentException e) {
            check(label + " -> rejected: " + e.getMessage(), true);
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + label);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }
}