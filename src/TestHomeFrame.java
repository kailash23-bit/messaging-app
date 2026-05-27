import ui.HomeFrame;
import model.User;

public class TestHomeFrame {
    public static void main(String[] args) {
        // Create a dummy user for testing
        User testUser = new User(1, "TestUser", "test@example.com", "password123");

        // Display the HomeFrame
        new HomeFrame(testUser);
    }
}
