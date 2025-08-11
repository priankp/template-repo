package com.stripe.interview.service;

import com.stripe.interview.model.entity.parsor.ParsorCommand;
import com.stripe.interview.model.entity.parsor.RuleParsorCommand;
import com.stripe.interview.model.entity.parsor.SourceParsorCommand;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RuleCommandParsorProcessor implements CommandParsorProcessor {

    @Override
    public Optional<ParsorCommand> parseCommand(String rawCommand) {
        if (matchesCurrentPattern(rawCommand)) {
            return Optional.of(createCommand(rawCommand));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public boolean matchesCurrentPattern(String rawCommand) {
        return rawCommand.startsWith("RULE");
    }

    private RuleParsorCommand createCommand(String rawCommand) {
        Pattern pattern = Pattern.compile(
                "RULE ([A-Za-z0-9_]+) ON ([A-Za-z0-9]+) WHEN (.+) DO (.+);"
        );
        Matcher matcher = pattern.matcher(rawCommand);

        while(matcher.find()) {
            return new RuleParsorCommand(
                    matcher.group(1),
                    matcher.group(2),
                    matcher.group(3),
                    matcher.group(4)
            );
        }
        throw new RuntimeException("No Match found");
    }
}
//    RULE flag_large ON charges WHEN charges.amount>5000 DO SET charges.flag='large';
