import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskManagerTest {
    private final TaskManager manager = TaskManager.getInstance();
    private final User alice = new User("alice", "Alice", "alice@example.com");
    private final User bob = new User("bob", "Bob", "bob@example.com");
    private Task task;

    @BeforeEach
    void createTask() {
        task = taskFor(alice, "Write report");
        manager.createTask(task);
    }

    /** The manager is a singleton, so leave it empty for the next test. */
    @AfterEach
    void deleteTask() {
        manager.deleteTask("T1");
    }

    private static Task taskFor(User user, String title) {
        return new Task("T1", title, "Quarterly numbers", new Date(1000), 1, user);
    }

    @Test
    void createdTaskIsSearchableAndListedForItsUser() {
        assertEquals(List.of(task), manager.searchTasks("report"));
        assertEquals(List.of(task), manager.searchTasks("Quarterly"));
        assertTrue(manager.searchTasks("holiday").isEmpty());
        assertEquals(List.of(task), manager.getTaskHistory(alice));
    }

    @Test
    void filterMatchesEveryCriterion() {
        assertEquals(List.of(task), manager.filterTasks(TaskStatus.PENDING, new Date(1000), new Date(1000), 1));
        assertTrue(manager.filterTasks(TaskStatus.PENDING, new Date(1001), new Date(2000), 1).isEmpty());
        assertTrue(manager.filterTasks(TaskStatus.PENDING, new Date(0), new Date(2000), 2).isEmpty());
        manager.markTaskAsCompleted("T1");
        assertTrue(manager.filterTasks(TaskStatus.PENDING, new Date(0), new Date(2000), 1).isEmpty());
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void reassigningMovesTheTaskAndUpdatesItsAssignee() {
        manager.updateTask(taskFor(bob, "Write report"));

        assertSame(bob, task.getAssignedUser());
        assertTrue(manager.getTaskHistory(alice).isEmpty());
        assertEquals(List.of(task), manager.getTaskHistory(bob));
    }

    @Test
    void reassigningTwiceLeavesNothingBehind() {
        manager.updateTask(taskFor(bob, "Write report"));
        manager.updateTask(taskFor(alice, "Write report"));

        assertEquals(List.of(task), manager.getTaskHistory(alice));
        assertTrue(manager.getTaskHistory(bob).isEmpty());
    }

    @Test
    void deletingAReassignedTaskRemovesItFromTheNewUser() {
        manager.updateTask(taskFor(bob, "Write report"));
        manager.deleteTask("T1");
        assertTrue(manager.getTaskHistory(bob).isEmpty());
        assertTrue(manager.searchTasks("report").isEmpty());
    }

    @Test
    void replacingATaskRemovesTheOldOneFromItsUser() {
        Task replacement = taskFor(bob, "Write summary");
        manager.createTask(replacement);
        assertTrue(manager.getTaskHistory(alice).isEmpty());
        assertEquals(List.of(replacement), manager.getTaskHistory(bob));
    }
}
