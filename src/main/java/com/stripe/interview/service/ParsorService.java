package com.stripe.interview.service;

import com.stripe.interview.model.entity.parsor.ParsorCommand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class ParsorService {

    private List<CommandParsorProcessor> allCommandProcessor;

    public List<ParsorCommand> parseStringToCommands(String rawCommand) {
        List<String> rawCommandList = Arrays.stream(rawCommand.split("\n")).map(String::trim).collect(Collectors.toList());
        return parseCommand(rawCommandList);
    }

    private List<ParsorCommand> parseCommand(List<String> rawCommandList) {
        List<ParsorCommand> commands = new ArrayList<>();
        for (String rawCommand: rawCommandList) {
            if (rawCommand.charAt(0) != '#') {
                boolean commandParsed = false;
                for (CommandParsorProcessor commandProcessor: allCommandProcessor) {
                    Optional<ParsorCommand> optCommand = commandProcessor.parseCommand(rawCommand);
                    if (optCommand.isPresent()) {
                        commands.add(optCommand.get());
                        commandParsed = true;
                        break;
                    }
                 }
                if (!commandParsed) {
                    System.out.print("Cannot Parse this line, string:: " + rawCommand);
                }
            }
        }
        return commands;
    }

    public void fillProcessor() {
        allCommandProcessor = List.of(new SourceCommandParsorProcessor(), new RuleCommandParsorProcessor(), new QueryCommandParsorProcessor());
    }

}
