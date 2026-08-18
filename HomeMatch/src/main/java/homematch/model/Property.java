package homematch.model;

public class Property {
    private String title;
    private String type;
    private double price;
    private int bedrooms;

    public Property(String title, String type, double price, int bedrooms) {
        this.title = title;
        this.type = type;
        this.price = price;
        this.bedrooms = bedrooms;
    }

    public String getTitle() { return title; }
    public String getType() { return type; }
    public double getPrice() { return price; }
    public int getBedrooms() { return bedrooms; }

    @Override
    public String toString() {
        return title + " (" + type + ") - $" + price + " - " + bedrooms + "BHK";
    }
}