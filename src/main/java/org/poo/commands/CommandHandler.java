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
        Account receiver;
        Account sender;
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
                return new addFunds(bank.getAccount(input.getAccount()), input.getAmount());
            case "createCard", "createOneTimeCard":
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new createCard(bank.getAccount(input.getAccount()), input.getCommand());
            case "deleteAccount":
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new deleteAccount(bank.getUserByEmail(input.getEmail()),
                        bank.getAccount(input.getAccount()), output, input.getTimestamp());
            case "deleteCard":
                account = bank.getAccountByCardNumber(input.getCardNumber());
                try {
                    return new deleteCard(account, account.getCard(input.getCardNumber()));
                } catch (NullPointerException e) {
                    return null;
                }
            case "setMinBalance":
                return new setMinBalance(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccount(input.getAccount()), input.getMinBalance(), output);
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
                    sender = bank.getAccount(input.getAccount());
                    receiver = bank.getAccount(input.getReceiver());
                    try {
                        convertedAmount = bank.sumConvert(input.getAmount(), sender.getCurrency(), receiver.getCurrency());
                        if (sender.getBalance() < convertedAmount)
                            return null;
                        return new sendMoney(sender, receiver, input.getAmount(),
                                convertedAmount, input.getTimestamp(), input.getDescription());
                    } catch (NullPointerException e) {
                        return null;
                    }

            default:
                return null;
        }
    }

}
