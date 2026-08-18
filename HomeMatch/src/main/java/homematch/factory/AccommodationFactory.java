package homematch.factory;

import homematch.model.Property;

public interface AccommodationFactory {
    Property createAccommodation(String title, double price, int bedrooms);
}