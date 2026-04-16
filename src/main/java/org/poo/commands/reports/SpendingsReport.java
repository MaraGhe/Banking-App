package org.poo.commands.reports;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bankdata.people.User;
import org.poo.bankdata.people.accounts.Account;
import org.poo.transactions.OnlinePaymentTransaction;

import java.util.ArrayList;
import java.util.TreeMap;

public class SpendingsReport extends ClassicReport {
    public SpendingsReport(final int startTimestamp, final int endTimestamp, final Account account,
                           final User user, final ArrayNode output, final int timestamp) {
        super(startTimestamp, endTimestamp, account, user, output, timestamp);
    }

    @Override
    public final void execute() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode accountNode = mapper.createObjectNode();
        ArrayList<ObjectNode> transactions = new ArrayList<>();
        TreeMap<String, Double> payments = new TreeMap<>();

        if (account == null) {
            accountNode.put("description", "Account not found")
                    .put("timestamp", timestamp);
        } else {
            if (account.getAccountType().equals("savings")) {
                accountNode.put("error",
                        "This kind of report is not supported for a saving account");
            } else {
                for (OnlinePaymentTransaction transaction : account.getOnlinePayments()) {
                    if (transaction.getTimestamp() >= startTimestamp
                            && transaction.getTimestamp() <= endTimestamp) {
                        if (transaction.getDescription().equals("Card payment")) {
                            transactions.add(transaction.convertJSON());
                            payments.putIfAbsent(transaction.getMerchant(), 0.0);
                            payments.put(transaction.getMerchant(),
                                    payments.get(transaction.getMerchant())
                                            + transaction.getAmount());
                        }
                    }
                }

                accountNode.put("IBAN", account.getIban())
                        .put("balance", account.getBalance())
                        .put("currency", account.getCurrency())
                        .putPOJO("commerciants", merchantsJSON(payments))
                        .putPOJO("transactions", transactions)
                        .putPOJO("transactions", transactions);
            }
        }

        output.addObject().put("command", "spendingsReport")
                .putPOJO("output", accountNode)
                .put("timestamp", timestamp);
    }

    /**
     * Convert merchant payments data into a JSON object
     * @param payments a TreeMap of alphabetically sorted merchant names
     *                 and the amount of money they received from the account
     *                 in the given time period
     * @return an ArrayNode with all the required information
     */
    private ArrayNode merchantsJSON(final TreeMap<String, Double> payments) {
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode merchants = mapper.createArrayNode();
        for (String merchantName : payments.keySet()) {
            merchants.addObject().put("commerciant", merchantName)
                    .put("total", payments.get(merchantName));
        }
        return merchants;
    }
}
