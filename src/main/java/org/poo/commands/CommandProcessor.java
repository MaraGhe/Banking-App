package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.bankdata.Bank;
import org.poo.commands.workflow.*;
import org.poo.fileio.CommandInput;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;
import org.poo.commands.debug.PrintUsers;
import org.poo.commands.debug.PrintTransactions;
import org.poo.commands.reports.ClassicReport;
import org.poo.commands.reports.SpendingsReport;
import org.poo.transactions.*;

import java.util.ArrayList;

public class CommandProcessor {
    private Bank bank;
    private ArrayNode output;

    public CommandProcessor(final Bank bank, final ArrayNode output) {
        this.bank = bank;
        this.output = output;
    }

    /**
     * Processes a CommandInputt object into the corresponding Command object
     * @param input the CommandInput object
     * @return the corresponding Command object or null if it couldn't be created
     */
    public Command createCommand(final CommandInput input) {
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
                return new PrintUsers(bank, output, input.getTimestamp());
            case "printTransactions":
                return new PrintTransactions(bank.getUserByEmail(input.getEmail()),
                        output, input.getTimestamp());
            case "addAccount":
                transaction = new Transaction(input.getTimestamp(), "New account created");
                return new AddAccount(bank.getUserByEmail(input.getEmail()), input, transaction);
            case "addFunds":
                return new AddFunds(bank.getAccount(input.getAccount()), input.getAmount());
            case "createCard", "createOneTimeCard":
                transaction = new CreateCardTransaction(input.getTimestamp(), "New card created",
                        input.getAccount(), null, input.getEmail());
                if (!bank.userOwnsAccount(input.getEmail(), input.getAccount())) {
                    return null;
                }
                return new CreateCard(bank.getUserByEmail(input.getEmail()),
                        bank.getAccount(input.getAccount()), input.getCommand(), transaction);
            case "deleteAccount":
                if (!bank.userOwnsAccount(input.getEmail(), input.getAccount())) {
                    return null;
                }
                return new DeleteAccount(bank.getUserByEmail(input.getEmail()),
                        bank.getAccount(input.getAccount()), output, input.getTimestamp());
            case "deleteCard":
                account = bank.getAccountByCardNumber(input.getCardNumber());
                try {
                    transaction = new DeleteCardTransaction(input.getTimestamp(),
                            "The card has been destroyed",
                            account.getIban(), input.getCardNumber(),
                            bank.getUserByIBAN(account.getIban()).getEmail());
                    return new DeleteCard(bank.getUserByIBAN(account.getIban()), account,
                            account.getCard(input.getCardNumber()), transaction);
                } catch (NullPointerException e) {
                    return null;
                }
            case "setMinimumBalance":
                return new SetMinimumBalance(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccount(input.getAccount()), input.getAmount(), output);
            case "checkCardStatus":
                transaction = new Transaction(input.getTimestamp(), "Card status check");
                return new CheckCardStatus(bank.getUserByCardNumber(input.getCardNumber()),
                        bank.getCardByNumber(input.getCardNumber()), output, transaction);
            case "payOnline":
                    user = bank.getUserByEmail(input.getEmail());
                    card = user.getCard(input.getCardNumber());
                    account = null;
                    try {
                        account = bank.getAccountByCardNumber(input.getCardNumber());
                        convertedAmount = bank.sumConvert(input.getAmount(),
                                input.getCurrency(), account.getCurrency());
                    } catch (NullPointerException e) {
                        convertedAmount = input.getAmount();
                    }
                    transaction = new OnlinePaymentTransaction(input.getTimestamp(),
                            "Card payment", convertedAmount, input.getCommerciant());
                    return new PayOnline(user, account, card,
                            convertedAmount, transaction, output);
            case "sendMoney":
                    sender = bank.getAccountByIban(input.getAccount());
                    receiver = bank.getAccount(input.getReceiver());
                    try {
                        user1 = bank.getUserByIBAN(sender.getIban());
                        user2 = bank.getUserByIBAN(receiver.getIban());
                        convertedAmount = bank.sumConvert(input.getAmount(),
                                sender.getCurrency(), receiver.getCurrency());
                        transaction1 = new TransferTransaction(input.getTimestamp(),
                                input.getDescription(), sender, receiver, input.getAmount(),
                                sender.getCurrency(), "sent");
                        transaction2 = new TransferTransaction(input.getTimestamp(),
                                input.getDescription(), sender, receiver, convertedAmount,
                                receiver.getCurrency(), "received");
                        return new SendMoney(user1, user2, sender, receiver, input.getAmount(),
                                convertedAmount, transaction1, transaction2);
                    } catch (NullPointerException e) {
                        return null;
                    }
            case "setAlias":
                    return new SetAlias(bank.getAccount(input.getAccount()), input.getAlias());
            case "splitPayment":
                    ArrayList<User> splitUsers = new ArrayList<>();
                    ArrayList<Account> splitAcounts = new ArrayList<>();
                    ArrayList<Double> splitAmounts = new ArrayList<>();
                    for (String iban : input.getAccounts()) {
                        account = bank.getAccount(iban);
                        splitAcounts.add(account);

                        user = bank.getUserByIBAN(account.getIban());
                        splitUsers.add(user);

                        splitAmounts.add(
                                bank.sumConvert(input.getAmount() / input.getAccounts().size(),
                                input.getCurrency(), account.getCurrency()));
                    }
                    ArrayList<SplitPayTransaction> splitTransactions = new ArrayList<>();
                    for (int i = 0; i < splitUsers.size(); i++) {
                        splitTransactions.add(new SplitPayTransaction(input.getTimestamp(),
                                "Split payment of "
                                        + input.getAmount() + "0 " + input.getCurrency(),
                                input.getAmount() / input.getAccounts().size(),
                                input.getCurrency(), splitAcounts));
                    }
                    return new SplitPayment(splitUsers, splitAcounts,
                            splitAmounts, splitTransactions);
            case "report":
                    return new ClassicReport(input.getStartTimestamp(),
                            input.getEndTimestamp(), bank.getAccountByIban(input.getAccount()),
                            bank.getUserByIBAN(input.getAccount()), output, input.getTimestamp());
            case "spendingsReport":
                    return new SpendingsReport(input.getStartTimestamp(),
                            input.getEndTimestamp(), bank.getAccountByIban(input.getAccount()),
                            bank.getUserByIBAN(input.getAccount()), output, input.getTimestamp());
            case "changeInterestRate":
                return new ChangeInterestRate(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccountByIban(input.getAccount()),
                        input.getInterestRate(), output, input.getTimestamp());
            case "addInterest":
                return new AddInterest(bank.getUserByIBAN(input.getAccount()),
                        bank.getAccountByIban(input.getAccount()), output, input.getTimestamp());
            default:
                return null;
        }
    }

}
