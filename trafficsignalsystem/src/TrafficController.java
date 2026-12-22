import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates every {@link Road}'s {@link TrafficLight}: starts and stops the timing cycle and
 * handles emergency overrides.
 *
 * <p>Pattern: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}).
 *
 * <p>Concurrency: {@link #startTrafficControl()} starts one thread per road, so lights cycle
 * independently. Lights are not coordinated with each other (two crossing roads can both be
 * green). Only roads added before starting control get a thread.
 */
public class TrafficController {
    private static TrafficController instance;
    private final Map<String, Road> roads;
    /** Threads started by {@link #startTrafficControl()}; empty while control is stopped. */
    private final List<Thread> signalThreads;

    private TrafficController(){
        roads  = new ConcurrentHashMap<>();
        signalThreads = new ArrayList<>();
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
     * Starts one thread per registered road that cycles its light
     * {@code RED -> YELLOW -> GREEN -> RED} until it is interrupted, normally by
     * {@link #stopTrafficControl()}. Does nothing if control is already started.
     */
    public synchronized void startTrafficControl(){
        if(!signalThreads.isEmpty()){
            return;
        }
        for(Road road: roads.values()){
            Thread thread = new Thread(() -> cycleSignals(road), "signal-" + road.getId());
            signalThreads.add(thread);
            thread.start();
        }
    }
    /**
     * Interrupts every signal thread and waits for it to end. Lights keep their last signal.
     *
     * @throws InterruptedException if the calling thread is interrupted while waiting
     */
    public synchronized void stopTrafficControl() throws InterruptedException {
        for(Thread thread: signalThreads){
            thread.interrupt();
        }
        for(Thread thread: signalThreads){
            thread.join();
        }
        signalThreads.clear();
    }
    /** Body of a signal thread. After an emergency the cycle starts over at red. */
    private void cycleSignals(Road road){
        TrafficLight light = road.getTrafficLight();
        try {
            while (true){
                light.awaitEmergencyEnd();
                // && stops at the first phase that an emergency cuts short
                boolean completed = showPhase(road, Signal.RED, light.getRedDuration())
                        && showPhase(road, Signal.YELLOW, light.getYellowDuration())
                        && showPhase(road, Signal.GREEN, light.getGreenDuration());
                if(!completed){
                    System.out.println("Road: "+road.getName()+" cycle paused for an emergency");
                }
            }
        } catch (InterruptedException e){
            // Asked to stop: let the thread end.
        }
    }
    private boolean showPhase(Road road, Signal signal, int durationMillis) throws InterruptedException {
        System.out.println("Road: "+road.getName()+" Signal: "+signal);
        return road.getTrafficLight().showFor(signal, durationMillis);
    }
    /**
     * Forces the road's light to green for an emergency vehicle and holds it there for
     * {@code durationMillis}, after which the running cycle starts over at red. Without a
     * running cycle the light stays green. Unknown IDs are ignored.
     *
     * @param roadId the road that needs a green light
     * @param durationMillis how long to hold the green light
     */
    public void handleEmergency(String roadId, int durationMillis) {
        Road road = roads.get(roadId);
        if (road != null) {
            System.out.println("Emergency on "+road.getName()+": green for "+durationMillis+" ms");
            road.getTrafficLight().showEmergencyGreen(durationMillis);
        }
    }
}
