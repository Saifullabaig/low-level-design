/**
 * A traffic light: its current {@link Signal} and the configurable duration (milliseconds)
 * of each phase. The light only stores state; {@link TrafficController} drives the timing.
 *
 * <p>Observer hook: {@link #changeSignal} calls {@code notifyObservers()}, which is an empty
 * placeholder. No observer interface or registration exists yet.
 *
 * <p>Thread-safety: {@link #changeSignal} is {@code synchronized}, but
 * {@link #getCurrentSignal()} and the duration accessors are not and the fields are not
 * {@code volatile}, so readers on other threads are not guaranteed to see the latest value.
 */
public class TrafficLight {
    private final String id;
    private Signal currentSignal;
    private int redDuration;
    private int yellowDuration;
    private int greenDuration;

    public TrafficLight(String id, int redDuration, int yellowDuration, int greenDuration){
        this.id = id;
        this.redDuration = redDuration;
        this.yellowDuration = yellowDuration;
        this.greenDuration = greenDuration;
        this.currentSignal = Signal.RED;
    }
    /**
     * Sets the signal and notifies observers (currently a no-op). Any signal may follow any
     * other; no transition order is enforced.
     *
     * @param newSignal the signal to show
     */
    public synchronized void changeSignal(Signal newSignal){
        currentSignal = newSignal;
        notifyObservers();
    }
    public Signal getCurrentSignal(){
        return currentSignal;
    }
    public int getRedDuration(){
        return redDuration;
    }
    public void setRedDuration(int redDuration){
        this.redDuration = redDuration;
    }
    public int getYellowDuration() {
        return yellowDuration;
    }

    public void setYellowDuration(int yellowDuration) {
        this.yellowDuration = yellowDuration;
    }

    public int getGreenDuration() {
        return greenDuration;
    }

    public void setGreenDuration(int greenDuration) {
        this.greenDuration = greenDuration;
    }
    /** Observer-pattern placeholder: intentionally empty until observers are modelled. */
    private void notifyObservers(){
        // Notify observers (e.g., roads) about the signal change
        // ...
    }
}
