
package com.library.model;

public class FineSummary {

    private int totalTransactions;
    private int issuedBooks;
    private int returnedBooks;
    private double pendingFine;
    private double collectedFine;

    public FineSummary(int totalTransactions, int issuedBooks,
            int returnedBooks, double pendingFine,
            double collectedFine) {

        this.totalTransactions = totalTransactions;
        this.issuedBooks = issuedBooks;
        this.returnedBooks = returnedBooks;
        this.pendingFine = pendingFine;
        this.collectedFine = collectedFine;
    }

    public int getTotalTransactions() {
        return totalTransactions;
    }

    public int getIssuedBooks() {
        return issuedBooks;
    }

    public int getReturnedBooks() {
        return returnedBooks;
    }

    public double getPendingFine() {
        return pendingFine;
    }

    public double getCollectedFine() {
        return collectedFine;
    }
}
