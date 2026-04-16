package org.poo.bankdata;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.commands.CommandProcessor;
import org.poo.fileio.ExchangeInput;
import org.poo.fileio.CommandInput;
import org.poo.fileio.UserInput;
import org.poo.fileio.ObjectInput;
import org.poo.fileio.MerchantInput;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class Bank {
    private ArrayList<User> users;
    private Double[][] exchangeRates;
    private LinkedHashMap<String, Integer> currencyNr;
    private ArrayList<MerchantGroup> merchantGroups;
    private CommandProcessor commandHandler;

    public Bank(final ObjectInput input) {
        this.users = new ArrayList<>();
        this.merchantGroups = new ArrayList<>();
        for (UserInput userInput : input.getUsers()) {
            this.users.add(new User(userInput));
        }
        if (input.getMerchants() != null) {
            for (MerchantInput merchantInput : input.getMerchants()) {
                this.merchantGroups.add(new MerchantGroup(merchantInput));
            }
        }
        if (!input.getExchangeRates().isEmpty()) {
            addExchangeRates(input.getExchangeRates());
        }
    }

    /**
     * Attributes a number to each currency and
     * fills in the exchange rate matrix
     * @param input the list of EchangeInput
     */
    private void addExchangeRates(final ArrayList<ExchangeInput> input) {
        exchangeRates = new Double[input.size() * 2][input.size() * 2];
        currencyNr = new LinkedHashMap<>();
        int i, j;

        for (i = 0; i < exchangeRates.length; i++) {
            for (j = 0; j < exchangeRates.length; j++) {
                exchangeRates[i][j] = null;
            }
            exchangeRates[i][i] = 1.0;
        }

        i = 0;
        for (ExchangeInput exchangeInput : input) {
            String from = exchangeInput.getFrom();
            String to = exchangeInput.getTo();
            if (!currencyNr.containsKey(from)) {
                currencyNr.put(from, i++);
            }
            if (!currencyNr.containsKey(to)) {
                currencyNr.put(to, i++);
            }
            exchangeRates[currencyNr.get(from)][currencyNr.get(to)] = exchangeInput.getRate();
            exchangeRates[currencyNr.get(to)][currencyNr.get(from)] = 1.0 / exchangeInput.getRate();
            exchangeRates[currencyNr.get(to)][currencyNr.get(to)] = 1.0;
            exchangeRates[currencyNr.get(from)][currencyNr.get(from)] = 1.0;
        }

        ArrayList<Integer> list = new ArrayList<>();
        for (i = 0; i < currencyNr.size(); i++) {
            for (j = 0; j < i; j++) {
                if (exchangeRates[i][j] == null) {
                    list.clear();
                    list.add(i);
                    exchangeRates[i][j] = computeExchangeRate(i, j, list, currencyNr.size());
                    exchangeRates[j][i] = 1.0 / exchangeRates[i][j];
                }
            }
        }
    }

    /**
     * Recursive function used to compute the exchange rates that were
     * not directly given in the input data
     * @param start starting currency number
     * @param dest desination currency number
     * @param visited currencies list to prevent infinite loops
     * @param length the total number of currencies
     * @return the currency from "start" to "dest"
     */
    private double computeExchangeRate(final int start, final int dest,
                                       final List<Integer> visited, final int length) {
        if (exchangeRates[start][dest] != null) {
            return exchangeRates[start][dest];
        }
        double rate;
        visited.add(start);
        for (int i = 0; i < length; i++) {
            if (i != start && !visited.contains(i) && exchangeRates[start][i] != null) {
                rate = exchangeRates[start][i] * computeExchangeRate(i, dest, visited, length);
                if (rate > 0) {
                    return rate;
                }
            }
        }
        visited.removeLast();
        return 0;
    }

    /**
     * Converts a sum from a currency to another
     * @param sum the amount of money
     * @param from the initial currency
     * @param to the new currency
     * @return the converted amount
     */
    public double sumConvert(final double sum, final String from, final String to) {
        return sum * exchangeRates[currencyNr.get(from)][currencyNr.get(to)];
    }

    /**
     * Finds the user who owns an email
     * @param email of the user
     * @return the found user or null if no user was found
     */
    public User getUserByEmail(final String email) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Finds the user who owns an IBAN number
     * @param iban of an account
     * @return the found user or null if no user was found
     */
    public User getUserByIBAN(final String iban) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(iban)) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Finds the user who owns a card number
     * @param number of a card
     * @return the found user or null if no user was found
     */
    public User getUserByCardNumber(final String number) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                Card card = account.getCard(number);
                if (card != null) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Finds the account which owns an Iban or Alias
     * @param ibanOrAlias of an account
     * @return the found account or null if no account was found
     */
    public Account getAccount(final String ibanOrAlias) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(ibanOrAlias)) {
                    return account;
                }
                try {
                    if (account.getAlias().equals(ibanOrAlias)) {
                        return account;
                    }
                } catch (Exception e) { }
            }
        }
        return null;
    }

    /**
     * Finds the account which owns an Iban
     * @param iban of an account
     * @return the found account or null if no account was found
     */
    public Account getAccountByIban(final String iban) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(iban)) {
                    return account;
                }
            }
        }
        return null;
    }

    /**
     * Finds the account which owns certain card
     * @param number of the card
     * @return the found account or null if no account was found
     */
    public Account getAccountByCardNumber(final String number) {
        Card card;
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                card = account.getCard(number);
                if (card != null) {
                    return account;
                }
            }
        }
        return null;
    }

    /**
     * Finds a specific card
     * @param number of the card
     * @return the found card or null if no account was found
     */
    public Card getCardByNumber(final String number) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                Card card = account.getCard(number);
                if (card != null) {
                    return card;
                }
            }
        }
        return null;
    }

    /**
     * Checks Account ownership
     * @param email of the user
     * @param iban number of the account
     * @return true if the user owns the account, false otherwise
     */
    public boolean userOwnsAccount(final String email, final String iban) {
        User user1 = getUserByEmail(email);
        User user2 = getUserByIBAN(iban);
        if (user1 != null && user2 != null && user1.equals(user2)) {
            return true;
        }
        return false;
    }

    /**
     * Processes and executes the commands given in the input file
     * @param output Arraynode where all output will be stored
     * @param input the list of commands
     */
    public void executeCommands(final ArrayNode output, final ArrayList<CommandInput> input) {
         commandHandler = new CommandProcessor(this, output);
        Command command;
        for (CommandInput commandInput : input) {
            command = commandHandler.createCommand(commandInput);
            try {
                command.execute();
            } catch (NullPointerException e) { }
        }
    }

    public final ArrayList<User> getUsers() {
        return users;
    }
}
