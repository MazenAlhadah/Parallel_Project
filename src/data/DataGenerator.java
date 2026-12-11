/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data;

/**
 *
 * @author mmazn
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.Point;

public class DataGenerator {

    public static List<Point> generateData(int size, long seed,int k){

        List<Point> points = new ArrayList<>();

        Random random = new Random(seed);

        int numberOfGroups = k;

        double[][] centers = new double[numberOfGroups][2];


        for (int i = 0; i < numberOfGroups; i++) {

            boolean validPosition;

            do {
                validPosition = true;

                double x = 10 + random.nextDouble() * 80;
                double y = 20 + random.nextDouble() * 80;

                for (int j = 0; j < i; j++) {

                    double dx = x - centers[j][0];
                    double dy = y - centers[j][1];

                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < 36) {
                        validPosition = false;
                        break;
                    }
                }

                if (validPosition) {
                    centers[i][0] = x;
                    centers[i][1] = y;
                }

            } while (!validPosition);
        }

        for (int i = 0; i < size; i++) {

            int cluster = i % numberOfGroups;

            double x = centers[cluster][0]+ random.nextGaussian() * 5;
            double y = centers[cluster][1]+ random.nextGaussian() * 5;
            
            //double x = centers[cluster][0]+ random.nextGaussian() * 500;
            //double y = centers[cluster][1]+ random.nextGaussian() * 500;

           // double x = centers[cluster][0] + (random.nextDouble() * 1000 - 500);
           // double y = centers[cluster][1] + (random.nextDouble() * 1000 - 500);
            
            points.add(new Point(x, y));
        }

        return points;
    }
}
