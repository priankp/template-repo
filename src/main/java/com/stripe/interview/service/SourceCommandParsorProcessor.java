package com.stripe.interview.service;

import com.stripe.interview.model.entity.parsor.ParsorCommand;
import com.stripe.interview.model.entity.parsor.SourceParsorCommand;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SourceCommandParsorProcessor implements CommandParsorProcessor {

    @Override
    public Optional<ParsorCommand> parseCommand(String rawCommand) {
        if(matchesCurrentPattern(rawCommand)) {
            return Optional.of(createCommand(rawCommand));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public boolean matchesCurrentPattern(String rawCommand) {
        return rawCommand.startsWith("SOURCE");
    }

    private SourceParsorCommand createCommand(String rawCommand) {
        Pattern pattern = Pattern.compile(
                "SOURCE ([A-Za-z0-9]+) TYPE=([A-Za-z0-9]+) FIELDS=\\(([A-Za-z0-9,]+)\\) WHERE=(.+);"
        );
        Matcher matcher = pattern.matcher(rawCommand);

        while(matcher.find()) {
            return new SourceParsorCommand(
                    matcher.group(1),
                    matcher.group(2),
                    List.of(matcher.group(3).split(",")),
                    matcher.group(4)
            );
        }
        throw new RuntimeException("No Match found");
    }
}
//"SOURCE" <id> "TYPE" "=" <id> "FIELDS" "=" "(" <idList> ")" "WHERE" "=" <expr> ";"
//SOURCE charges TYPE=payment FIELDS=(id,amount,currency) WHERE=amount>=1000 AND currency='USD';