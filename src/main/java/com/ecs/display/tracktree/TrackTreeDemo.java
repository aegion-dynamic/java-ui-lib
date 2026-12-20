package com.ecs.display.tracktree;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Stand-alone preview of {@link TrackTreePanel}: sample tracks, a track added or
 * removed every two seconds, and the listener calls printed at the bottom.
 *
 * <pre>
 *   mvn -q package
 *   java -cp target/classes com.ecs.display.tracktree.TrackTreeDemo
 * </pre>
 */
public final class TrackTreeDemo {

    private TrackTreeDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                show();
            }
        });
    }

    private static void show() {
        final TrackTreePanel tree = new TrackTreePanel();
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.AIR,
            new Object[] {"S-1001", "S-1002", "S-1003"});
        tree.setTracks(TrackTreePanel.SYSTEM_TRACK, TrackTreePanel.SURFACE,
            new Object[] {"S-2001", "S-2002"});
        tree.setTracks(TrackTreePanel.TACTICAL_TRACK, TrackTreePanel.SUB_SURFACE,
            new Object[] {"T-3001"});

        final JLabel status = new JLabel("Click a type, then a track.");
        status.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        tree.addTrackTreeListener(new TrackTreeAdapter() {
            public void trackSelected(TrackTreeEvent event) {
                status.setText("Selected " + event.getTrack() + " in " + event.getGroup()
                    + " / " + event.getType() + " (" + event.getCount() + ")");
            }

            public void selectionCleared(TrackTreeEvent event) {
                status.setText("Cleared " + event.getTrack());
            }

            public void typeToggled(TrackTreeEvent event) {
                status.setText((event.isOpen() ? "Opened " : "Closed ") + event.getGroup()
                    + " / " + event.getType() + " (" + event.getCount() + ")");
            }
        });

        final Random random = new Random();
        final int[] next = {4000};
        Timer feed = new Timer(2000, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                String[] groups = tree.getGroupNames();
                String group = groups[random.nextInt(groups.length)];
                String[] types = tree.getTypeNames(group);
                String type = types[random.nextInt(types.length)];
                int count = tree.getTrackCount(group, type);
                if (count > 0 && random.nextInt(3) == 0) {
                    tree.removeTrack(group, type, tree.getTracks(group, type).get(0));
                } else {
                    tree.addTrack(group, type, "N-" + next[0]++);
                }
            }
        });
        feed.start();

        JPanel column = new JPanel(new BorderLayout());
        column.setBackground(Color.WHITE);
        column.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        column.add(tree, BorderLayout.NORTH);

        JFrame frame = new JFrame("Track Tree");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new JScrollPane(column), BorderLayout.CENTER);
        frame.getContentPane().add(status, BorderLayout.SOUTH);
        frame.setSize(new Dimension(420, 560));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
