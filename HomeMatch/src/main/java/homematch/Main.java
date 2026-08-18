package homematch;

import homematch.bridge.*;
import homematch.database.DatabaseManager;
import homematch.factory.*;
import homematch.model.*;
import homematch.observer.*;
import homematch.proxy.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("🏠 Welcome to HomeMatch - Smart Accommodation Finder\n");

        // 1. SINGLETON DEMO
        System.out.println(">> Initializing Database (Singleton)...");
        DatabaseManager db = DatabaseManager.getInstance();
        System.out.println("Database Initialized successfully.\n");

        // 2. SETUP OBSERVER PATTERN
        PropertySubject notificationSystem = new PropertySubject();
        User tenantBob = new User(1, "Bob", Role.TENANT);
        Observer bobNotifier = new UserNotifier(tenantBob);
        notificationSystem.addObserver(bobNotifier);

        // 3. SETUP USERS (Authorization roles)
        User ownerAlice = new User(2, "Alice", Role.OWNER);

        // 4. PROXY & AUTHORIZATION DEMO
        System.out.println(">> Testing Authorization & Proxy...");
        PropertyServiceImpl realService = new PropertyServiceImpl(notificationSystem);
        
        PropertyService proxyForBob = new PropertyServiceProxy(realService, tenantBob);
        PropertyService proxyForAlice = new PropertyServiceProxy(realService, ownerAlice);

        // 5. ABSTRACT FACTORY DEMO
        System.out.println("\n>> Generating properties using Abstract Factory...");
        AccommodationFactory aptFactory = new ApartmentFactory();
        AccommodationFactory pgFactory = new PGFactory();

        Property p1 = aptFactory.createAccommodation("Sunrise Apartments", 25000, 2);
        Property p2 = pgFactory.createAccommodation("Cozy Student PG", 8000, 1);
        Property p3 = aptFactory.createAccommodation("Luxury Villa", 85000, 4);

        // Attempt to add properties (Bob will fail, Alice will succeed)
        System.out.println("\nTenant Bob tries to add a property:");
        proxyForBob.addProperty(p2); // Should say ACCESS DENIED

        System.out.println("\nOwner Alice tries to add properties:");
        proxyForAlice.addProperty(p1); // Should succeed & Trigger Observer!
        proxyForAlice.addProperty(p3);

        proxyForBob.viewProperties(); // Both can view properties

        // 6. BRIDGE PATTERN DEMO
        System.out.println("\n>> Testing Matching System (Bridge Pattern)...");
        Preference bobsPreference = new Preference(30000, 2); // Max budget 30k, 2 BHK
        
        MatchingAlgorithm budgetAlgo = new BudgetAlgorithm();
        MatchingCriteria strictMatch = new StrictCriteria(budgetAlgo);

        System.out.println("Bob's Preferences: Max Budget $" + bobsPreference.getMaxBudget() + ", " + bobsPreference.getRequiredBedrooms() + " BHK min.");
        strictMatch.evaluateAndPrint(p1, bobsPreference);
        strictMatch.evaluateAndPrint(p3, bobsPreference);
    }
}