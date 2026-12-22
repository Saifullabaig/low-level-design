/**
 * Demo scenario for the traffic signal module: four roads with identical light timings,
 * cycling started, an emergency on Broadway, then everything stopped after about four seconds.
 */
public class TrafficSignalSystemDemo {
    public static void run() throws InterruptedException {
        TrafficController trafficController = TrafficController.getInstance();

        // Create roads, each with its own light (short phases, to keep the demo quick)
        String[] names = {"Main Street", "Broadway", "Park Avenue", "Elm Street"};
        for (int i = 1; i <= names.length; i++) {
            Road road = new Road("R" + i, names[i - 1]);
            road.setTrafficLight(new TrafficLight("TL" + i, 600, 300, 900));
            trafficController.addRoad(road);
        }

        // Start traffic control
        trafficController.startTrafficControl();
        Thread.sleep(300);

        // Simulate an emergency on a specific road, while its light is red
        trafficController.handleEmergency("R2", 1500);
        Thread.sleep(3500);

        trafficController.stopTrafficControl();
        System.out.println("Traffic control stopped");
    }
}
