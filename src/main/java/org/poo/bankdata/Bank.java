package org.poo.bankdata;

import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.commands.Command;
import org.poo.commands.CommandHandler;
import org.poo.fileio.*;
import org.poo.people.User;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class Bank {
    private ArrayList <User> users;
    private Double[][] exchangeRates;
    private LinkedHashMap<String, Integer> currencyNr;
    private ArrayList <MerchantGroup> merchantGroups;
    private ArrayList <Card> deletedCards = new ArrayList<>();
    private CommandHandler commandHandler = new CommandHandler(this);

    public Bank(ObjectInput input) {
        this.users = new ArrayList<>();
        this.merchantGroups = new ArrayList<>();
        for (UserInput userInput : input.getUsers())
            this.users.add(new User(userInput));
        if (input.getMerchants() != null)
            for (MerchantInput merchantInput : input.getMerchants())
                this.merchantGroups.add(new MerchantGroup(merchantInput));
        if (!input.getExchangeRates().isEmpty())
            addExchangeRates(input.getExchangeRates());
    }

    private void addExchangeRates(ArrayList<ExchangeInput> input) {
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
            /*
            System.out.println("1 " + from + " = " + exchangeRates[currencyNr.get(from)][currencyNr.get(to)] + " " + to);
            System.out.println("1 " + to + " = " + exchangeRates[currencyNr.get(to)][currencyNr.get(from)] + " " + from);
             */
        }

        /*
        for (String s : currencyNr.keySet()) {
            System.out.println(s + "  = " + currencyNr.get(s));
        }
        */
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

        /*
        System.out.println(currencyNr.size());
        if (currencyNr.size() == 3) {
            for (i = 0; i < currencyNr.size(); i++) {
                System.out.println("Din " + currencyNr.keySet().toArray()[i] + " = " + i + " in:");
                for (j = 0; j < currencyNr.size(); j++)
                    System.out.println("\t " + j + " = " + exchangeRates[i][j]);
            }
        }
        */
    }

    private double computeExchangeRate(int start, int dest, List<Integer> visited, int length) {
        if (exchangeRates[start][dest] != null) {
            return exchangeRates[start][dest];
        }
        double rate;
        visited.add(start);
        for (int i = 0; i < length; i++) {
            if (i != start && !visited.contains(i) && exchangeRates[start][i] != null) {
                rate = exchangeRates[start][i] * computeExchangeRate(i, dest, visited, length);
                if (rate > 0)
                    return rate;
            }
        }
        visited.removeLast();
        return 0;
    }

    public double sumConvert(double sum, String from, String to) {
        return sum * exchangeRates[currencyNr.get(from)][currencyNr.get(to)];
    }

    public User getUserByEmail(String email) {
        for (User user : users)
            if (user.getEmail().equals(email))
                return user;
        return null;
    }

    public User getUserByIBAN(String iban) {
        for (User user : users)
            for (Account account : user.getAccounts())
                if (account.getIBAN().equals(iban))
                    return user;
        return null;
    }

    public User getUserByCardNumber(String number) {
        for (User user : users)
            for (Account account : user.getAccounts()) {
                Card card = account.getCard(number);
                if (card != null)
                    return user;
            }
        return null;
    }

    public Account getAccount(String IbanOrAlias) {
        for (User user : users)
            for (Account account : user.getAccounts()) {
                if (account.getIBAN().equals(IbanOrAlias))
                    return account;
                try {
                    if (account.getAlias().equals(IbanOrAlias))
                        return account;
                } catch (Exception e) {}
            }
        return null;
    }

    public Account getAccountByIban(String iban) {
        for (User user : users)
            for (Account account : user.getAccounts()) {
                if (account.getIBAN().equals(iban))
                    return account;
            }
        return null;
    }

    public Account getAccountByCardNumber(String number) {
        Card card;
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                card = account.getCard(number);
                if (card != null)
                    return account;
            }
        }
        return null;
    }

    public Card getCardByNumber(String number) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                Card card = account.getCard(number);
                if (card != null)
                   return card;
            }
        }
        return null;
    }

    public Card getDeletedCard(String number) {
        for (Card card : deletedCards)
            if (card.getCardNumber().equals(number))
                return card;
        return null;
    }

    public boolean UserOwnsAccount(String email, String iban) {
        User user1 = getUserByEmail(email);
        User user2 = getUserByIBAN(iban);
        if (user1 != null && user2 != null && user1.equals(user2))
            return true;
        return false;
    }

    public void executeCommands(ArrayNode output, ArrayList<CommandInput> input) {
        Command command;
        for (CommandInput commandInput : input) {
            command = commandHandler.createCommand(commandInput, output);
            try {
                command.execute();
            } catch (NullPointerException e) {}
        }
    }

    public ArrayList<Card> getDeletedCards() {
        return deletedCards;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void setUsers(ArrayList<User> users) {
        this.users = users;
    }

    public ArrayList<MerchantGroup> getMerchantGroups() {
        return merchantGroups;
    }

    public void setMerchantGroups(ArrayList<MerchantGroup> merchantGroups) {
        this.merchantGroups = merchantGroups;
    }
}
