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

    KMeansResult fit(
            List<Point> points,
            KMeansConfig config
    );
}
