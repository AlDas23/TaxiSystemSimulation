package grp.AlexD.Agents;

import grp.AlexD.Extras.CityMap;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.gui.GuiAgent;
import jade.gui.GuiEvent;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.wrapper.StaleProxyException;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class CityGuiAgent extends GuiAgent {
    private static final int START = 1;

    private final JSpinner width = spinner(10, 2, 100);
    private final JSpinner height = spinner(8, 2, 100);
    private final JSpinner removed = spinner(30, 0, 10000);
    private final JSpinner seed = spinner(42, 0, 100000);
    private final JSpinner drivers = spinner(3, 1, 100);
    private final JSpinner customers = spinner(10, 1, 1000);
    private final JSpinner interval = spinner(2000, 100, 60000);
    private final JSpinner maxCustomers = spinner(20, 0, 1000);

    private final JLabel requestsLabel = new JLabel("0");
    private final JLabel completedLabel = new JLabel("0");
    private final JLabel averageLabel = new JLabel("-");
    private JFrame frame;

    private int requests, completed, totalCost;

    @Override
    protected void setup() {
        SwingUtilities.invokeLater(this::buildWindow);

        MessageTemplate stats = MessageTemplate.MatchOntology("stats");
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive(stats);
                if (msg == null) { block(); return; }
                if (msg.getContent().equals("REQUEST")) {
                    requests++;
                } else {
                    completed++;
                    totalCost += Integer.parseInt(msg.getContent());
                }
                String r = String.valueOf(requests);
                String c = String.valueOf(completed);
                String a = completed == 0 ? "-" : String.format("%.2f", (double) totalCost / completed);
                SwingUtilities.invokeLater(() -> {
                    requestsLabel.setText(r);
                    completedLabel.setText(c);
                    averageLabel.setText(a);
                });
            }
        });
    }

    private static JSpinner spinner(int value, int min, int max) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    }

    private void buildWindow() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(panel, "Map width", width);
        add(panel, "Map height", height);
        add(panel, "Roads to remove", removed);
        add(panel, "Map seed", seed);
        add(panel, "Drivers", drivers);
        add(panel, "Max concurrent customers", customers);
        add(panel, "New customer every (ms)", interval);
        add(panel, "Stop at x customers (0 for infinite)", maxCustomers);

        JButton start = new JButton("Start");
        start.addActionListener(e -> {
            start.setEnabled(false);
            GuiEvent event = new GuiEvent(this, START);
            for (JSpinner s : new JSpinner[]{width, height, removed, seed, drivers, customers, interval, maxCustomers}) {
                event.addParameter(s.getValue());
            }
            postGuiEvent(event);
        });
        add(panel, "", start);
        add(panel, "Requests", requestsLabel);
        add(panel, "Completed rides", completedLabel);
        add(panel, "Average accepted cost", averageLabel);

        frame = new JFrame("Taxi simulation");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setVisible(true);
    }

    private static void add(JPanel panel, String label, JComponent component) {
        panel.add(new JLabel(label));
        panel.add(component);
    }

    @Override
    protected void onGuiEvent(GuiEvent event) {
        if (event.getType() != START) return;
        int[] v = new int[8];
        for (int i = 0; i < v.length; i++) v[i] = (Integer) event.getParameter(i);

        CityMap map = new CityMap(v[0], v[1], v[2], v[3]);
        int driverCount = v[4], maxActive = v[5], maxTotal = v[7];
        Random random = new Random();
        Object[] driverNames = new Object[driverCount];
        for (int i = 0; i < driverCount; i++) {
            driverNames[i] = "driver" + (i + 1);
            launch("driver" + (i + 1), DriverAgent.class, new Object[]{map, random.nextInt(map.size())});
        }
        launch("dispatcher", TaxiDispatchAgent.class, driverNames);

        addBehaviour(new TickerBehaviour(this, v[6]) {
            private int created;

            @Override
            protected void onTick() {
                if (created - completed >= maxActive) return;
                created++;
                launch("customer" + created, CustomerAgent.class, new Object[]{map});
                if (maxTotal != 0 && created >= maxTotal) stop();
            }
        });
    }

    private void launch(String name, Class<?> type, Object[] args) {
        try {
            getContainerController().createNewAgent(name, type.getName(), args).start();
        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}