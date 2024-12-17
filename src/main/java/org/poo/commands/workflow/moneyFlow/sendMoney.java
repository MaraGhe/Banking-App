package org.poo.commands.workflow.moneyFlow;

import org.poo.commands.Command;
import org.poo.moneyHandling.MoneyHandler;
import org.poo.moneyHandling.PayOperator;
import org.poo.moneyHandling.ReceiveOperator;
import org.poo.people.accounts.Account;
import org.poo.transactions.Transaction;

public class sendMoney implements Command {
    private Account sender;
    private Account receiver;
    private double convertedAmount;
    private double amount;
    private int timestamp;
    private String description;

    public sendMoney(Account sender, Account receiver, double amount, double convertedAmount, int timestamp, String description) {
        this.sender = sender;
        this.receiver = receiver;
        this.convertedAmount = convertedAmount;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
    }

    @Override
    public void execute() {
        MoneyHandler payOperator = new PayOperator();
        MoneyHandler receiveOperator = new ReceiveOperator();
        sender.payOrReceive(payOperator, amount);
        receiver.payOrReceive(receiveOperator, convertedAmount);
        Transaction transaction = new Transaction(timestamp, description);
        sender.addTransaction(transaction);
        receiver.addTransaction(transaction);
    }
}
