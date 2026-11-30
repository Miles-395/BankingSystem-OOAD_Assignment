package model;

public interface Interest {

    double getInterestRate();

    double calculateInterest();


    Transaction payInterest() throws BankingException;
}

