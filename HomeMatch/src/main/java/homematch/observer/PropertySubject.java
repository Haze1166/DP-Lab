package homematch.observer;

import homematch.model.Property;
import java.util.ArrayList;
import java.util.List;

public class PropertySubject {
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    public void notifyObservers(Property property) {
        for (Observer observer : observers) {
            observer.update(property);
        }
    }
}