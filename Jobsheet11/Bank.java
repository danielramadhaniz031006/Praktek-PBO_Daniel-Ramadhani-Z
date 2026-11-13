package Jobsheet11;

public class Bank {

    private AccountRepository repository;

    // Constructor Bank menggunakan AccountRepository
    public Bank(AccountRepository repository) {
        this.repository = repository;
    }

    // Menambahkan rekening
    public boolean addAccount(Account account) {
        if (repository.findByNumber(account.getAccountNumber()) != null) {
            return false;
        }

        repository.save(account);
        return true;
    }

    // Mencari rekening berdasarkan nomor rekening
    public Account findAccount(String accountNumber) {
        return repository.findByNumber(accountNumber);
    }

    // Menampilkan semua rekening
    public void printAllAccounts() {
        for (Account acc : repository.findAll()) {
            acc.printInfo();
        }
    }

    // Menampilkan biaya bulanan
    public void printMonthlyFees() {
        for (Account acc : repository.findAll()) {
            System.out.println(
                acc.getAccountNumber() + " fee: " + acc.monthlyFee()
            );
        }
    }

    // Memproses bunga dan biaya bulanan
    public void processMonthEnd() {
        for (Account acc : repository.findAll()) {

            if (acc instanceof InterestBearing bearing) {
                bearing.applyInterest();

                System.out.println(
                    acc.getAccountNumber()
                    + " interest applied, new balance: "
                    + acc.getBalance()
                );
            }

            System.out.println(
                acc.getAccountNumber()
                + " monthly fee: "
                + acc.monthlyFee()
            );
        }
    }

    // Menampilkan riwayat transaksi satu rekening
    public void printHistory(String accountNumber) {

        Account acc = findAccount(accountNumber);

        if (acc == null) {
            System.out.println("Account not found: " + accountNumber);
            return;
        }

        for (Transaction t : acc.getHistory()) {
            System.out.println(accountNumber + " " + t);
        }
    }
}