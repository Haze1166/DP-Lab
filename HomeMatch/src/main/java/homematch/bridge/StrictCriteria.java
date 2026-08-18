package homematch.bridge;

import homematch.model.Preference;
import homematch.model.Property;

public class StrictCriteria extends MatchingCriteria {

    public StrictCriteria(MatchingAlgorithm algorithm) {
        super(algorithm);
    }

    @Override
    public void evaluateAndPrint(Property property, Preference preference) {
        System.out.print("Evaluating '" + property.getTitle() + "' -> ");
        
        if (property.getBedrooms() < preference.getRequiredBedrooms()) {
            System.out.println("Match Score: 0.0% (Failed bedroom requirement)");
            return;
        }

        double score = algorithm.calculateScore(property, preference);
        System.out.println("Match Score: " + score + "%");
    }
}