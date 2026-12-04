package model;

/**
 * Capability of an object that has a purchase price and therefore counts toward the room budget.
 */
public interface Priceable {

    /**
     * Returns the purchase price.
     *
     * @return the price, never negative
     */
    double getPrice();
}
