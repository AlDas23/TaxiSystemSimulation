package grp.AlexD.Agents;

import grp.AlexD.Extras.CityMap;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Random;

public class CustomerAgent extends Agent {
    @Override
    protected void setup() {
        CityMap map = (CityMap) getArguments()[0];
        Random random = new Random();
        int pickup = random.nextInt(map.size());
        int destination = (pickup + 1 + random.nextInt(map.size() - 1)) % map.size();

        ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(new AID("dispatcher", AID.ISLOCALNAME));
        request.setContent(pickup + ";" + destination);
        send(request);
        System.out.println(getLocalName() + ": ride wanted from " + pickup + " to " + destination);

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) { block(); return; }
                if (msg.getPerformative() == ACLMessage.INFORM) {
                    System.out.println(getLocalName() + ": arrived, thank you");
                    doDelete();
                }
            }
        });
    }
}
