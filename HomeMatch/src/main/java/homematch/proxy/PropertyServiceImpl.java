package homematch.proxy;

import homematch.database.DatabaseManager;
import homematch.model.Property;
import homematch.observer.PropertySubject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class PropertyServiceImpl implements PropertyService {
    private PropertySubject subject;

    public PropertyServiceImpl(PropertySubject subject) {
        this.subject = subject;
    }

    @Override
    public void addProperty(Property property) {
        String sql = "INSERT INTO properties(title, type, price, bedrooms) VALUES(?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, property.getTitle());
            pstmt.setString(2, property.getType());
            pstmt.setDouble(3, property.getPrice());
            pstmt.setInt(4, property.getBedrooms());
            pstmt.executeUpdate();
            
            System.out.println("✅ [Database] Property saved: " + property.getTitle());
            
            // Trigger Observer Notification
            subject.notifyObservers(property);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void viewProperties() {
        System.out.println("\n--- Available Properties ---");
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM properties");
            while (rs.next()) {
                System.out.println("- " + rs.getString("title") + " | " + rs.getString("type") + " | $" + rs.getDouble("price"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}