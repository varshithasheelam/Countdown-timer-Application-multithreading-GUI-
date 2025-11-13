import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.sound.sampled.*;
import java.io.*;

public class Main extends JFrame {
    private JLabel label;
    private JTextField timeInput;
    private JButton startButton, pauseButton, resumeButton, resetButton;
    private Timer timer;
    private int timeLeft = 0;
    private boolean paused = false;

    public Main() {
        setTitle("Countdown Timer Application");
        setSize(300, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        setLocationRelativeTo(null); // Center the window

        label = new JLabel("Time left: 0");
        label.setFont(new Font("Arial", Font.BOLD, 16));

        timeInput = new JTextField(5);
        startButton = new JButton("Start");
        pauseButton = new JButton("Pause");
        resumeButton = new JButton("Resume");
        resetButton = new JButton("Reset");

        add(new JLabel("Enter seconds:"));
        add(timeInput);
        add(startButton);
        add(pauseButton);
        add(resumeButton);
        add(resetButton);
        add(label);

        // Initial button states
        pauseButton.setEnabled(false);
        resumeButton.setEnabled(false);
        resetButton.setEnabled(false);

        // Timer updates every 1 second
        timer = new Timer(1000, e -> updateTimer());

        // Button actions
        startButton.addActionListener(e -> startTimer());
        pauseButton.addActionListener(e -> pauseTimer());
        resumeButton.addActionListener(e -> resumeTimer());
        resetButton.addActionListener(e -> resetTimer());
    }

    private void startTimer() {
        try {
            timeLeft = Integer.parseInt(timeInput.getText());
            if (timeLeft <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a positive number.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            return;
        }

        label.setText("Time left: " + timeLeft);
        timer.start();
        paused = false;

        startButton.setEnabled(false);
        pauseButton.setEnabled(true);
        resumeButton.setEnabled(false);
        resetButton.setEnabled(true);
    }

    private void pauseTimer() {
        paused = true;
        timer.stop();
        pauseButton.setEnabled(false);
        resumeButton.setEnabled(true);
    }

    private void resumeTimer() {
        paused = false;
        timer.start();
        pauseButton.setEnabled(true);
        resumeButton.setEnabled(false);
    }

    private void resetTimer() {
        timer.stop();
        timeLeft = 0;
        label.setText("Time left: 0");
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        resumeButton.setEnabled(false);
        resetButton.setEnabled(false);
    }

    private void updateTimer() {
        if (!paused && timeLeft > 0) {
            timeLeft--;
            label.setText("Time left: " + timeLeft);
        } else if (timeLeft == 0) {
            timer.stop();
            playSoundAlarm();  // Play longer sound alarm here
            label.setText("Time's up!");
            startButton.setEnabled(true);
            pauseButton.setEnabled(false);
            resumeButton.setEnabled(false);
            resetButton.setEnabled(true);
        }
    }

    // Method to play the sound alarm looping 4 times total
    private void playSoundAlarm() {
        try {
            InputStream audioSrc = getClass().getResourceAsStream("/alarm.wav");
            if (audioSrc == null) {
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            // Loop the clip 3 additional times (4 plays)
            clip.loop(3);
            clip.start();

            // Thread to close the clip after playing fully
            new Thread(() -> {
                try {
                    Thread.sleep(clip.getMicrosecondLength() / 1000 * 4); // wait for 4x duration
                } catch (InterruptedException ignored) {}
                clip.close();
            }).start();

        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}