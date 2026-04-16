package org.poo.visitorPattern;

import org.poo.commands.workflow.SplitPayment;
import org.poo.bankdata.people.accounts.Account;

public class PaymentVisitor implements Visitor {
    @Override
    public final void visit(final Account account, final double amount) {
        account.setBalance(account.getBalance() - amount);
    }

    @Override
    public final void visit(final SplitPayment splitPayment) {
        for (int i = 0; i < splitPayment.getAccounts().size(); i++) {
            splitPayment.getAccounts().get(i)
                    .setBalance(splitPayment.getAccounts().get(i).getBalance()
                            - splitPayment.getAmounts().get(i));
        }
    }
}
