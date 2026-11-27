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
import model.Point;
import model.KMeansConfig;
import model.KMeansResult;

public interface KMeans {

    KMeansResult fit(List<Point> points, KMeansConfig config);

    default void validateInput(List<Point> points, KMeansConfig config) {

        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException(
                    "Dataset cannot be null or empty"
            );
        }

        if (config == null) {
            throw new IllegalArgumentException(
                    "Configuration cannot be null"
            );
        }

        if (config.getK() <= 0 || config.getK() > points.size()) {
            throw new IllegalArgumentException(
                    "Invalid K value"
            );
        }

        if (config.getMaxIterations() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum iterations must be positive"
            );
        }

        if (!Double.isFinite(config.getTolerance())
                || config.getTolerance() < 0) {

            throw new IllegalArgumentException(
                    "Tolerance must be a finite non-negative number"
            );
        }

        for (int i = 0; i < points.size(); i++) {

            Point point = points.get(i);

            if (point == null) {
                throw new IllegalArgumentException(
                        "Dataset contains a null point at index " + i
                );
            }

            if (!Double.isFinite(point.getX())
                    || !Double.isFinite(point.getY())) {

                throw new IllegalArgumentException(
                        "Point at index " + i
                        + " contains invalid coordinates"
                );
            }
        }
    }
}