package org.poo.commands.workflow.deleting;

import org.poo.commands.Command;
import org.poo.people.accounts.Account;
import org.poo.people.cards.Card;

public class deleteCard implements Command {
    Account account;
    Card card;

    public deleteCard(Account account, Card card) {
        this.account = account;
        this.card = card;
    }

    @Override
    public void execute() {
        account.getCards().remove(card);
    }
}
