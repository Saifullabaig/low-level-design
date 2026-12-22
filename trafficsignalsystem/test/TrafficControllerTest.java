import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(20)
class TrafficControllerTest {
    private static final int LONG_PHASE = 60_000;

    private final TrafficController controller = TrafficController.getInstance();

    @AfterEach
    void stopSignals() throws InterruptedException {
        controller.stopTrafficControl();
        controller.removeRoad("R1");
    }

    private TrafficLight addRoad(int red, int yellow, int green) {
        TrafficLight light = new TrafficLight("TL1", red, yellow, green);
        Road road = new Road("R1", "Main Street");
        road.setTrafficLight(light);
        controller.addRoad(road);
        return light;
    }

    private static void awaitSignal(TrafficLight light, Signal expected) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (light.getCurrentSignal() != expected && System.nanoTime() < deadline) {
            Thread.sleep(1);
        }
        assertEquals(expected, light.getCurrentSignal());
    }

    private static List<Thread> signalThreads() {
        List<Thread> threads = new ArrayList<>();
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (thread.getName().equals("signal-R1")) {
                threads.add(thread);
            }
        }
        return threads;
    }

    @Test
    void lightCyclesThroughEverySignal() throws InterruptedException {
        TrafficLight light = addRoad(30, 30, 30);
        controller.startTrafficControl();
        Set<Signal> seen = EnumSet.noneOf(Signal.class);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (seen.size() < Signal.values().length && System.nanoTime() < deadline) {
            seen.add(light.getCurrentSignal());
            Thread.sleep(1);
        }
        assertEquals(EnumSet.allOf(Signal.class), seen);
    }

    @Test
    void emergencyGreenHoldsForItsDurationThenTheCycleRestartsAtRed() throws InterruptedException {
        // Phases far shorter than the emergency, so an unprotected cycle would overwrite it.
        TrafficLight light = addRoad(5, 5, 5);
        controller.startTrafficControl();

        long start = System.nanoTime();
        controller.handleEmergency("R1", 150);
        while (true) {
            Signal signal = light.getCurrentSignal();
            if (System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(150)) {
                break;
            }
            assertEquals(Signal.GREEN, signal);
        }
        awaitSignal(light, Signal.RED);
    }

    @Test
    void emergencyCutsALongRedShortAndEndsOnTime() throws InterruptedException {
        TrafficLight light = addRoad(LONG_PHASE, LONG_PHASE, LONG_PHASE);
        controller.startTrafficControl();
        assertEquals(Signal.RED, light.getCurrentSignal());

        controller.handleEmergency("R1", 150);
        assertEquals(Signal.GREEN, light.getCurrentSignal());
        awaitSignal(light, Signal.RED);
    }

    @Test
    void emergencyOnAnUnknownRoadIsIgnored() {
        TrafficLight light = addRoad(LONG_PHASE, LONG_PHASE, LONG_PHASE);
        controller.handleEmergency("nope", 50);
        assertEquals(Signal.RED, light.getCurrentSignal());
    }

    @Test
    void interruptEndsASignalThread() throws InterruptedException {
        addRoad(LONG_PHASE, LONG_PHASE, LONG_PHASE);
        controller.startTrafficControl();
        Thread thread = signalThreads().get(0);

        thread.interrupt();
        thread.join(5000);
        assertFalse(thread.isAlive());
    }

    @Test
    void stopEndsEveryThreadAndControlCanBeStartedAgain() throws InterruptedException {
        addRoad(LONG_PHASE, LONG_PHASE, LONG_PHASE);
        controller.startTrafficControl();
        controller.startTrafficControl();
        assertEquals(1, signalThreads().size(), "a second start must not add threads");

        controller.stopTrafficControl();
        assertTrue(signalThreads().isEmpty());

        controller.startTrafficControl();
        assertEquals(1, signalThreads().size());
    }
}
