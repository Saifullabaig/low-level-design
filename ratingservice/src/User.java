/**
 * A survey participant.
 *
 * <p>Used as a map key in {@link RatingService}; {@code equals}/{@code hashCode} are not
 * overridden, so users are compared by identity.
 */
public class User {
    private final String username;
    private final String email;
    private final UserRole role;

    public User(String username, String email, UserRole role){
        this.username = username;
        this.email = email;
        this.role = role;
    }
}
