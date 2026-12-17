import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central service of the task management design: stores tasks, maintains a per-user index of
 * assigned tasks, and provides search, filtering and completion.
 *
 * <p>Pattern: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}).
 *
 * <p>Thread-safety: tasks are held in a {@link ConcurrentHashMap} keyed by task ID and each
 * user's list is a {@link CopyOnWriteArrayList} (cheap concurrent iteration, writes are
 * rare). Field updates to an individual task synchronize on that task.
 */
public class TaskManager {
    private static TaskManager instance;
    private final Map<String, Task> tasks;
    private final Map<String, List<Task>> userTasks;

    private TaskManager(){
        tasks = new ConcurrentHashMap<>();
        userTasks = new ConcurrentHashMap<>();
    }
    public static synchronized TaskManager getInstance(){
        if(instance == null){
            instance = new TaskManager();
        }
        return instance;
    }
    /**
     * Stores a task and adds it to its assignee's list. An existing task with the same ID is
     * replaced in the task map, but NOTE: it is not removed from its old assignee's list.
     *
     * @param task the task to add
     */
    public void createTask(Task task){
        tasks.put(task.getId(), task);
        assignTaskToUser(task.getAssignedUser(), task);
    }
    /**
     * Copies the fields of {@code updatedTask} onto the stored task with the same ID, and moves
     * the task between users' lists if the assignee differs. Unknown IDs are ignored.
     *
     * <p>NOTE: {@link Task}'s assigned user is {@code final}, so on reassignment the task moves
     * to the new user's list but {@code getAssignedUser()} on the stored task still returns the
     * previous user. Users are also compared with identity {@code equals}, so a different
     * {@code User} object with the same ID counts as a reassignment.
     *
     * @param updatedTask a task carrying the ID to update and the new field values
     */
    public void updateTask(Task updatedTask){
        Task existingTask = tasks.get(updatedTask.getId());
        if(existingTask != null){
            synchronized (existingTask) {
                existingTask.setTitle(updatedTask.getTitle());
                existingTask.setDescription(updatedTask.getDescription());
                existingTask.setDueDate(updatedTask.getDueDate());
                existingTask.setPriority(updatedTask.getPriority());
                existingTask.setStatus(updatedTask.getStatus());
                User previousUser = existingTask.getAssignedUser();
                User newUser = updatedTask.getAssignedUser();
                if (!previousUser.equals(newUser)) {
                    unassignTaskFromUser(previousUser, existingTask);
                    assignTaskToUser(newUser, existingTask);
                }
            }
        }
    }
    /**
     * Removes a task and drops it from its assignee's list. Unknown IDs are ignored.
     *
     * @param taskId the task to delete
     */
    public void deleteTask(String taskId){
        Task task = tasks.remove(taskId);
        if(task!=null){
            unassignTaskFromUser(task.getAssignedUser(), task);
        }
    }
    /**
     * Finds tasks whose title or description contains {@code keyword} (case-sensitive).
     *
     * @param keyword the substring to look for
     * @return matching tasks, in no particular order
     */
    public List<Task> searchTasks(String keyword){
        List<Task> matchingTasks = new ArrayList<>();
        for(Task task: tasks.values()){
            if(task.getTitle().contains(keyword) || task.getDescription().contains(keyword)){
                matchingTasks.add(task);
            }
        }
        return matchingTasks;
    }
    /**
     * Returns tasks that match all criteria: exact status, due date within
     * {@code [startDate, endDate]} (inclusive) and exact priority.
     *
     * @param status required status
     * @param startDate earliest due date, inclusive
     * @param endDate latest due date, inclusive
     * @param priority required priority
     * @return matching tasks, in no particular order
     */
    public List<Task> filterTasks(TaskStatus status, Date startDate, Date endDate, int priority) {
        List<Task> filteredTasks = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getStatus() == status &&
                    task.getDueDate().compareTo(startDate) >= 0 &&
                    task.getDueDate().compareTo(endDate) <= 0 &&
                    task.getPriority() == priority) {
                filteredTasks.add(task);
            }
        }
        return filteredTasks;
    }

    /**
     * Sets a task's status to {@code COMPLETED}. Unknown IDs are ignored.
     *
     * @param taskId the task to complete
     */
    public void markTaskAsCompleted(String taskId) {
        Task task = tasks.get(taskId);
        if (task != null) {
            synchronized (task) {
                task.setStatus(TaskStatus.COMPLETED);
            }
        }
    }

    /**
     * Returns a snapshot of every task currently assigned to the user (any status).
     *
     * @param user the user, matched by ID
     * @return a copy of the user's task list; empty if they have none
     */
    public List<Task> getTaskHistory(User user) {
        return new ArrayList<>(userTasks.getOrDefault(user.getId(), new ArrayList<>()));
    }
    private void assignTaskToUser(User user, Task task){
        userTasks.computeIfAbsent(user.getId(), k-> new CopyOnWriteArrayList<>()).add(task);
    }
    private void unassignTaskFromUser(User user, Task task){
        List<Task> tasks = userTasks.get(user.getId());
        if(tasks!=null){
            tasks.remove(task);
        }
    }
}
