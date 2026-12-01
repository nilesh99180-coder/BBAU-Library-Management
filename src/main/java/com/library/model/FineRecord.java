
package com.library.model;

import java.sql.Date;

public class FineRecord {

    private int transactionId;
    private String studentName;
    private String rollNumber;
    private String bookTitle;
    private double fineAmount;
    private boolean finePaid;
    private Date paymentDate;

    public FineRecord(int transactionId, String studentName,
            String rollNumber, String bookTitle,
            double fineAmount, boolean finePaid, Date paymentDate) {

        this.transactionId = transactionId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.bookTitle = bookTitle;
        this.fineAmount = fineAmount;
        this.finePaid = finePaid;
        this.paymentDate = paymentDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isFinePaid() {
        return finePaid;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }
}
