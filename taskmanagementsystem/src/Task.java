import java.util.Date;

/**
 * A unit of work with title, description, due date, priority and {@link TaskStatus}, assigned
 * to exactly one {@link User}.
 *
 * <p>Mutable fields have plain setters; {@link TaskManager} synchronizes on the task instance
 * when it updates one, so callers changing a stored task concurrently should do the same.
 * The assigned user can only be changed through {@link TaskManager#updateTask}.
 */
public class Task {
    private final String id;
    private String title;
    private String description;
    private Date dueDate;
    private int priority;
    private TaskStatus status;
    private User assignedUser;

    public Task(String id, String title, String description, Date dueDate, int priority, User assignedUser){
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = TaskStatus.PENDING;
        this.assignedUser = assignedUser;
    }
    // Getters and setters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public User getAssignedUser() {
        return assignedUser;
    }

    /** Only for {@link TaskManager}, which has to keep its per-user lists in step. */
    void setAssignedUser(User assignedUser) {
        this.assignedUser = assignedUser;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
