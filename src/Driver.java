import java.awt.BorderLayout;
import java.awt.Image;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.tilesources.OsmTileSource;

public class Driver {

    private static JMapViewer mapViewer;
    private static Timer animationTimer;
    private static int animationIndex;
    private static ArrayList<TripPoint> tripPoints;

    public static void main(String[] args) throws FileNotFoundException, IOException {
        // Set global User-Agent for HTTP requests
        System.setProperty("http.agent", "TripAnimationApp/1.0 (Sithabiso Hlanze)");

        TripPoint.readFile("triplog.csv");
        tripPoints = TripPoint.getTrip();

        JFrame frame = new JFrame("Trip Animation - Sithabiso Hlanze");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        JPanel ctrlPanel = new JPanel();
        JComboBox<String> comboBox = new JComboBox<>(new String[] { "15", "30", "60", "90" });
        JCheckBox checkBox = new JCheckBox("Include Stops");
        JButton playButton = new JButton("Play");
        ctrlPanel.add(new JLabel("Animation Time:"));
        ctrlPanel.add(comboBox);
        ctrlPanel.add(checkBox);
        ctrlPanel.add(playButton);

        mapViewer = new JMapViewer();
        mapViewer.setTileSource(new OsmTileSource.Mapnik());
        mapViewer.setDisplayPosition(new Coordinate(35.211037, -97.438866), 10);

        // Adding licence attribution label
        JLabel attributionLabel = new JLabel("© OpenStreetMap contributors");
        ctrlPanel.add(attributionLabel);

        frame.setLayout(new BorderLayout());
        frame.add(ctrlPanel, BorderLayout.NORTH);
        frame.add(mapViewer, BorderLayout.CENTER);

        playButton.addActionListener(e -> {
            if (animationTimer != null && animationTimer.isRunning()) {
                animationTimer.stop();
            }
            mapViewer.removeAllMapMarkers();
            animationIndex = 0;

            try {
                TripPoint.h1StopDetection();
            } catch (IOException ex) {
                System.err.println("Error running stop detection: " + ex.getMessage());
                return;
            }

            int duration = Integer.parseInt((String) comboBox.getSelectedItem());
            ArrayList<TripPoint> points = checkBox.isSelected() ? TripPoint.getTrip() : TripPoint.getMovingTrip();

            if (points == null || points.isEmpty()) {
                System.err.println("Error: No points available for animation.");
                return;
            }

            startAnimation(points, duration);
        });

        frame.setVisible(true);
    }

    private static void startAnimation(ArrayList<TripPoint> points, int duration) {
        int delay = (duration * 1000) / points.size(); // Calculating the delay based on the number of points and the
                                                       // selected duration
        animationTimer = new Timer(delay, e -> {
            if (animationIndex < points.size()) {
                TripPoint currentPoint = points.get(animationIndex);
                Coordinate currentCoord = new Coordinate(currentPoint.getLat(), currentPoint.getLon());

                // Drawing the line for the path followed
                if (animationIndex > 0) {
                    TripPoint previousPoint = points.get(animationIndex - 1);
                    Coordinate previousCoord = new Coordinate(previousPoint.getLat(), previousPoint.getLon());
                    List<Coordinate> route = new ArrayList<>(Arrays.asList(previousCoord, currentCoord, currentCoord));
                    mapViewer.addMapPolygon(new MapPolygonImpl(route));
                }

                // Removing the previous raccoon head marker
                mapViewer.removeAllMapMarkers();

                // Adding the new raccoon head marker
                IconMarker currentMarker = new IconMarker(currentCoord, new ImageIcon("raccoon.png").getImage());
                mapViewer.addMapMarker(currentMarker);

                animationIndex++;
            } else {
                animationTimer.stop();
            }
        });
        animationTimer.start();
    }
}