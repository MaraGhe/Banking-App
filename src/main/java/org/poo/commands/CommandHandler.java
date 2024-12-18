package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.bankdata.Bank;
import org.poo.commands.debug.*;
import org.poo.commands.reports.ClassicReport;
import org.poo.commands.reports.SpendingsReport;
import org.poo.commands.workflow.*;
import org.poo.commands.workflow.deleteAccount;
import org.poo.commands.workflow.addFunds;
import org.poo.commands.workflow.setMinimumBalance;
import org.poo.fileio.CommandInput;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.accounts.SavingsAccount;
import org.poo.people.cards.Card;
import org.poo.transactions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class CommandHandler {
    private Bank bank;

    public CommandHandler(Bank bank) {
        this.bank = bank;
    }

    public Command createCommand(CommandInput input, ArrayNode output) {
        Transaction transaction;
        Transaction transaction1;
        Transaction transaction2;
        User user;
        User user1;
        User user2;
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
                transaction = new Transaction(input.getTimestamp(), "New account created");
                return new addAccount(bank.getUserByEmail(input.getEmail()), input, transaction);
            case "addFunds":
                return new addFunds(bank.getAccount(input.getAccount()), input.getAmount());
            case "createCard", "createOneTimeCard":
                transaction = new CreateCardTransaction(input.getTimestamp(), "New card created",
                        input.getAccount(), null, input.getEmail());
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new createCard(bank.getUserByEmail(input.getEmail()),
                        bank.getAccount(input.getAccount()), input.getCommand(), transaction);
            case "deleteAccount":
                if (!bank.UserOwnsAccount(input.getEmail(), input.getAccount()))
                    return null;
                return new deleteAccount(bank.getUserByEmail(input.getEmail()),
                        bank.getAccount(input.getAccount()), output, input.getTimestamp());
            case "deleteCard":
                account = bank.getAccountByCardNumber(input.getCardNumber());
                try {
                    transaction = new DeleteCardTransaction(input.getTimestamp(), "The card has been destroyed",
                            account.getIBAN(), input.getCardNumber(), bank.getUserByIBAN(account.getIBAN()).getEmail());
                    return new deleteCard(bank.getUserByIBAN(account.getIBAN()), account,
                            account.getCard(input.getCardNumber()), transaction);
                } catch (NullPointerException e) {
                    return null;
                }
            case "setMinimumBalance":
                transaction = new Transaction(input.getTimestamp(), "Minimum balance set");
                return new setMinimumBalance(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccount(input.getAccount()), input.getAmount(), output, transaction);
            case "checkCardStatus":
                transaction = new Transaction(input.getTimestamp(), "Card status check");
                return new checkCardStatus(bank.getUserByCardNumber(input.getCardNumber()),
                        bank.getCardByNumber(input.getCardNumber()), output, transaction);
            case "payOnline":
                    user = bank.getUserByEmail(input.getEmail());
                    card = user.getCard(input.getCardNumber());
                    account = null;
                    try {
                        account = bank.getAccountByCardNumber(input.getCardNumber());
                        convertedAmount = bank.sumConvert(input.getAmount(), input.getCurrency(), account.getCurrency());
                    }
                    catch (NullPointerException e) {
                        convertedAmount = input.getAmount();
                    }
                    transaction = new OnlinePaymentTransaction(input.getTimestamp(), "Card payment",
                            convertedAmount, input.getCommerciant());
                    return new payOnline(user, account, card, convertedAmount, transaction, output);
            case "sendMoney":
                    sender = bank.getAccountByIban(input.getAccount());
                    receiver = bank.getAccount(input.getReceiver());
                    try {
                        user1 = bank.getUserByIBAN(sender.getIBAN());
                        user2 = bank.getUserByIBAN(receiver.getIBAN());
                        convertedAmount = bank.sumConvert(input.getAmount(),
                                sender.getCurrency(), receiver.getCurrency());
                        transaction1 = new TransferTransaction(input.getTimestamp(), input.getDescription(),
                                sender, receiver, input.getAmount(), sender.getCurrency(), "sent");
                        transaction2 = new TransferTransaction(input.getTimestamp(), input.getDescription(),
                                sender, receiver, convertedAmount, receiver.getCurrency(), "received");
                        return new sendMoney(user1, user2, sender, receiver, input.getAmount(),
                                convertedAmount, transaction1, transaction2);
                    } catch (NullPointerException e) {
                        return null;
                    }
            case "setAlias":
                    return new setAlias(bank.getAccount(input.getAccount()), input.getAlias());
            case "splitPayment":
                    ArrayList<User> splitUsers = new ArrayList<>();
                    ArrayList <Account> splitAcounts = new ArrayList<>();
                    ArrayList <Double> splitAmounts = new ArrayList<>();
                    for (String iban : input.getAccounts()) {
                        account = bank.getAccount(iban);
                        splitAcounts.add(account);

                        user = bank.getUserByIBAN(account.getIBAN());
                        splitUsers.add(user);

                        splitAmounts.add(bank.sumConvert(input.getAmount() / input.getAccounts().size(),
                                input.getCurrency(), account.getCurrency()));
                    }
                    ArrayList<SplitPayTransaction> splitTransactions = new ArrayList<>();
                    for (int i = 0; i < splitUsers.size(); i++)
                        splitTransactions.add(new SplitPayTransaction(input.getTimestamp(),
                                "Split payment of " + input.getAmount() + "0 " + input.getCurrency(),
                                input.getAmount() / input.getAccounts().size(),
                                input.getCurrency(), splitAcounts));
                    return new splitPayment(splitUsers, splitAcounts, splitAmounts, splitTransactions);
            case "report":
                    return new ClassicReport(input.getStartTimestamp(),
                            input.getEndTimestamp(), bank.getAccountByIban(input.getAccount()),
                            bank.getUserByIBAN(input.getAccount()), output, input.getTimestamp());
            case "spendingsReport":
                    return new SpendingsReport(input.getStartTimestamp(),
                            input.getEndTimestamp(), bank.getAccountByIban(input.getAccount()),
                            bank.getUserByIBAN(input.getAccount()), output, input.getTimestamp());
            case "changeInterestRate":
                return new changeInterestRate(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccountByIban(input.getAccount()),
                        input.getInterestRate(), output, input.getTimestamp());
            case "addInterest":
                return new addInterest(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccountByIban(input.getAccount()), output, input.getTimestamp());
            default:
                return null;
        }
    }

}
