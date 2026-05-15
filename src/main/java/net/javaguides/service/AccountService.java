package net.javaguides.service;

import net.javaguides.dto.AccountDto;
import net.javaguides.dto.TransactionDto;
import net.javaguides.dto.TransferFundDto;
import net.javaguides.entity.Account;

import java.util.List;

public interface AccountService {
    AccountDto createAccount(AccountDto accountDto);
    AccountDto getAccountById(Long id);
    AccountDto deposit(Long id, Double amount);
    AccountDto withdraw(Long id, Double amount);
    List<AccountDto> getAllAccounts();
    public void deleteAccount(Long id);
    public void tarnsferFunds(TransferFundDto transferFundDto);
    List<TransactionDto>getAccountTransactions(Long accountId);
}
