package grp.AlexD.Agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.proto.ContractNetInitiator;

import java.util.*;

public class TaxiDispatchAgent extends Agent {

    @Override
    protected void setup() {
        MessageTemplate requests = MessageTemplate.MatchPerformative(ACLMessage.REQUEST);

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage request = receive(requests);
                if (request == null) { block(); return; }
                addBehaviour(new Auction(request));
            }
        });
    }

    private void notifyGui(String content) {
        ACLMessage m = new ACLMessage(ACLMessage.INFORM);
        m.addReceiver(new AID("gui", AID.ISLOCALNAME));
        m.setOntology("stats");
        m.setContent(content);
        send(m);
    }

    private void retryLater(ACLMessage request) {
        addBehaviour(new WakerBehaviour(this, 2000) {
            @Override
            protected void onWake() {
                addBehaviour(new Auction(request));
            }
        });
    }

    private class Auction extends ContractNetInitiator {
        private final ACLMessage request;
        private AID winner;
        private int winningCost;

        Auction(ACLMessage request) {
            super(TaxiDispatchAgent.this, new ACLMessage(ACLMessage.CFP));
            this.request = request;
        }

        @Override
        protected Vector prepareCfps(ACLMessage cfp) {
            for (Object name : getArguments()) {
                cfp.addReceiver(new AID((String) name, AID.ISLOCALNAME));
            }
            cfp.setContent(request.getContent());
            cfp.setReplyByDate(new Date(System.currentTimeMillis() + 3000));
            return new Vector<>(List.of(cfp));
        }

        @Override
        protected void handleAllResponses(Vector responses, Vector acceptances) {
            ACLMessage best = null;
            int bestCost = Integer.MAX_VALUE;
            for (Object o : responses) {
                ACLMessage response = (ACLMessage) o;
                if (response.getPerformative() != ACLMessage.PROPOSE) continue;

                ACLMessage answer = response.createReply();
                answer.setPerformative(ACLMessage.REJECT_PROPOSAL);
                acceptances.add(answer);

                int cost = Integer.parseInt(response.getContent());
                if (cost < bestCost) {
                    bestCost = cost;
                    best = answer;
                    winner = response.getSender();
                }
            }
            if (best == null) {
                retryLater(request);   // everyone is busy
                return;
            }
            winningCost = bestCost;
            best.setPerformative(ACLMessage.ACCEPT_PROPOSAL);
            best.setContent(request.getContent());
            System.out.println("dispatcher: " + winner.getLocalName() + " takes "
                    + request.getSender().getLocalName() + " (cost " + bestCost + ")");
        }

        @Override
        protected void handleInform(ACLMessage inform) {
            ACLMessage done = request.createReply();
            done.setPerformative(ACLMessage.INFORM);
            send(done);
            notifyGui(String.valueOf(winningCost));
        }

        @Override
        protected void handleFailure(ACLMessage failure) {
            if (failure.getSender().equals(winner)) retryLater(request);
        }
    }
}
