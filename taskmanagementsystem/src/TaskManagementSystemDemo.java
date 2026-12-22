import java.util.Date;
import java.util.List;

/**
 * Demo scenario for the task manager: creates three tasks for two users, updates, searches
 * and filters them, completes one, prints a user's history, reassigns a task and deletes one.
 */
public class TaskManagementSystemDemo {
    public static void run() {
        TaskManager taskManager = TaskManager.getInstance();

        // Create users
        User user1 = new User("1", "John Doe", "john@example.com");
        User user2 = new User("2", "Jane Smith", "jane@example.com");

        // Create tasks
        Task task1 = new Task("1", "Task 1", "Description 1", new Date(), 1, user1);
        Task task2 = new Task("2", "Task 2", "Description 2", new Date(), 2, user2);
        Task task3 = new Task("3", "Task 3", "Description 3", new Date(), 1, user1);

        // Add tasks to the task manager
        taskManager.createTask(task1);
        taskManager.createTask(task2);
        taskManager.createTask(task3);

        // Update a task
        task2.setDescription("Updated description");
        taskManager.updateTask(task2);

        // Search tasks
        List<Task> searchResults = taskManager.searchTasks("Task");
        System.out.println("Search Results:");
        for (Task task : searchResults) {
            System.out.println(task.getTitle());
        }

        // Filter tasks
        List<Task> filteredTasks = taskManager.filterTasks(TaskStatus.PENDING, new Date(0), new Date(), 1);
        System.out.println("Filtered Tasks:");
        for (Task task : filteredTasks) {
            System.out.println(task.getTitle());
        }

        // Mark a task as completed
        taskManager.markTaskAsCompleted("1");

        // Get task history for a user
        List<Task> taskHistory = taskManager.getTaskHistory(user1);
        System.out.println("Task History for " + user1.getName() + ":");
        for (Task task : taskHistory) {
            System.out.println(task.getTitle());
            System.out.println(task.getStatus());
        }

        // Reassign a task to the other user
        taskManager.updateTask(new Task("3", "Task 3", "Description 3", task3.getDueDate(), 1, user2));
        System.out.println(task3.getTitle() + " is now assigned to " + task3.getAssignedUser().getName());
        System.out.println("Tasks for " + user1.getName() + ": " + taskManager.getTaskHistory(user1).size()
                + ", for " + user2.getName() + ": " + taskManager.getTaskHistory(user2).size());

        // Delete a task
        taskManager.deleteTask("3");
    }
}