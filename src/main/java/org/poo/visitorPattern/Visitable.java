package org.poo.visitorPattern;

public interface Visitable {
    /**
     * method to accept a visit from the visitor
     * @param visitor that visits
     */
    void accept(Visitor visitor);

    /**
     * method to accept a visit from the visitor
     * with a given amount of money
     * @param visitor that visits
     * @param amount the visitor will use when visiting
     */
    void accept(Visitor visitor, double amount);
}
