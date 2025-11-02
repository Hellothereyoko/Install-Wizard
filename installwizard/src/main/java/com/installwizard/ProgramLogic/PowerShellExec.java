package com.installwizard.ProgramLogic;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Executes a single PowerShell command that installs Scoop (if needed) and Maven.
 */
public class PowerShellExec {

    // Regex pattern to find progress reports from the PowerShell output
    private static final Pattern PROGRESS_PATTERN = Pattern.compile("^\\[PROGRESS:(\\d+)\\]\\s*(.*)");

    private static int executePowerShellCommand(String command, String description, ProgressReporter reporter) {
        try {
            System.out.println("\n=== " + description + " ===\n");

            ProcessBuilder processBuilder = new ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-ExecutionPolicy", "Bypass",
                "-Command", command
            );

            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                    
                    // Check for progress markers and update the GUI
                    Matcher matcher = PROGRESS_PATTERN.matcher(line);
                    if (reporter != null && matcher.find()) {
                        try {
                            int percentage = Integer.parseInt(matcher.group(1));
                            String detail = matcher.group(2).trim();
                            reporter.reportStatus(detail, percentage);
                        } catch (NumberFormatException e) {
                            // Safely ignore malformed progress lines
                            System.err.println("Malformed progress line: " + line);
                        }
                    }
                }
            }

            int exitCode = process.waitFor();
            System.out.println("\n[ PowerShell exited with code: " + exitCode + " ]\n");
            return exitCode;

        } catch (IOException | InterruptedException e) {
            System.err.println("** INSTALLATION ERROR **: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Installs Scoop and Maven in one PowerShell session.
     * Returns true on success, false otherwise.
     */
    public static boolean installScoopAndMaven(ProgressReporter reporter) {
        // Build the PowerShell command with progress reporting markers.
        String command =
            "$ErrorActionPreference = 'Stop'; " +
            "try { " +
                "Write-Host '=== Starting Dependency Installation ==='; " +
                "Write-Host '[PROGRESS:10] Starting installation...'; " +

                // Check and install Scoop if missing
                "Write-Host '[PROGRESS:20] Checking for Scoop...'; " +
                "if (-not (Get-Command scoop -ErrorAction SilentlyContinue)) { " +
                    "Write-Host 'Installing Scoop...' ; " +
                    "Invoke-RestMethod -Uri 'https://get.scoop.sh' | Invoke-Expression; " +
                    "Write-Host '[PROGRESS:40] Scoop installed successfully'; " +
                "} else { " +
                    "Write-Host 'Scoop already installed.' ; " +
                    "Write-Host '[PROGRESS:40] Scoop check complete'; " +
                "} " +

                // Refresh environment to pick up Scoop (critical for fresh installs)
                "$env:PATH = [System.Environment]::GetEnvironmentVariable('Path', 'User') + ';' + " +
                    "[System.Environment]::GetEnvironmentVariable('Path', 'Machine'); " +

                // Check and add main bucket if needed
                "Write-Host '[PROGRESS:50] Checking Scoop main bucket...'; " +
                "$buckets = scoop bucket list; " +
                "if (-not ($buckets -match 'main')) { " +
                    "Write-Host 'Adding main bucket...' ; " +
                    "scoop bucket add main; " +
                    "Write-Host '[PROGRESS:60] Main bucket added'; " +
                "} else { " +
                    "Write-Host 'Main bucket already present.' ; " +
                    "Write-Host '[PROGRESS:60] Bucket check complete'; " +
                "} " +

                // Check and install Maven
                "Write-Host '[PROGRESS:70] Checking for Maven...'; " +
                "if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { " +
                    "Write-Host 'Installing Maven via Scoop (this may take a moment)...' ; " +
                    "scoop install main/maven; " +  // FIX: Specify bucket explicitly
                    "Write-Host '[PROGRESS:85] Maven installed'; " +
                "} else { " +
                    "Write-Host 'Maven already installed.' ; " +
                    "Write-Host '[PROGRESS:85] Maven check complete'; " +
                "} " +

                // Refresh PATH again to ensure Maven is available
                "$env:PATH = [System.Environment]::GetEnvironmentVariable('Path', 'User') + ';' + " +
                    "[System.Environment]::GetEnvironmentVariable('Path', 'Machine'); " +

                // Verify installation
                "Write-Host '[PROGRESS:95] Verifying Maven installation...'; " +
                "$mavenVersion = mvn -version 2>&1; " +
                "Write-Host $mavenVersion; " +

                "Write-Host '[PROGRESS:100] Installation completed successfully'; " +
                "Write-Host '=== Maven installation completed ==='; " +
                "Write-Host 'NOTE: You may need to restart your terminal or IDE to use Maven.'; " +
            "} catch { " +
                "Write-Host '*** Installation failed ***' ; " +
                "Write-Host $_.Exception.Message ; " +
                "exit 1 ; " +
            "}";

        int exitCode = executePowerShellCommand(command, "Scoop + Maven Installer", reporter);

        if (exitCode == 0) {
            System.out.println("\nScoop + Maven installation completed successfully!");
            System.out.println("Note: You may need to restart your terminal or IDE to use Maven.");
            return true;
        } else {
            System.err.println("Installation failed with exit code: " + exitCode);
            return false;
        }
    }

    /**
     * Check if Maven is already installed and accessible.
     * Returns true if Maven is found in PATH.
     */
    public static boolean isMavenInstalled() {
        String checkCmd = "if (Get-Command mvn -ErrorAction SilentlyContinue) { exit 0 } else { exit 2 }";
        int code = executePowerShellCommand(checkCmd, "Check Maven", null); 
        return code == 0;
    }
}