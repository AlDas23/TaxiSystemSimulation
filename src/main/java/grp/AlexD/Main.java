package grp.AlexD;

import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

public class Main {
    public static void main(String[] args) {
        try {
            Runtime rt = Runtime.instance();
            Profile p = new ProfileImpl();
            AgentContainer container = rt.createMainContainer(p);

            // Start RMA GUI
            AgentController rma = container.createNewAgent("rma", "jade.tools.rma.rma", null);
            rma.start();
        } catch (Exception e) {
            /*  */
            e.printStackTrace();
        }
    }
}
