package homematch.model;

public class Preference {
    private double maxBudget;
    private int requiredBedrooms;

    public Preference(double maxBudget, int requiredBedrooms) {
        this.maxBudget = maxBudget;
        this.requiredBedrooms = requiredBedrooms;
    }

    public double getMaxBudget() { return maxBudget; }
    public int getRequiredBedrooms() { return requiredBedrooms; }
}