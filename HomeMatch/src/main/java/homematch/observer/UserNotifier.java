package homematch.observer;
import homematch.model.Property;
import homematch.model.User;

public class UserNotifier implements Observer {
    private User user;

    public UserNotifier(User user) {
        this.user = user;
    }

    @Override
    public void update(Property property) {
        System.out.println("🔔 Notification for " + user.getName() + ": New property matching your criteria added! -> " + property.getTitle());
    }
}