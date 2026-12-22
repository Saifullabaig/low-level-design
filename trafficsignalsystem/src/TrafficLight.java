import java.util.concurrent.TimeUnit;

/**
 * A traffic light: its current {@link Signal} and the configurable duration (milliseconds)
 * of each phase. {@link TrafficController} decides the order of the phases; the light holds
 * each one for its duration and lets an emergency cut in.
 *
 * <p>Observer hook: {@link #changeSignal} calls {@code notifyObservers()}, which is an empty
 * placeholder. No observer interface or registration exists yet.
 *
 * <p>Thread-safety: every method that touches mutable state is {@code synchronized} on the
 * light. The thread cycling the light waits on the same monitor, so
 * {@link #showEmergencyGreen} can wake it in the middle of a phase.
 */
public class TrafficLight {
    private final String id;
    private Signal currentSignal;
    private int redDuration;
    private int yellowDuration;
    private int greenDuration;
    /** Set by an emergency and cleared by the cycling thread once the emergency is over. */
    private boolean emergency;
    /** {@link System#nanoTime()} at which the emergency ends; only meaningful during one. */
    private long emergencyEnd;

    public TrafficLight(String id, int redDuration, int yellowDuration, int greenDuration){
        this.id = id;
        this.redDuration = redDuration;
        this.yellowDuration = yellowDuration;
        this.greenDuration = greenDuration;
        this.currentSignal = Signal.RED;
    }
    /**
     * Shows {@code signal} and blocks for {@code durationMillis}, unless an emergency is in
     * progress or starts meanwhile.
     *
     * @param signal the signal to show
     * @param durationMillis how long to hold it
     * @return {@code true} if the phase ran its full length, {@code false} if an emergency
     *         took over
     * @throws InterruptedException if the calling thread is interrupted while waiting
     */
    synchronized boolean showFor(Signal signal, int durationMillis) throws InterruptedException {
        if(emergency){
            return false;
        }
        changeSignal(signal);
        long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(durationMillis);
        long remaining;
        while(!emergency && (remaining = millisUntil(end)) > 0){
            wait(remaining);
        }
        return !emergency;
    }
    /**
     * Turns the light green for at least {@code durationMillis}, interrupting the current
     * phase. A second emergency can extend the first but never shortens it.
     *
     * @param durationMillis how long the light has to stay green
     */
    synchronized void showEmergencyGreen(int durationMillis){
        long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(durationMillis);
        if(!emergency || end - emergencyEnd > 0){
            emergencyEnd = end;
        }
        emergency = true;
        changeSignal(Signal.GREEN);
        notifyAll();
    }
    /**
     * Blocks until the current emergency, if any, is over.
     *
     * @throws InterruptedException if the calling thread is interrupted while waiting
     */
    synchronized void awaitEmergencyEnd() throws InterruptedException {
        long remaining;
        while(emergency && (remaining = millisUntil(emergencyEnd)) > 0){
            wait(remaining);
        }
        emergency = false;
    }
    /** Milliseconds until {@code end}, rounded up, or 0 if it has passed. */
    private static long millisUntil(long end){
        long nanos = end - System.nanoTime();
        return nanos <= 0 ? 0 : (nanos + 999_999) / 1_000_000;
    }
    /** Sets the signal and notifies observers (currently a no-op). Called with the lock held. */
    private void changeSignal(Signal newSignal){
        currentSignal = newSignal;
        notifyObservers();
    }
    public synchronized Signal getCurrentSignal(){
        return currentSignal;
    }
    public synchronized int getRedDuration(){
        return redDuration;
    }
    public synchronized void setRedDuration(int redDuration){
        this.redDuration = redDuration;
    }
    public synchronized int getYellowDuration() {
        return yellowDuration;
    }

    public synchronized void setYellowDuration(int yellowDuration) {
        this.yellowDuration = yellowDuration;
    }

    public synchronized int getGreenDuration() {
        return greenDuration;
    }

    public synchronized void setGreenDuration(int greenDuration) {
        this.greenDuration = greenDuration;
    }
    /** Observer-pattern placeholder: intentionally empty until observers are modelled. */
    private void notifyObservers(){
        // Notify observers (e.g., roads) about the signal change
        // ...
    }
}
