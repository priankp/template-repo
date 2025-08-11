package com.stripe.interview.service;

import com.stripe.interview.model.entity.parsor.ParsorCommand;
import com.stripe.interview.model.entity.parsor.QueryParsorCommand;
import com.stripe.interview.model.entity.parsor.SourceParsorCommand;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QueryCommandParsorProcessor implements CommandParsorProcessor {
    @Override
    public Optional<ParsorCommand> parseCommand(String rawCommand) {
        if (matchesCurrentPattern(rawCommand)) {
            return Optional.of(buildCommand(rawCommand));
        } else {
            return Optional.empty();
        }
    }

    //    QUERY q1 FROM flag_large SELECT charges.id,charges.flag ORDER BY charges.amount DESC LIMIT 10;
    private QueryParsorCommand buildCommand(String rawCommand) {
        Pattern pattern = Pattern.compile(
                "QUERY ([A-Za-z0-9]+) FROM ([A-Za-z0-9_]+) SELECT ([A-Za-z0-9,\\.]+) ORDER BY ([a-z\\.]+) (DESC|ASC) LIMIT (\\d+);"
        );
        Matcher matcher = pattern.matcher(rawCommand);

        while(matcher.find()) {
            return new QueryParsorCommand(
                    matcher.group(1),
                    matcher.group(2),
                    List.of(matcher.group(3).split(",")),
                    matcher.group(4),
                    matcher.group(5).trim().equals("ASC"),
                    Integer.parseInt(matcher.group(6))
            );
        }
        throw new RuntimeException("No Match found");
    }

//    private QueryParsorCommand buildCommand(String rawCommand) {
//        String[] commandComponents = rawCommand.split(" ", 12);
//
//        return new QueryParsorCommand(
//                commandComponents[1],
//                commandComponents[3],
//                List.of(commandComponents[5].split(",")),
//                commandComponents[8],
//                !commandComponents[9].equals("DESC"),
//                Integer.parseInt(commandComponents[11])
//        );
//    }

    @Override
    public boolean matchesCurrentPattern(String rawCommand) {
        return rawCommand.startsWith("QUERY");
    }
}
//    QUERY q1 FROM flag_large SELECT charges.id,charges.flag ORDER BY charges.amount DESC LIMIT 10;

//    private String id;
//    private String ruleId;
//    private List<String> select;
//    private String orderBy;
//    private boolean asc;
//    private int limit;