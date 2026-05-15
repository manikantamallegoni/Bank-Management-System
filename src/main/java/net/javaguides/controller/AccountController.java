package net.javaguides.controller;

import jakarta.transaction.Transaction;
import net.javaguides.dto.AccountDto;
import net.javaguides.dto.TransactionDto;
import net.javaguides.dto.TransferFundDto;
import net.javaguides.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private AccountService accountService;
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    //Add account restApi
    @PostMapping

    public ResponseEntity<AccountDto> addAccount(@RequestBody AccountDto accountDto) {
        return new ResponseEntity<>(accountService.createAccount(accountDto), HttpStatus.CREATED);
    }
    //get account rest api
    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable long id) {
        AccountDto accountDto = accountService.getAccountById(id);
        return new ResponseEntity<>(accountService.getAccountById(id), HttpStatus.OK);
    }
    //deposit rest api
@PutMapping("/{id}/deposit")
    public ResponseEntity<AccountDto> deposit(@PathVariable Long id,@RequestBody Map<String, Double> requet) {
    Double amount = requet.get("amount");

        AccountDto  accountDto=accountService.deposit(id,requet.get("amount"));
        return   ResponseEntity.ok(accountDto);
    }
    //withdraww rest api
    @PutMapping("/{id}/withdraw")
    public ResponseEntity<AccountDto> withdraw(@PathVariable Long id,@RequestBody Map<String, Double> requet) {
        Double amount = requet.get("amount");
        AccountDto  accountDto=accountService.withdraw(id,requet.get("amount"));
        return   ResponseEntity.ok(accountDto);
    }
    //Get Allll accounts RestApi
    @GetMapping

    public ResponseEntity<List<AccountDto>> getAllAccounts(){
        List<AccountDto> accountDtos = accountService.getAllAccounts();
        return ResponseEntity.ok(accountDtos);

    }
    //Delete account Rest Api
    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long id){
        accountService.deleteAccount(id);
        return new ResponseEntity<>("Account deleted",HttpStatus.OK);
    }
    //Build transfer REST API
    @PostMapping("/transfer")

    public ResponseEntity<String>transferFunds(@RequestBody TransferFundDto transferFundDto){
        accountService.tarnsferFunds(transferFundDto);
        return ResponseEntity.ok("Transfer Succefull");
    }
    //Build transactions rest API
@GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionDto>>fetchAccountTransactions(@PathVariable("id") Long accountId){
        List< TransactionDto>transactions=accountService.getAccountTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }


}
