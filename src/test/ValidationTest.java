/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author mmazn
 */

import algorithm.KMeansSequential;
import java.util.ArrayList;
import java.util.List;
import model.KMeansConfig;
import model.Point;

public class ValidationTest {

    public static void main(String[] args) {

        long seed = System.nanoTime();

        
        List<Point> points = new ArrayList<>();

        points.add(new Point(10, 20));
        points.add(new Point(70, 80));

        KMeansConfig config =
                new KMeansConfig(2, 100, 0.001, seed);

        KMeansSequential algorithm = new KMeansSequential();

        algorithm.fit(points, config);
    }
}

