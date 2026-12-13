package com.apexbank.bankingsystem.service;

import com.apexbank.bankingsystem.model.BankAccount;
import com.apexbank.bankingsystem.model.TransactionRecord;
import com.apexbank.bankingsystem.repository.AccountRepository;
import com.apexbank.bankingsystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BankService {

    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;

    public BankService(AccountRepository accountRepo, TransactionRepository txRepo) {
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
    }

    public List<BankAccount> getAllAccounts() {
        return accountRepo.findAll();
    }

    public List<TransactionRecord> getAllTransactions() {
        return txRepo.findAllByOrderByTimestampDesc();
    }

    @Transactional
    public BankAccount createAccount(String holderName, BigDecimal initialDeposit) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Account holder name is required.");
        }
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }

        String accNum = "APX" + ThreadLocalRandom.current().nextInt(100000, 999999);
        BankAccount account = accountRepo.save(new BankAccount(accNum, holderName, initialDeposit));

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            txRepo.save(new TransactionRecord(accNum, "DEPOSIT", initialDeposit, "Initial account opening deposit"));
        }
        return account;
    }

    @Transactional
    public BankAccount deposit(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        BankAccount account = findAccount(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        txRepo.save(new TransactionRecord(accountNumber, "DEPOSIT", amount, "Cash / Online Deposit"));
        return accountRepo.save(account);
    }

    @Transactional
    public BankAccount withdraw(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        BankAccount account = findAccount(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        account.setBalance(account.getBalance().subtract(amount));
        txRepo.save(new TransactionRecord(accountNumber, "WITHDRAW", amount, "Account Withdrawal"));
        return accountRepo.save(account);
    }

    @Transactional
    public void transfer(String fromAccNum, String toAccNum, BigDecimal amount) {
        validateAmount(amount);
        if (fromAccNum.equals(toAccNum)) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
        BankAccount from = findAccount(fromAccNum);
        BankAccount to = findAccount(toAccNum);

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance in source account.");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        accountRepo.save(from);
        accountRepo.save(to);

        txRepo.save(new TransactionRecord(fromAccNum, "TRANSFER_OUT", amount, "Transfer to " + toAccNum));
        txRepo.save(new TransactionRecord(toAccNum, "TRANSFER_IN", amount, "Transfer from " + fromAccNum));
    }

    private BankAccount findAccount(String accountNumber) {
        return accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
