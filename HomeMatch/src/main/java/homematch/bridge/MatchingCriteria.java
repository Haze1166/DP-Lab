package homematch.bridge;

import homematch.model.Preference;
import homematch.model.Property;

public abstract class MatchingCriteria {
    protected MatchingAlgorithm algorithm;

    public MatchingCriteria(MatchingAlgorithm algorithm) {
        this.algorithm = algorithm;
    }

    public abstract void evaluateAndPrint(Property property, Preference preference);
}