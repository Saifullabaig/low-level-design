/**
 * A user tasks are assigned to. {@link TaskManager} indexes a user's tasks by {@link #getId()}.
 *
 * <p>{@code equals} is not overridden, so two {@code User} objects with the same ID are
 * different when compared directly; {@link TaskManager} compares IDs instead.
 */
public class User {
    private final String id;
    private final String name;
    private final String email;

    public User(String id, String name, String email){
        this.id = id;
        this.name = name;
        this.email = email;
    }
    public String getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public String getEmail(){
        return email;
    }
}
