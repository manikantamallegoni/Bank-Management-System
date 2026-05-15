package net.javaguides.dto;

public record TransferFundDto(Long fromAccountId,
                              Long toAccountId,
                              double amount) {

}
