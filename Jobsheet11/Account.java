package Jobsheet11;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {

    private String accountNumber;
    private Customer owner;
    private double balance;

    // Menyimpan riwayat transaksi
    private List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, Customer owner, double balance) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    // Mengambil riwayat transaksi
    public List<Transaction> getHistory() {
        return history;
    }

    // Menambahkan saldo dan mencatat transaksi deposit
    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }

        balance += amount;

        history.add(
            new Transaction(TransactionType.DEPOSIT, amount)
        );

        return true;
    }

    // Deposit dengan catatan
    public boolean deposit(double amount, String note) {
        if (!deposit(amount)) {
            return false;
        }

        System.out.println(accountNumber + " deposit note: " + note);

        return true;
    }

    // Mengurangi saldo dan mencatat transaksi withdraw
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException(
                accountNumber + ": insufficient balance for a withdrawal of " + amount
            );
        }

        balance -= amount;

        history.add(
            new Transaction(TransactionType.WITHDRAW, amount)
        );
    }

    // Memeriksa apakah saldo mencukupi
    protected boolean canWithdraw(double amount) {
        return amount > 0 && amount <= balance;
    }

    // Menampilkan informasi rekening
    public void printInfo() {
        System.out.println(
            accountNumber + " - " + owner.getName() + " - balance: " + balance
        );
    }

    // Method abstract untuk biaya bulanan
    public abstract double monthlyFee();
}