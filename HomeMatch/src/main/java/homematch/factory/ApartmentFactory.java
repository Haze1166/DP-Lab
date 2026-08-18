package homematch.factory;
import homematch.model.Property;

public class ApartmentFactory implements AccommodationFactory {
    @Override
    public Property createAccommodation(String title, double price, int bedrooms) {
        return new Property(title, "Apartment", price, bedrooms);
    }
}