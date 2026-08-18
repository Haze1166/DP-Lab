package homematch.proxy;

import homematch.model.Property;
import homematch.model.Role;
import homematch.model.User;

public class PropertyServiceProxy implements PropertyService {
    private PropertyServiceImpl realService;
    private User currentUser;

    public PropertyServiceProxy(PropertyServiceImpl realService, User currentUser) {
        this.realService = realService;
        this.currentUser = currentUser;
    }

    @Override
    public void addProperty(Property property) {
        // AUTHORIZATION PATTERN
        if (currentUser.getRole() == Role.TENANT) {
            System.err.println("❌ ACCESS DENIED: Tenants cannot add properties.");
            return;
        }
        System.out.println("🔐 Authorization passed for user: " + currentUser.getName());
        realService.addProperty(property);
    }

    @Override
    public void viewProperties() {
        // Everyone can view properties
        realService.viewProperties();
    }
}