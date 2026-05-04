package org.example.service.command;

/**
 * Реализация шаблона GoF <b>Command</b>: инкапсулирует действие конструктора
 * над техническим заданием (регистрация, отклонение). Контроллер вместо
 * прямого вызова сервиса создаёт объект-команду и вызывает {@link #execute()}.
 */
public interface TzCommand {

    void execute();
}
