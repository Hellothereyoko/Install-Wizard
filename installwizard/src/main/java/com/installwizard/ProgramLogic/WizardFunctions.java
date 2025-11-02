
package com.installwizard.ProgramLogic;
import com.installwizard.UserInteraction.WizardGreeter;


/*
 * This class is responsible for the underlying logic of the install wizard.
 * It passes these commands to main as an abstracted method that helps the devs to understand what I'm
 * doing here. Pretty much most of these will be static to some degree, handled by their respective functions.
 * 
 * The 3 phases of the installer are outlined here and are the only thing main sees
 * The phases are:
 * 
 * 
 */
public class WizardFunctions {


    /*
     * This method installs the required depends for our UML editor.
     * It installs the following:
     * 
     * Scoop        -> A handler to directly pull & compile mvn into the system  
     * Maven        -> The actual java backend used by our program...
     */
    public static void installDepends() throws Exception{
        
        //Greet User with a Window containing choices
        WizardGreeter.bootInstaller();

    }



    /*
     * This method serves as the main Runtime installation routine. It will do the following:
     * 
     * Download & check src code for validity; if valid it will compress into a .jar file 
     * After .jar is complete: hash it against a known working .jar file of the program 
     * Decide which OS to port the jar to: Then use 3rd party app to export the file to an OS executable
     */
    public void installRuntime(){}



    /*
     * This method serves to check and validate our install process to make sure this actually works.
     * It accomplishes this through the following routine:
     * 
     * Hash known working OS executable against the one made. If all good: move on to testing the OS executable
     * If executable launches with no issue: it passes the 2nd check 
     * If all tests pass return a success msg to the usr 
     * Pass to end of wizard dialog 
     */
    public void integrityCheck(){}


    
}
