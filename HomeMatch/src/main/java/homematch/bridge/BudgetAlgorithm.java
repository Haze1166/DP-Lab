package homematch.bridge;

import homematch.model.Preference;
import homematch.model.Property;

public class BudgetAlgorithm implements MatchingAlgorithm {
    @Override
    public double calculateScore(Property property, Preference preference) {
        if (property.getPrice() <= preference.getMaxBudget()) {
            return 100.0; // Perfect budget match
        }
        // Deduct score based on how much it exceeds budget
        double overage = property.getPrice() - preference.getMaxBudget();
        return Math.max(0, 100 - (overage / 100)); 
    }
}