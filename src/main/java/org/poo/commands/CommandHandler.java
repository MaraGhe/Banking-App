package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.bankdata.Bank;
import org.poo.commands.debug.*;
import org.poo.commands.workflow.*;
import org.poo.commands.workflow.creating.addAccount;
import org.poo.commands.workflow.creating.createCard;
import org.poo.commands.workflow.deleting.deleteAccount;
import org.poo.commands.workflow.deleting.deleteCard;
import org.poo.fileio.CommandInput;
import org.poo.people.accounts.Account;

public class CommandHandler {
    Bank bank;

    public CommandHandler(Bank bank) {
        this.bank = bank;
    }

    public Command createCommand(CommandInput input, ArrayNode output) {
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
                Account account = bank.getAccountByCardNumber(input.getCardNumber());
                try {
                    return new deleteCard(account, account.getCard(input.getCardNumber()));
                } catch (NullPointerException e) {
                    return null;
                }
            default:
                return null;
        }
    }

}
