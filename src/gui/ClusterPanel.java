/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author mmazn
 */

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

import model.Cluster;
import model.Point;

public class ClusterPanel extends JPanel {

    private List<Cluster> clusters;
    private List<List<Point>> centroidHistory;

    private final Color[] clusterColors = {
        Color.RED,
        Color.BLUE,
        Color.GREEN,
        Color.ORANGE,
        Color.MAGENTA,
        Color.CYAN,
        Color.PINK,
        Color.YELLOW
    };

    public ClusterPanel() {
        setBackground(Color.WHITE);
    }

    public void setClusters(List<Cluster> clusters) {
        this.clusters = clusters;
        repaint();
    }
    
    public void setCentroidHistory(List<List<Point>> centroidHistory) {
        this.centroidHistory = centroidHistory;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (clusters == null || clusters.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (Cluster cluster : clusters) {

            for (Point point : cluster.getPoints()) {

                minX = Math.min(minX, point.getX());
                maxX = Math.max(maxX, point.getX());

                minY = Math.min(minY, point.getY());
                maxY = Math.max(maxY, point.getY());
            }
        }

        if (centroidHistory != null) {

            for (List<Point> snapshot : centroidHistory) {

                for (Point centroid : snapshot) {

                    minX = Math.min(minX, centroid.getX());
                    maxX = Math.max(maxX, centroid.getX());

                    minY = Math.min(minY, centroid.getY());
                    maxY = Math.max(maxY, centroid.getY());
                }
            }
        }
        
        
        if (minX == Double.MAX_VALUE) {
            g2.dispose();
            return;
        }

        int margin = 40;

        int width = getWidth() - 2 * margin;
        int height = getHeight() - 2 * margin;

        double rangeX = Math.max(maxX - minX, 1);
        double rangeY = Math.max(maxY - minY, 1);

        if (centroidHistory != null && centroidHistory.size() > 1 && centroidHistory.get(0).size() == clusters.size()) {

            for (int clusterIndex = 0;
                    clusterIndex < clusters.size();
                    clusterIndex++) {

                Color color = clusterColors[
                        clusterIndex % clusterColors.length
                ];

                g2.setColor(color);

                for (int i = 1; i < centroidHistory.size(); i++) {

                    Point previous = centroidHistory.get(i - 1)
                            .get(clusterIndex);

                    Point current = centroidHistory.get(i)
                            .get(clusterIndex);

                    int x1 = margin + (int) (
                            (previous.getX() - minX) / rangeX * width
                    );

                    int y1 = getHeight() - margin - (int) (
                            (previous.getY() - minY) / rangeY * height
                    );

                    int x2 = margin + (int) (
                            (current.getX() - minX) / rangeX * width
                    );

                    int y2 = getHeight() - margin - (int) (
                            (current.getY() - minY) / rangeY * height
                    );

                    g2.drawLine(x1, y1, x2, y2);
                }

                Point initial = centroidHistory.get(0).get(clusterIndex);

                int startX = margin + (int) (
                        (initial.getX() - minX) / rangeX * width
                );

                int startY = getHeight() - margin - (int) (
                        (initial.getY() - minY) / rangeY * height
                );

                g2.fillOval(startX - 4, startY - 4, 8, 8);
            }
        }
        
        for (int i = 0; i < clusters.size(); i++) {

            Cluster cluster = clusters.get(i);

            Color color = clusterColors[
                    i % clusterColors.length
            ];

            g2.setColor(color);

            for (Point point : cluster.getPoints()) {

                int x = margin + (int) (
                        (point.getX() - minX) / rangeX * width
                );

                int y = getHeight() - margin - (int) (
                        (point.getY() - minY) / rangeY * height
                );

                g2.fillOval(x, y, 5, 5);
            }


            Point centroid = cluster.getCentroid();

            int cx = margin + (int) (
                    (centroid.getX() - minX) / rangeX * width
            );

            int cy = getHeight() - margin - (int) (
                    (centroid.getY() - minY) / rangeY * height
            );

            g2.setColor(Color.BLACK);
            g2.fillOval(cx - 7, cy - 7, 14, 14);

            g2.setColor(color);
            g2.drawOval(cx - 7, cy - 7, 14, 14);
        }

        g2.dispose();
    }
}

