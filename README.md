# Taxi System Simulation

## Description

An application using *JADE* agents for simulating taxi service in a city.

There are 4 types of agents developed and used in this simulation:

- TaxiDispatch agent, responsible for orchestrating drivers based on cutomer requests.
- Customer agent, created on a random point in the city (grid map with roads) and sends request for a ride to TaxiDispatch.
- Driver agent, awaits requests from TaxuDispatch and then bids against other drivers for a request.
- CityGui agent, extra agent responsible for graphical interface for setting up city map and simulation parameters.

## How to run

Before running application, you need to have *at least* Java 21. If you have correct version, download **TaxiSystemSimulation.jar** from releases in this repository and run it using `java -jar ./TaxiSystemSimulation.jar`.

You can difine city map width and height, how many roads to remove (for more difficult terrain pathing) and amount of drivers/customer agents to run in a simulation.

After simulation is started, you can see their communication in the command line window and some stats regarding requests and their costs in the GUI.

## AI disclosure

AI was used in creating CityMap class concept and initial implementation and in guided implementation of CityGui agent.

--------

Created as part of project for university.
