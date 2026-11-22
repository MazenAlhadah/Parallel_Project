/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithm;

/**
 *
 * @author mmazn
 */
import java.util.List;
import java.util.concurrent.RecursiveAction;
import model.Point;
import model.Cluster;

public class KMeansAssignTask extends RecursiveAction {

    private List<Point> points;
    private List<Cluster> clusters;
    private int[] assignments;

    private int start;
    private int end;

    private static final int THRESHOLD = 1000;

    public KMeansAssignTask(
            List<Point> points,
            List<Cluster> clusters,
            int[] assignments,
            int start,
            int end) {

        this.points = points;
        this.clusters = clusters;
        this.assignments = assignments;
        this.start = start;
        this.end = end;
    }

    @Override
    protected void compute() {

        if (end - start <= THRESHOLD) {

            for (int i = start; i < end; i++) {

                Point point = points.get(i);

                int nearestCluster = 0;
                double minDistance = Double.MAX_VALUE;

                for (int j = 0; j < clusters.size(); j++) {

                    Point centroid = clusters.get(j).getCentroid();

                    double dx = point.getX() - centroid.getX();
                    double dy = point.getY() - centroid.getY();

                    double distance = dx * dx + dy * dy;

                    if (distance < minDistance) {
                        minDistance = distance;
                        nearestCluster = j;
                    }
                }

                assignments[i] = nearestCluster;
            }

        } else {

            int middle = (start + end) / 2;

            KMeansAssignTask leftTask =
                    new KMeansAssignTask(
                            points, clusters, assignments,
                            start, middle);

            KMeansAssignTask rightTask =
                    new KMeansAssignTask(
                            points, clusters, assignments,
                            middle, end);

            invokeAll(leftTask, rightTask);
        }
    }
}
