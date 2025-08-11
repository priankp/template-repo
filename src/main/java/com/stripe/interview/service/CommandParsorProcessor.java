package com.stripe.interview.service;

import com.stripe.interview.model.entity.parsor.ParsorCommand;

import java.util.Optional;

public interface CommandParsorProcessor {

    Optional<ParsorCommand> parseCommand(String rawCommand);

    boolean matchesCurrentPattern(String rawCommand);
}
