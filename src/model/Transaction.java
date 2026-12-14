package model;

public class Transaction {
    private final int id;
    private final double time;
    private final double amount;
    private final int fraudClass; // 0 = Normal, 1 = Fraud

    public Transaction(int id, double time, double amount, int fraudClass) {
        this.id = id;
        this.time = time;
        this.amount = amount;
        this.fraudClass = fraudClass;
    }

    public int getId() {
        return id;
    }

    public double getTime() {
        return time;
    }

    public double getAmount() {
        return amount;
    }

    public int getFraudClass() {
        return fraudClass;
    }

    public Transaction copy() {
        return new Transaction(id, time, amount, fraudClass);
    }
}
