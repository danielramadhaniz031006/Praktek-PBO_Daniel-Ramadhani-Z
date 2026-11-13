package Jobsheet11;

public class Main {
    public static void main(String[] args) {

        // Membuat rekening A001
        Customer customer1 = new Customer("Nadia", "0812-0000-0001");
        SavingsAccount acc1 = new SavingsAccount("A001", customer1, 500000, 0.01);

        // Membuat rekening A002
        Customer customer2 = new Customer("Sari", "0812-0000-0002");
        CheckingAccount acc2 = new CheckingAccount("A002", customer2, 200000, 50000);

        // Membuat rekening A003
        Customer customer3 = new Customer("Rian", "0812-0000-0003");
        SavingsAccount savings = new SavingsAccount("A003", customer3, 100000, 0.02);

        // Membuat rekening A004 (BusinessAccount)
        Customer customer4 = new Customer("Budi", "0812-0000-0004");
        BusinessAccount business = new BusinessAccount("A004", customer4, 2000000);

        // Pengujian penarikan gagal
        try {
            savings.withdraw(70000);
        } catch (InsufficientBalanceException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }

        // Pengujian penarikan berhasil
        try {
            savings.withdraw(30000);
            System.out.println("Withdrawal succeeded, new balance: " + savings.getBalance());
        } catch (InsufficientBalanceException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }

        // Membuat Bank menggunakan InMemoryAccountRepository
        Bank bank = new Bank(new InMemoryAccountRepository());

        // Menambahkan semua rekening
        bank.addAccount(acc1);
        bank.addAccount(acc2);
        bank.addAccount(savings);
        bank.addAccount(business);

        // Memproses bunga dan biaya bulanan
        bank.processMonthEnd();

        // Menampilkan seluruh informasi rekening
        bank.printAllAccounts();
    }
}