import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import org.json.*;

public class TimelineApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TimelineApp().createAndShowGUI());
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Interactive Timeline");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JSONArray events = loadEvents("events.json");

        for (int i = 0; i < events.length(); i++) {
            JSONObject ev = events.getJSONObject(i);
            listModel.addElement(ev.getInt("year") + " - " + ev.getString("title"));
        }

        JList<String> eventList = new JList<>(listModel);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(eventList);

        eventList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double-click event
                    int index = eventList.getSelectedIndex();
                    if (index >= 0) {
                        JSONObject ev = events.getJSONObject(index);
                        showEventModal(frame, ev);
                    }
                }
            }
        });

        frame.add(scrollPane);
        frame.setVisible(true);
    }

    private JSONArray loadEvents(String filename) {
        try {
            String content = Files.readString(Paths.get(filename));
            return new JSONArray(content);
        } catch (IOException e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    private void showEventModal(JFrame parent, JSONObject event) {
        JDialog dialog = new JDialog(parent, "Event Details", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel(event.getString("title"), JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        JTextArea desc = new JTextArea(event.getString("description"));
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);

        JLabel imageLabel = new JLabel("Image: " + event.getString("imageURL"));

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        content.add(title, BorderLayout.NORTH);
        content.add(new JScrollPane(desc), BorderLayout.CENTER);
        content.add(imageLabel, BorderLayout.SOUTH);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(closeBtn, BorderLayout.PAGE_END);

        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
