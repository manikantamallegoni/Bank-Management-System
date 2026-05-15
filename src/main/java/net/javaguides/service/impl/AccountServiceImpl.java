package net.javaguides.service.impl;

import net.javaguides.dto.AccountDto;
import net.javaguides.dto.TransactionDto;
import net.javaguides.dto.TransferFundDto;
import net.javaguides.entity.Account;
import net.javaguides.entity.Transaction;
import net.javaguides.exception.AccountException;
import net.javaguides.mapper.Accountmapper;
import net.javaguides.repository.AccountRepository;
import net.javaguides.repository.TransactionRepository;
import net.javaguides.service.AccountService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {
    private TransactionRepository transactionRepository;
    private AccountRepository accountRepository;
    private static final String TRANSACTION_TYPE_DEPOSIT="DEPOSIT";
    private static final String TRANSACTION_TYPE_WITHDRAWAL="WITHDRAWL";
    private static final String TRANSACTION_TYPE_TRANSFER="TRANSFER";

    public AccountServiceImpl(AccountRepository accountRepository,
                              TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;   // ← Fixed
    }


    @Override
    public AccountDto createAccount(AccountDto accountDto) {
        Account account = Accountmapper.mapToAccount(accountDto);
        Account savedAccount = accountRepository.save(account);
        return Accountmapper.mapToAccountDto(savedAccount);
    }

    @Override
    public AccountDto getAccountById(Long id) {
        Account account = accountRepository
                .findById(id)
                .orElseThrow(() -> new AccountException("Account not found"));
        return Accountmapper.mapToAccountDto(account);
    }

    @Override
    public AccountDto deposit(Long id, Double amount) {
        Account account = accountRepository
                .findById(id)
                .orElseThrow(() -> new AccountException("Account not found"));
        double total = account.getBalance() + amount;
        account.setBalance(total);
        Account savedAccount = accountRepository.save(account);
        Transaction transaction=new Transaction();
        transaction.setAccountId(account.getId());
        transaction.setAmount(amount);
        transaction.setTransactionType(TRANSACTION_TYPE_DEPOSIT);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        return Accountmapper.mapToAccountDto(savedAccount);
    }

    @Override
    public AccountDto withdraw(Long id, Double amount) {
        Account account = accountRepository
                .findById(id)
                .orElseThrow(() -> new AccountException("Account not found"));
        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds");
        }
        double total = account.getBalance() - amount;
        account.setBalance(total);
        Account savedAccount = accountRepository.save(account);
        Transaction transaction=new Transaction();
        transaction.setAccountId(account.getId());
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setTransactionType(TRANSACTION_TYPE_WITHDRAWAL);
        transactionRepository.save(transaction);

        return Accountmapper.mapToAccountDto(savedAccount);

    }

    @Override
    public List<AccountDto> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
         return accounts.stream().map(account -> Accountmapper.mapToAccountDto(account)).collect(Collectors.toUnmodifiableList());


    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository
                .findById(id)
                .orElseThrow(() -> new AccountException("Account not found"));
        accountRepository.delete(account);


    }

    @Override
    public void tarnsferFunds(TransferFundDto transferFundDto) {
        //Retrieve the account from which we send the amount
        Account fromAccount=accountRepository

                .findById(transferFundDto.fromAccountId()).orElseThrow(()-> new AccountException("Account does snot exists"));
        //Reterieve the account to which we send amount
        Account toAccount= accountRepository.findById(transferFundDto.toAccountId()).orElseThrow(()-> new AccountException("Account does not exists"));
        if(fromAccount.getBalance()<toAccount.getBalance()) {
    throw new RuntimeException("Insufficient funds");

        }


        // Debit the amount from account object
        fromAccount.setBalance(fromAccount.getBalance()-transferFundDto.amount());

        //credit the amount to toAccount object
        toAccount.setBalance(toAccount.getBalance()+transferFundDto.amount());
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction=new Transaction();
        transaction.setAccountId(transferFundDto.fromAccountId());
        transaction.setAmount(transferFundDto.amount());
        transaction.setTransactionType(TRANSACTION_TYPE_TRANSFER);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);


    }

    @Override
    public List<TransactionDto> getAccountTransactions(Long accountId) {
        List<Transaction> transactions=transactionRepository.findByAccountIdOrderByTimestampDesc(accountId);
       return  transactions.stream().map(transaction -> convertEntityToDto(transaction)).collect(Collectors.toList());

    }private TransactionDto convertEntityToDto(Transaction transaction) {
return new TransactionDto(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTimestamp()
        );

    }

}
