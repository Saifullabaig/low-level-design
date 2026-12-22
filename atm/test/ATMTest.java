import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ATMTest {
    private static final int RACE_ROUNDS = 200;

    private BankingService bankingService;

    @BeforeEach
    void setUp() {
        bankingService = new BankingService();
        bankingService.createAccount("A", 500.0);
        bankingService.createAccount("B", 5000.0);
    }

    private ATM atmWithCash(int cash) {
        return new ATM(bankingService, new CashDispenser(cash));
    }

    @Test
    void withdrawalDebitsTheAccount() {
        ATM atm = atmWithCash(1000);
        atm.withdrawCash("A", 200.0);
        assertEquals(300.0, atm.checkBalance("A"));
    }

    @Test
    void depositCreditsTheAccount() {
        ATM atm = atmWithCash(1000);
        atm.depositCash("A", 25.5);
        assertEquals(525.5, atm.checkBalance("A"));
    }

    @Test
    void wholeBalanceCanBeWithdrawn() {
        ATM atm = atmWithCash(1000);
        atm.withdrawCash("A", 500.0);
        assertEquals(0.0, atm.checkBalance("A"));
    }

    @Test
    void withdrawalOverTheBalanceIsRejectedAndKeepsTheCash() {
        ATM atm = atmWithCash(1000);
        assertThrows(IllegalArgumentException.class, () -> atm.withdrawCash("A", 501.0));
        assertEquals(500.0, atm.checkBalance("A"));

        // All 1000 must still be in the machine.
        atm.withdrawCash("B", 1000.0);
        assertEquals(4000.0, atm.checkBalance("B"));
    }

    @Test
    void cashShortageLeavesTheBalanceIntact() {
        ATM atm = atmWithCash(100);
        assertThrows(IllegalArgumentException.class, () -> atm.withdrawCash("A", 200.0));
        assertEquals(500.0, atm.checkBalance("A"));
    }

    @Test
    void amountsTheMachineCannotDispenseAreRejected() {
        ATM atm = atmWithCash(1000);
        for (double amount : new double[]{50.75, 0.0, -100.0, Double.NaN}) {
            assertThrows(IllegalArgumentException.class, () -> atm.withdrawCash("A", amount), "amount " + amount);
        }
        assertEquals(500.0, atm.checkBalance("A"));
    }

    @Test
    void nonPositiveDepositsAreRejected() {
        ATM atm = atmWithCash(1000);
        assertThrows(IllegalArgumentException.class, () -> atm.depositCash("A", -100.0));
        assertThrows(IllegalArgumentException.class, () -> atm.depositCash("A", 0.0));
        assertEquals(500.0, atm.checkBalance("A"));
    }

    @Test
    @Timeout(20)
    void twoCustomersRacingForTheLastCash() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < RACE_ROUNDS; i++) {
                bankingService.createAccount("A", 100.0);
                bankingService.createAccount("B", 100.0);
                assertEquals(1, raceWithdrawals(pool, atmWithCash(100), "A", "B"));
                double total = bankingService.getAccount("A").getBalance() + bankingService.getAccount("B").getBalance();
                assertEquals(100.0, total, "only the customer who got cash may be debited");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @Timeout(20)
    void twoWithdrawalsRacingForTheLastOfOneBalance() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < RACE_ROUNDS; i++) {
                bankingService.createAccount("A", 100.0);
                assertEquals(1, raceWithdrawals(pool, atmWithCash(1000), "A", "A"));
                assertEquals(0.0, bankingService.getAccount("A").getBalance());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /** Withdraws 100 from both accounts at the same moment and returns how many succeeded. */
    private int raceWithdrawals(ExecutorService pool, ATM atm, String first, String second) throws Exception {
        CyclicBarrier start = new CyclicBarrier(2);
        Future<Boolean> a = pool.submit(() -> withdraw100(atm, first, start));
        Future<Boolean> b = pool.submit(() -> withdraw100(atm, second, start));
        return (a.get() ? 1 : 0) + (b.get() ? 1 : 0);
    }

    private boolean withdraw100(ATM atm, String account, CyclicBarrier start) throws Exception {
        start.await();
        try {
            atm.withdrawCash(account, 100.0);
            return true;
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Insufficient"), e.getMessage());
            return false;
        }
    }
}
