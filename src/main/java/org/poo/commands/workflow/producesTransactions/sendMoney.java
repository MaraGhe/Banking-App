package org.poo.commands.workflow.producesTransactions;

import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.PayOperator;
import org.poo.moneyHandling.ReceiveOperator;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.transactions.Transaction;

public class sendMoney implements Command {
    private User user1;
    private User user2;
    private Account sender;
    private Account receiver;
    private double convertedAmount;
    private double amount;
    private Transaction transaction1;
    private Transaction transaction2;

    public sendMoney(User user1, User user2, Account sender, Account receiver, double amount,
                     double convertedAmount, Transaction transaction1, Transaction transaction2) {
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
    public void execute() {
        if (sender.getBalance() < amount) {
            user1.addTransaction(new Transaction(transaction1.getTimestamp(), "Insufficient funds"));
            return;
        }
        MoneyHandler payOperator = new PayOperator();
        MoneyHandler receiveOperator = new ReceiveOperator();
        sender.payOrReceive(payOperator, amount);
        receiver.payOrReceive(receiveOperator, convertedAmount);
        user1.addTransaction(transaction1);
        user2.addTransaction(transaction2);
    }
}
