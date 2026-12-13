package bousla.model.observer;

/** OBSERVER pattern - Subject interface. */
public interface EventSubject {

    void registerObserver(EventObserver o);

    void removeObserver(EventObserver o);

    void notifyObservers();
}
