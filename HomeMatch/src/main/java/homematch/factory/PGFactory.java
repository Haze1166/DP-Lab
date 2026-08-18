package homematch.factory;
import homematch.model.Property;

public class PGFactory implements AccommodationFactory {
    @Override
    public Property createAccommodation(String title, double price, int bedrooms) {
        return new Property(title, "PG / Co-living", price, bedrooms);
    }
}