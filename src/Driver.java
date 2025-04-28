import java.awt.BorderLayout;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;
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

        // Read file and call stop detection
        TripPoint.readFile("triplog.csv");
        tripPoints = TripPoint.getTrip();

        // Set up frame, include your name in the title
        JFrame frame = new JFrame("Trip Animation - Sithabiso Hlanze");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        // Set up Panel for input selections
        JPanel ctrlPanel = new JPanel();
        JComboBox<String> comboBox = new JComboBox<>(new String[] { "15", "30", "60", "90" });
        JCheckBox checkBox = new JCheckBox("Include Stops");
        JButton playButton = new JButton("Play");
        ctrlPanel.add(new JLabel("Animation Time:"));
        ctrlPanel.add(comboBox);
        ctrlPanel.add(checkBox);
        ctrlPanel.add(playButton);

        // Set up mapViewer with a custom tile source
        mapViewer = new JMapViewer();
        mapViewer.setTileSource(new OsmTileSource.Mapnik());
        mapViewer.setDisplayPosition(new Coordinate(35.211037, -97.438866), 10);

        // Add license attribution manually
        JLabel attributionLabel = new JLabel("© OpenStreetMap contributors");
        ctrlPanel.add(attributionLabel);

        // Add "Fix the Map" link
        JLabel fixMapLabel = new JLabel(
                "<html><a href='https://www.openstreetmap.org/fixthemap'>Fix the Map</a></html>");
        fixMapLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        fixMapLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI("https://www.openstreetmap.org/fixthemap"));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        ctrlPanel.add(fixMapLabel);

        // Add components to frame
        frame.setLayout(new BorderLayout());
        frame.add(ctrlPanel, BorderLayout.NORTH);
        frame.add(mapViewer, BorderLayout.CENTER);

        // Add Play button listener
        playButton.addActionListener(e -> {
            if (animationTimer != null && animationTimer.isRunning()) {
                animationTimer.stop();
            }
            mapViewer.removeAllMapMarkers();
            animationIndex = 0;

            // Run stop detection to populate movingtrip
            try {
                TripPoint.h1StopDetection(); // or h2StopDetection() based on your preference
            } catch (IOException ex) {
                System.err.println("Error running stop detection: " + ex.getMessage());
                return;
            }

            // Determine animation duration and points
            int duration = Integer.parseInt((String) comboBox.getSelectedItem());
            ArrayList<TripPoint> points = checkBox.isSelected() ? TripPoint.getTrip() : TripPoint.getMovingTrip();

            // Debugging: Check if points is null or empty
            if (points == null || points.isEmpty()) {
                System.err.println("Error: No points available for animation.");
                return; // Exit early to avoid further errors
            }

            startAnimation(points, duration);
        });

        // Show frame
        frame.setVisible(true);
    }

    private static void startAnimation(ArrayList<TripPoint> points, int duration) {
        int delay = (duration * 1000) / points.size();
        animationTimer = new Timer(delay, e -> {
            if (animationIndex < points.size()) {
                TripPoint currentPoint = points.get(animationIndex);
                Coordinate currentCoord = new Coordinate(currentPoint.getLat(), currentPoint.getLon());

                // Update pathCoordinates and draw the path
                mapViewer.addMapMarker(new MapMarkerDot(currentCoord));

                // Remove the previous marker and add the new one
                // if (animationIndex > 0) {
                //     mapViewer.removeAllMapMarkers();
                // }
                mapViewer.addMapMarker(new MapMarkerDot(currentCoord));

                animationIndex++;
            } else {
                animationTimer.stop();
            }
        });
        animationTimer.start();
    }
}

// int delay = (duration * 1000) / points.size(); // Calculate delay per point
// animationTimer = new Timer(delay, e -> {
// if (animationIndex < points.size()) {
// TripPoint currentPoint = points.get(animationIndex);
// Coordinate currentCoord = new Coordinate(currentPoint.getLat(),
// currentPoint.getLon());

// // Update pathCoordinates and draw the path
// pathCoordinates.add(currentCoord);
// mapViewer.addMapPolygon(new MapPolygonImpl(pathCoordinates));

// // Remove the previous marker and add the new one
// if (currentMarker != null) {
// mapViewer.removeMapMarker(currentMarker);
// }
// currentMarker = new IconMarker(currentCoord, new ImageIcon("raccoon.png"));
// mapViewer.addMapMarker(currentMarker);

// animationIndex++;
// } else {
// animationTimer.stop();
// }
// });
// animationTimer.start();