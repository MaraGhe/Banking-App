package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.bankdata.Bank;
import org.poo.commands.debug.*;
import org.poo.commands.workflow.*;
import org.poo.commands.workflow.creating.addAccount;
import org.poo.commands.workflow.creating.createCard;
import org.poo.commands.workflow.deleting.deleteAccount;
import org.poo.commands.workflow.deleting.deleteCard;
import org.poo.commands.workflow.moneyFlow.addFunds;
import org.poo.commands.workflow.moneyFlow.payOnline;
import org.poo.commands.workflow.moneyFlow.sendMoney;
import org.poo.commands.workflow.moneyFlow.setMinBalance;
import org.poo.fileio.CommandInput;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;

public class CommandHandler {
    Bank bank;

    public CommandHandler(Bank bank) {
        this.bank = bank;
    }

    public Command createCommand(CommandInput input, ArrayNode output) {
        User user;
        Account account;
        Card card;
        double convertedAmount = 0;
        switch (input.getCommand()) {
            case "printUsers":
                return new printUsers(bank, output, input.getTimestamp());
            case "printTransactions":
                return new printTransactions(bank.getUserByEmail(input.getEmail()), output, input.getTimestamp());
            case "addAccount":
                return new addAccount(bank.getUserByEmail(input.getEmail()), input);
            case "addFunds":
                return new addFunds(bank.getAccountByIBAN(input.getAccount()), input.getAmount());
            case "createCard", "createOneTimeCard":
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new createCard(bank.getAccountByIBAN(input.getAccount()), input.getCommand());
            case "deleteAccount":
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new deleteAccount(bank.getUserByEmail(input.getEmail()),
                        bank.getAccountByIBAN(input.getAccount()), output, input.getTimestamp());
            case "deleteCard":
                account = bank.getAccountByCardNumber(input.getCardNumber());
                try {
                    return new deleteCard(account, account.getCard(input.getCardNumber()));
                } catch (NullPointerException e) {
                    return null;
                }
            case "setMinBalance":
                return new setMinBalance(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccountByIBAN(input.getAccount()), input.getMinBalance(), output);
            case "checkCardStatus":
                return new checkCardStatus(bank.getCardByNumber(input.getCardNumber()), output, input.getTimestamp());
            case "payOnline":
                    user = bank.getUserByEmail(input.getEmail());
                    account = bank.getAccountByCardNumber(input.getCardNumber());
                    card = user.getCard(input.getCardNumber());
                    try {
                        convertedAmount = bank.sumConvert(input.getAmount(), input.getCurrency(), account.getCurrency());
                    }
                    catch (NullPointerException e) {}
                    return new payOnline(account, card, convertedAmount, input.getTimestamp(), output);
            case "sendMoney":
                    Account sender = bank.getAccountByIBAN(input.getAccount());
                    Account receiver = bank.getAccountByIBAN(input.getReceiver());
                    System.out.println(input.getReceiver());
                    convertedAmount = bank.sumConvert(input.getAmount(), sender.getCurrency(), receiver.getCurrency());
                    return new sendMoney(sender, receiver, convertedAmount, input.getTimestamp(), input.getDescription());
            default:
                return null;
        }
    }

}
