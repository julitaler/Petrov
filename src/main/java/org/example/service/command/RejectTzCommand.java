package org.example.service.command;

import org.example.service.TechnicalAssignmentService;

/** Команда «Отклонить ТЗ». */
public class RejectTzCommand implements TzCommand {

    private final TechnicalAssignmentService service;
    private final Long tzId;

    public RejectTzCommand(TechnicalAssignmentService service, Long tzId) {
        this.service = service;
        this.tzId = tzId;
    }

    @Override
    public void execute() {
        service.rejectTz(tzId);
    }
}
