

package com.installwizard.ProgramLogic;

/**
 * Interface used by PowerShellExec to report real-time status and progress updates
 * back to the GUI thread (InstallWindow).
 */
public interface ProgressReporter {
    /**
     * Reports a step status message and a percentage update.
     * @param message The detailed message about the current step.
     * @param percentage The current percentage of completion (0-100).
     */
    void reportStatus(String message, int percentage);
}
