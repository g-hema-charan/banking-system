package com.apexbank.bankingsystem.controller;

import com.apexbank.bankingsystem.model.BankAccount;
import com.apexbank.bankingsystem.model.TransactionRecord;
import com.apexbank.bankingsystem.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping("/accounts")
    public List<BankAccount> listAccounts() {
        return bankService.getAllAccounts();
    }

    @GetMapping("/transactions")
    public List<TransactionRecord> listTransactions() {
        return bankService.getAllTransactions();
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> create(@RequestBody Map<String, String> body) {
        try {
            BankAccount acc = bankService.createAccount(
                    body.get("holderName").trim(),
                    new BigDecimal(body.get("initialDeposit"))
            );
            return ResponseEntity.ok(acc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, String> body) {
        try {
            BankAccount acc = bankService.deposit(
                    body.get("accountNumber").trim(),
                    new BigDecimal(body.get("amount"))
            );
            return ResponseEntity.ok(acc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, String> body) {
        try {
            BankAccount acc = bankService.withdraw(
                    body.get("accountNumber").trim(),
                    new BigDecimal(body.get("amount"))
            );
            return ResponseEntity.ok(acc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, String> body) {
        try {
            bankService.transfer(
                    body.get("fromAccount").trim(),
                    body.get("toAccount").trim(),
                    new BigDecimal(body.get("amount"))
            );
            return ResponseEntity.ok(Map.of("message", "Transfer successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
