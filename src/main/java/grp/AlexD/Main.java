package grp.AlexD;

import grp.AlexD.Agents.CityGuiAgent;
import jade.core.Runtime;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;

public class Main {
    public static void main(String[] args) throws Exception {
        AgentContainer c = Runtime.instance().createMainContainer(new ProfileImpl());
        c.createNewAgent("gui", CityGuiAgent.class.getName(), null).start();
    }
}
