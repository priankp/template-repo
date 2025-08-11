package com.stripe.interview;

import com.stripe.interview.model.entity.parsor.ParsorCommand;
import com.stripe.interview.model.entity.parsor.QueryParsorCommand;
import com.stripe.interview.model.entity.parsor.RuleParsorCommand;
import com.stripe.interview.model.entity.parsor.SourceParsorCommand;
import com.stripe.interview.service.ParsorService;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ParsorServiceTest {

    ParsorService parsorService = new ParsorService();


    @Test
    public void ignoreComments() {
        String rawCommand = "# this is comment;";
        parsorService.fillProcessor();
        List<ParsorCommand> result = parsorService.parseStringToCommands(rawCommand);
        assertEquals(result.size(), 0);
    }

    @Test
    public void ignoreCommentsAndAddSource() {
        String rawCommand = "# this is comment;\n SOURCE charges TYPE=payment FIELDS=(id,amount,currency) WHERE=amount>=1000 AND currency='USD';";
        parsorService.fillProcessor();
        List<ParsorCommand> result = parsorService.parseStringToCommands(rawCommand);
        assertEquals(result.size(), 1);
        assertTrue(result.get(0) instanceof SourceParsorCommand);
        assertEquals(((SourceParsorCommand)result.get(0)).getId(),"charges");
        assertEquals(((SourceParsorCommand)result.get(0)).getType(),"payment");
        assertEquals(((SourceParsorCommand)result.get(0)).getFields().size(),3);
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("id"));
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("amount"));
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("currency"));
        assertEquals(((SourceParsorCommand)result.get(0)).getWhere(), "amount>=1000 AND currency='USD'");
    }

    @Test
    public void ignoreCommentsAndRegexForAllTypes() {
        String rawCommand = "# Charge source\n" +
                "SOURCE charges TYPE=payment FIELDS=(id,amount,currency) WHERE=amount>=1000 AND currency='USD';\n" +
                "# Large-charge rule\n" +
                "RULE flag_large ON charges WHEN charges.amount>5000 DO SET charges.flag='large';\n" +
                "# Query\n" +
                "QUERY q1 FROM flag_large SELECT charges.id,charges.flag ORDER BY charges.amount DESC LIMIT 10;\n";
        parsorService.fillProcessor();
        List<ParsorCommand> result = parsorService.parseStringToCommands(rawCommand);
        assertEquals(result.size(), 3);
        assertTrue(result.get(0) instanceof SourceParsorCommand);
        assertTrue(result.get(1) instanceof RuleParsorCommand);
        assertTrue(result.get(2) instanceof QueryParsorCommand);
        assertEquals(((SourceParsorCommand)result.get(0)).getId(),"charges");
        assertEquals(((SourceParsorCommand)result.get(0)).getType(),"payment");
        assertEquals(((SourceParsorCommand)result.get(0)).getFields().size(),3);
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("id"));
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("amount"));
        assertTrue(((SourceParsorCommand)result.get(0)).getFields().contains("currency"));
        assertEquals(((SourceParsorCommand)result.get(0)).getWhere(), "amount>=1000 AND currency='USD'");
    }

}

