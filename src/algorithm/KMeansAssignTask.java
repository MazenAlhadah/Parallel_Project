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
import java.util.concurrent.RecursiveTask;
import model.Cluster;
import model.Point;

public class KMeansAssignTask extends RecursiveTask<KMeansAssignTask.PartialResult> {

    public static class PartialResult {
        public final double[] sumX;
        public final double[] sumY;
        public final int[] count;

        public PartialResult(int k) {
            this.sumX = new double[k];
            this.sumY = new double[k];
            this.count = new int[k];
        }

        public static PartialResult merge(PartialResult left, PartialResult right) {
            int k = left.count.length;
            PartialResult merged = new PartialResult(k);
            for (int c = 0; c < k; c++) {
                merged.sumX[c] = left.sumX[c] + right.sumX[c];
                merged.sumY[c] = left.sumY[c] + right.sumY[c];
                merged.count[c] = left.count[c] + right.count[c];
            }
            return merged;
        }
    }

    private final List<Point> points;
    private final List<Cluster> clusters;
    private final int[] assignments;
    private final int start;
    private final int end;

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
    protected PartialResult compute() {
        int k = clusters.size();

        if (end - start <= THRESHOLD) {
            PartialResult local = new PartialResult(k);

            for (int i = start; i < end; i++) {
                Point point = points.get(i);

                int nearestCluster = 0;
                double minDistance = Double.MAX_VALUE;

                for (int j = 0; j < k; j++) {
                    Point centroid = clusters.get(j).getCentroid();
                    double dx = point.getX() - centroid.getX();
                    double dy = point.getY() - centroid.getY();
                    double distance = dx * dx + dy * dy;

                    if (distance < minDistance) {
                        minDistance = distance;
                        nearestCluster = j;
                    }
                }

                if (assignments != null) {
                    assignments[i] = nearestCluster;
                }

                local.sumX[nearestCluster] += point.getX();
                local.sumY[nearestCluster] += point.getY();
                local.count[nearestCluster]++;
            }

            return local;
        } else {
            int middle = (start + end) / 2;

            KMeansAssignTask leftTask = new KMeansAssignTask(
                    points, clusters, assignments, start, middle);
            KMeansAssignTask rightTask = new KMeansAssignTask(
                    points, clusters, assignments, middle, end);

            leftTask.fork();
            PartialResult rightResult = rightTask.compute();
            PartialResult leftResult = leftTask.join();

            return PartialResult.merge(leftResult, rightResult);
        }
    }
}