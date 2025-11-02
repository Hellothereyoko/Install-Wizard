package com.installwizard.UserInteraction;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.ImageIcon;
import java.net.URL;

/**
 * This class handles the installation of required dependencies
 * for the Ay, Tony! program.
 */
public class WizardGreeter {

    /**
     * This method presents the user with an option to proceed with installation.
     * @throws Exception 
     */
    public static void bootInstaller() throws Exception {
        
        // Load Merlin icon from resources
        ImageIcon wizIcon = null;
        try {
            URL iconURL = WizardGreeter.class.getResource("/merlin.png");
            if (iconURL != null) {
                wizIcon = new ImageIcon(iconURL);
            }
        } catch (Exception e) {
            System.err.println("Could not load icon: " + e.getMessage());
        }

        // Dialog Box Params
        Object[] twoOptions = {"Exit", "Proceed"};
        Object message = """
                                                    Welcome to the "Ay Tony!" installer! 
                         
                         Merlin will help you install all required components to give you the best experience! 
                         Do you wanna proceed?""";
        
        // Create a JOptionPane with icon
        JOptionPane pane = new JOptionPane(
            message,
            JOptionPane.QUESTION_MESSAGE,
            JOptionPane.YES_NO_OPTION,
            wizIcon,  // Use the loaded icon here
            twoOptions,
            twoOptions[1]
        );
        
        // Dialog box title 
        JDialog dialog = pane.createDialog(null, "Merlin: The Install Wizard");
        dialog.setVisible(true);

        // Get the selected value
        Object selectedValue = pane.getValue();
        int bootQuestion = -1;
        
        if (selectedValue != null) {
            for (int i = 0; i < twoOptions.length; i++) {
                if (selectedValue.equals(twoOptions[i])) {
                    bootQuestion = i;
                    break;
                }
            }
        }
        
        // Explicitly dispose the dialog
        dialog.dispose();
        
        // Check user input
        if (bootQuestion == 0) {
            System.out.println("Aborting");
            System.exit(0);
        } else if (bootQuestion == 1) {
            // Create and show progress window, then run installation
            InstallWindow progressWindow = new InstallWindow();
            progressWindow.dependsInterface();
            progressWindow.runInstallation();
        }
    }

    public static void endDialog() {}
}