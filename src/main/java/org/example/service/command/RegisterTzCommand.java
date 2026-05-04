package org.example.service.command;

import org.example.service.TechnicalAssignmentService;

/** Команда «Зарегистрировать ТЗ». */
public class RegisterTzCommand implements TzCommand {

    private final TechnicalAssignmentService service;
    private final Long tzId;

    public RegisterTzCommand(TechnicalAssignmentService service, Long tzId) {
        this.service = service;
        this.tzId = tzId;
    }

    @Override
    public void execute() {
        service.registerTz(tzId);
    }
}
