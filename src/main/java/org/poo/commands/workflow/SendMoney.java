package org.poo.commands.workflow;

import org.poo.commands.Command;
import org.poo.visitorPattern.Visitor;
import org.poo.visitorPattern.PaymentVisitor;
import org.poo.visitorPattern.ReceiveVisitor;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.Transaction;

public class SendMoney implements Command {
    private User user1;
    private User user2;
    private Account sender;
    private Account receiver;
    private double convertedAmount;
    private double amount;
    private Transaction transaction1;
    private Transaction transaction2;

    public SendMoney(final User user1, final User user2, final Account sender,
                     final Account receiver, final double amount, final double convertedAmount,
                     final Transaction transaction1, final Transaction transaction2) {
        this.user1 = user1;
        this.user2 = user2;
        this.sender = sender;
        this.receiver = receiver;
        this.convertedAmount = convertedAmount;
        this.amount = amount;
        this.transaction1 = transaction1;
        this.transaction2 = transaction2;
    }

    @Override
    public final void execute() {
        if (sender.getBalance() < amount) {
            user1.addTransaction(new Transaction(transaction1.getTimestamp(),
                    "Insufficient funds"));
            return;
        }
        Visitor payOperator = new PaymentVisitor();
        Visitor receiveOperator = new ReceiveVisitor();
        sender.accept(payOperator, amount);
        receiver.accept(receiveOperator, convertedAmount);
        user1.addTransaction(transaction1);
        user2.addTransaction(transaction2);
    }
}
