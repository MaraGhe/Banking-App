package org.poo.visitorPattern;

import org.poo.commands.workflow.SplitPayment;
import org.poo.bankdata.people.accounts.Account;

public interface Visitor {
    /**
     * Executes the operation on an account, using an amount of money
     * @param account to operate on
     * @param amount used in the operation
     */
    void visit(Account account, double amount);

    /**
     * Executes the operation on the accounts
     * stored in the command class object
     * @param splitPayment stores the accounts and the
     *                     corresponding amounts of money
     */
    void visit(SplitPayment splitPayment);
}
