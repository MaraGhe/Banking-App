package org.poo.commands.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.commands.Command;
import org.poo.people.cards.Card;

public class checkCardStatus implements Command {
    private Card card;
    private int timestamp;
    private ArrayNode output;

    public checkCardStatus(Card card, ArrayNode output, int timestamp) {
        this.card = card;
        this.output = output;
        this.timestamp = timestamp;
    }

    @Override
    public void execute() {
        String errText = "";
        if (card == null)
            errText = "Card not found";
        else {
            if (card.getStatus().equals("frozen"))
                errText = "Card is frozen";
            if (card.getStatus().equals("warning"));
                errText = "Card is almost frozen";
        }

        if (!errText.isEmpty()) {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode node = mapper.createObjectNode();
            node.put("timestamp", timestamp)
                    .put("description", "Card not found");
            output.addObject().put("command", "checkCardStatus")
                    .putPOJO("output", node);
        }
    }
}
