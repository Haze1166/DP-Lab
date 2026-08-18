package homematch.bridge;
import homematch.model.Property;
import homematch.model.Preference;

public interface MatchingAlgorithm {
    double calculateScore(Property property, Preference preference);
}