package com.installwizard.UserInteraction;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JProgressBar;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import java.awt.Font;
import java.awt.HeadlessException;

import com.installwizard.ProgramLogic.PowerShellExec;
import com.installwizard.ProgramLogic.ProgressReporter; // NEW IMPORT

/*This class serves as the main window for */
public class InstallWindow {

    private JFrame homeWindow;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JLabel detailLabel;

    public void dependsInterface(){

        try {
       
            homeWindow = new JFrame("Merlin: Installing Dependencies");   
            homeWindow.setAlwaysOnTop(true);

            // Window Attributes 
            homeWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //Junk it when closed...
            homeWindow.setSize(600, 200);
            homeWindow.setLocationRelativeTo(null);
            homeWindow.setAlwaysOnTop(true);
            homeWindow.setLayout(new BorderLayout(10, 10));

            // Create main panel with padding
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

            // Status label (top)
            statusLabel = new JLabel("Initializing installation...", SwingConstants.CENTER);
            statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
            mainPanel.add(statusLabel, BorderLayout.NORTH);

            // Progress bar (center)
            progressBar = new JProgressBar(0, 100);
            progressBar.setValue(0);
            progressBar.setStringPainted(true);
            progressBar.setString("0%");
            mainPanel.add(progressBar, BorderLayout.CENTER);

            // Detail label (bottom)
            detailLabel = new JLabel("Please wait...", SwingConstants.CENTER);
            detailLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            mainPanel.add(detailLabel, BorderLayout.SOUTH);

            homeWindow.add(mainPanel);
            homeWindow.setVisible(true);
        }
      
        catch (HeadlessException e) {
            System.out.println("***GUI ERR***: " + e);
        }
    }

    // Helper methods to update UI
    private void updateProgress(int value) {
        // Ensure progress is capped at 100
        int safeValue = Math.min(100, Math.max(0, value)); 
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(safeValue);
            progressBar.setString(safeValue + "%");
        });
    }

    private void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(message);
        });
    }

    private void updateDetail(String message) {
        SwingUtilities.invokeLater(() -> {
            detailLabel.setText(message);
        });
    }

    /**
     * Runs the full installation process with progress tracking
     */
    public void runInstallation() {

    new Thread(() -> {
        
        updateProgress(0);
        updateStatus("Starting installation...");
        updateDetail("Preparing to install dependencies...");

        // Define the ProgressReporter implementation (Lambda used for brevity)
        ProgressReporter reporter = (message, percentage) -> {
            updateProgress(percentage);
            updateStatus("Installing Dependencies"); // Keep status consistent during install phase
            updateDetail(message);
        };
        
        // Begin full dependency install (Scoop + Maven)
        // Pass the reporter to get real-time progress updates
        boolean success = PowerShellExec.installScoopAndMaven(reporter);

        if (!success) {
            updateStatus("Installation Failed");
            updateDetail("One or more dependencies failed to install. Check console for details.");
            return;
        }

        // Success feedback
        updateProgress(100);
        updateStatus("Installation Complete!");
        updateDetail("Scoop and Maven installed successfully.");
        
        // Pause to show success
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            System.out.println("***MERLIN ERR*** " + e);
        }

        // Close the window
        SwingUtilities.invokeLater(() -> {
            if (homeWindow != null) homeWindow.dispose();
        });
    }).start();
}

}