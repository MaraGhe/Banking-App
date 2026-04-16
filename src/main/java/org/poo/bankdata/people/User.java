package org.poo.bankdata.people;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.UserInput;
import org.poo.bankdata.people.accounts.Account;
import org.poo.bankdata.people.cards.Card;
import org.poo.transactions.Transaction;
import java.util.ArrayList;

public class User {
    private String firstName;
    private String lastName;
    private String email;
    private ArrayList<Account> accounts;
    private ArrayList<Transaction> transactions;

    public User(final String firstName, final String lastName, final String email,
                final ArrayList<Account> accounts, final ArrayList<Transaction> transactions) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.accounts = accounts;
        this.transactions = transactions;
    }

    public User(final UserInput input) {
        this(input.getFirstName(), input.getLastName(), input.getEmail(),
                new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Adds a transaction to the user's list of transactions
     * @param transaction to be added
     */
    public final void addTransaction(final Transaction transaction) {
        transactions.add(transaction);
    }

    /**
     * Finds a specific card
     * @param number of the card to be found
     * @return the found Card or null if it couldn't be found
     */
    public Card getCard(final String number) {
        Card card = null;
        for (Account account : accounts) {
            card = account.getCard(number);
            if (card != null) {
                break;
            }
        }
        return card;
    }

    /**
     * Converts all data into an object that can be added to the output file
     * @return an ObjectNode with all the user information
     */
    public ObjectNode convertJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        ArrayNode accountsNode = mapper.createArrayNode();
        for (Account account : accounts) {
            accountsNode.add(account.convertJSON());
        }
        out.put("firstName", firstName)
                .put("lastName", lastName)
                .put("email", email)
                .put("accounts", accountsNode);
        return out;
    }

    /**
     * Converts all transaction data into an object that can be added to the output file
     * @return an ArrayNode with information on each transaction
     */
    public ArrayNode getTransactionsJSON() {
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode out = mapper.createArrayNode();
        for (Transaction transaction : transactions) {
            out.add(transaction.convertJSON());
        }
        return out;
    }

    public final String getEmail() {
        return email;
    }

    public final void setEmail(final String email) {
        this.email = email;
    }

    public final ArrayList<Account> getAccounts() {
        return accounts;
    }

    public final ArrayList<Transaction> getTransactions() {
        return transactions;
    }
}
