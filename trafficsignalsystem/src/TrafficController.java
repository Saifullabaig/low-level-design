import java.util.HashMap;
import java.util.Map;

/**
 * Coordinates every {@link Road}'s {@link TrafficLight}: starts the timing cycle and handles
 * emergency overrides.
 *
 * <p>Pattern: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}).
 *
 * <p>Concurrency: {@link #startTrafficControl()} starts one thread per road, so lights cycle
 * independently. Lights are not coordinated with each other (two crossing roads can both be
 * green). The road map is a plain {@link HashMap}: add roads before starting control.
 */
public class TrafficController {
    private static TrafficController instance;
    private final Map<String, Road> roads;

    private TrafficController(){
        roads  = new HashMap<>();
    }
    public static synchronized TrafficController getInstance(){
        if(instance == null){
            instance = new TrafficController();
        }
        return instance;
    }
    public void addRoad(Road road){
        roads.put(road.getId(), road);
    }
    public void removeRoad(String roadId){
        roads.remove(roadId);
    }
    /**
     * Starts one non-daemon thread per registered road that cycles its light
     * {@code RED -> YELLOW -> GREEN -> RED} forever, sleeping for each phase's duration.
     *
     * <p>NOTE: an {@link InterruptedException} is printed and the loop continues, so the
     * threads cannot be stopped by interruption. Each call starts another set of threads.
     */
    public void startTrafficControl(){
        for(Road road: roads.values()){
            TrafficLight trafficLight = road.getTrafficLight();
            new Thread(() -> {
                while (true){
                    try {
                        System.out.println("Road: "+road.getName()+" Signal: "+trafficLight.getCurrentSignal());
                        Thread.sleep(trafficLight.getRedDuration());
                        trafficLight.changeSignal(Signal.YELLOW);
                        System.out.println("Road: "+road.getName()+" Signal: "+trafficLight.getCurrentSignal());

                        Thread.sleep(trafficLight.getYellowDuration());
                        trafficLight.changeSignal(Signal.GREEN);
                        System.out.println("Road: "+road.getName()+" Signal: "+trafficLight.getCurrentSignal());
                        
                        Thread.sleep(trafficLight.getGreenDuration());
                        trafficLight.changeSignal(Signal.RED);
                    } catch (InterruptedException e){
                        e.printStackTrace();
                    }
                }
            }).start();
        }
    }
    /**
     * Forces the road's light to green for an emergency vehicle. Unknown IDs are ignored.
     *
     * <p>NOTE: the road's cycling thread is not paused, so it overwrites the forced green at
     * its next phase change.
     *
     * @param roadId the road that needs a green light
     */
    public void handleEmergency(String roadId) {
        Road road = roads.get(roadId);
        if (road != null) {
            TrafficLight trafficLight = road.getTrafficLight();
            trafficLight.changeSignal(Signal.GREEN);
            // Perform emergency handling logic
            // ...
        }
    }
}
