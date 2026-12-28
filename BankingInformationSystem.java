import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Banking Information System
 * A beginner-friendly console application demonstrating core banking operations.
 *
 * Note: This educational project stores data in memory. Account information is
 * cleared when the program exits. It is not intended for real banking use.
 */
public class BankingInformationSystem {

    private static final Scanner input = new Scanner(System.in);
    private static final List<Account> accounts = new ArrayList<>();
    private static int nextAccountNumber = 1001;

    static class Account {
        private final int accountNumber;
        private final String holderName;
        private final String accountType;
        private double balance;
        private final List<String> transactions = new ArrayList<>();

        Account(int accountNumber, String holderName, String accountType,
                double openingBalance) {
            this.accountNumber = accountNumber;
            this.holderName = holderName;
            this.accountType = accountType;
            this.balance = openingBalance;
            transactions.add(String.format("Account opened: +%.2f", openingBalance));
        }

        int getAccountNumber() { return accountNumber; }
        String getHolderName() { return holderName; }
        String getAccountType() { return accountType; }
        double getBalance() { return balance; }

        void deposit(double amount) {
            balance += amount;
            transactions.add(String.format("Deposit: +%.2f", amount));
        }

        boolean withdraw(double amount) {
            if (amount <= 0 || amount > balance) return false;
            balance -= amount;
            transactions.add(String.format("Withdrawal: -%.2f", amount));
            return true;
        }

        void recordTransferOut(double amount, int toAccount) {
            balance -= amount;
            transactions.add(String.format("Transfer to %d: -%.2f",
                    toAccount, amount));
        }

        void recordTransferIn(double amount, int fromAccount) {
            balance += amount;
            transactions.add(String.format("Transfer from %d: +%.2f",
                    fromAccount, amount));
        }

        void printStatement() {
            System.out.println("\n--- Mini Statement ---");
            System.out.println("Account: " + accountNumber);
            System.out.println("Holder : " + holderName);
            if (transactions.isEmpty()) {
                System.out.println("No transactions available.");
            } else {
                for (String item : transactions) System.out.println(item);
            }
            System.out.printf("Current balance: Rs. %.2f%n", balance);
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("   BANKING INFORMATION SYSTEM");
        System.out.println("==================================");

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1: createAccount(); break;
                case 2: depositMoney(); break;
                case 3: withdrawMoney(); break;
                case 4: checkBalance(); break;
                case 5: transferMoney(); break;
                case 6: viewStatement(); break;
                case 7: displayAllAccounts(); break;
                case 8:
                    running = false;
                    System.out.println("Thank you for using the system.");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1 to 8.");
            }
        }
        input.close();
    }

    private static void showMenu() {
        System.out.println("\n----------- MAIN MENU -----------");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. Transfer Money");
        System.out.println("6. View Mini Statement");
        System.out.println("7. Display All Accounts");
        System.out.println("8. Exit");
    }

    private static void createAccount() {
        System.out.println("\n--- Create Account ---");
        System.out.print("Enter account holder name: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.println("Account type: 1. Savings  2. Current");
        int typeChoice = readInt("Choose account type: ");
        if (typeChoice != 1 && typeChoice != 2) {
            System.out.println("Invalid account type.");
            return;
        }
        String type = (typeChoice == 1) ? "Savings" : "Current";
        double opening = readDouble("Enter opening balance (minimum Rs. 0): ");
        if (opening < 0) {
            System.out.println("Opening balance cannot be negative.");
            return;
        }

        Account account = new Account(nextAccountNumber++, name, type, opening);
        accounts.add(account);
        System.out.println("Account created successfully.");
        System.out.println("Your account number is: " + account.getAccountNumber());
    }

    private static void depositMoney() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readDouble("Enter deposit amount: ");
        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }
        account.deposit(amount);
        System.out.printf("Deposit successful. Balance: Rs. %.2f%n",
                account.getBalance());
    }

    private static void withdrawMoney() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readDouble("Enter withdrawal amount: ");
        if (!account.withdraw(amount)) {
            System.out.println("Invalid amount or insufficient balance.");
            return;
        }
        System.out.printf("Withdrawal successful. Balance: Rs. %.2f%n",
                account.getBalance());
    }

    private static void checkBalance() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.println("Account holder: " + account.getHolderName());
        System.out.printf("Available balance: Rs. %.2f%n", account.getBalance());
    }

    private static void transferMoney() {
        int fromNumber = readInt("Enter sender account number: ");
        Account sender = findAccount(fromNumber);
        if (sender == null) {
            System.out.println("Sender account not found.");
            return;
        }

        int toNumber = readInt("Enter receiver account number: ");
        Account receiver = findAccount(toNumber);
        if (receiver == null || receiver == sender) {
            System.out.println("Receiver account is invalid.");
            return;
        }

        double amount = readDouble("Enter transfer amount: ");
        if (amount <= 0 || amount > sender.getBalance()) {
            System.out.println("Invalid amount or insufficient balance.");
            return;
        }

        sender.recordTransferOut(amount, toNumber);
        receiver.recordTransferIn(amount, fromNumber);
        System.out.println("Transfer completed successfully.");
        System.out.printf("Sender balance: Rs. %.2f%n", sender.getBalance());
    }

    private static void viewStatement() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        account.printStatement();
    }

    private static void displayAllAccounts() {
        System.out.println("\n--- Account List ---");
        if (accounts.isEmpty()) {
            System.out.println("No accounts have been created.");
            return;
        }
        System.out.printf("%-12s %-22s %-12s %s%n",
                "Account No.", "Holder Name", "Type", "Balance");
        for (Account account : accounts) {
            System.out.printf("%-12d %-22s %-12s Rs. %.2f%n",
                    account.getAccountNumber(), account.getHolderName(),
                    account.getAccountType(), account.getBalance());
        }
    }

    private static Account findAccount(int number) {
        for (Account account : accounts) {
            if (account.getAccountNumber() == number) return account;
        }
        return null;
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
