package com.installwizard;

import com.installwizard.ProgramLogic.WizardFunctions;

/*
 * This class represents the main runtime for the install wizard 
 * where this faces the user and calls subroutines for the wizard
 */
public class Main {
    /**
     * @param args
     * 
     * This class is the execution order of the entire program. The following internal modules execute under this:
     * 
     * 
     * WizardFunctions.installDepends():
     * 
     *     1) WizardGreeter.bootInstaller       -> Greet usr with the wizard and ask to continue 
     *     2) PowerShellExec.installScoop()     -> Install Scoop to usr dir to help with maven 
     *     3) PowerShellExec.compileMaven()     -> Install & compile mvn into usr dir
     * 
     * 
     * WizardFunctions.installRuntime():
     * 
     * 
     * 
     * 
     * WizardFunctions.integrityCheck():
     * 
     * 
     * 
     * 
     */
    public static void main(String[] args) throws Exception {
       
        
    WizardFunctions.installDepends();                   // INSTALL REQUIRED DEPENDANCIES FOR THE PROGRAM 


    //WizardFunctions.installRuntime();                 // INSTALL THE ACTUAL RUNTIME 
            //Git clone repo 
            //Install into .jar 
            

    //WizardFunctions.integrityCheck();                 // VERIFY INSTALLATION INTEGRITY 
            //Hash .jar to known working .jar
            //Export .jar to OS executable

        
    }
}