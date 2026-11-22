package controller;

import model.BankTeller;

/** Remembers which bank teller is logged in. */
public class SessionManager {
    private BankTeller currentTeller;

    public void login(BankTeller teller) {
        currentTeller = teller;
    }

    public void logout() {
        currentTeller = null;
    }

    public boolean isLoggedIn() {
        return currentTeller != null;
    }

    /** Returns the logged-in teller, or stops the action if nobody is logged in. */
    public BankTeller getCurrentTeller() {
        if (currentTeller == null) {
            throw new IllegalStateException("Please log in first.");
        }
        return currentTeller;
    }
}

