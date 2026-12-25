package grp.AlexD.Agents;

import grp.AlexD.Extras.CityMap;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.ArrayDeque;
import java.util.Deque;

public class DriverAgent extends Agent {
    private CityMap map;
    private int position;
    private String state = "FREE";

    @Override
    protected void setup() {
        map = (CityMap) getArguments()[0];
        position = (Integer) getArguments()[1];
        report();

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                if (msg.getPerformative() == ACLMessage.CFP) {
                    ACLMessage reply = msg.createReply();
                    if (state.equals("FREE")) {
                        String[] p = msg.getContent().split(";");
                        int cost = map.path(position, Integer.parseInt(p[0])).size();
                        reply.setPerformative(ACLMessage.PROPOSE);
                        reply.setContent(String.valueOf(cost));
                    } else {
                        reply.setPerformative(ACLMessage.REFUSE);
                    }
                    send(reply);
                } else if (msg.getPerformative() == ACLMessage.ACCEPT_PROPOSAL) {
                    // The accept message must carry "<pickup>;<destination>"
                    if (state.equals("FREE")) {
                        startJob(msg);
                    } else {
                        ACLMessage reply = msg.createReply();
                        reply.setPerformative(ACLMessage.FAILURE);
                        send(reply);
                    }
                }
            }
        });
    }

    private void startJob(ACLMessage accept) {
        String[] p = accept.getContent().split(";");
        int pickup = Integer.parseInt(p[0]);
        int destination = Integer.parseInt(p[1]);
        Deque<Integer> route = new ArrayDeque<>(map.path(position, pickup));
        state = "TO_PICKUP";
        report();

        addBehaviour(new TickerBehaviour(this, 1000) {   // one road segment per tick
            @Override
            protected void onTick() {
                if (!route.isEmpty()) {
                    position = route.poll();
                } else if (state.equals("TO_PICKUP")) {
                    state = "WITH_CUSTOMER";
                    route.addAll(map.path(position, destination));
                } else {
                    state = "FREE";
                    ACLMessage done = accept.createReply();
                    done.setPerformative(ACLMessage.INFORM);
                    send(done);
                    stop();
                }
                report();
            }
        });
    }

    private void report() {
        System.out.printf("%s: node %d (%d,%d) %s%n",
                getLocalName(), position, map.x(position), map.y(position), state);
    }
}