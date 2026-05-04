package org.example.service;

import org.example.dto.TzCreateDto;
import org.example.model.TechnicalAssignment;
import org.example.model.TzStatus;
import org.example.model.User;
import org.example.repository.TechnicalAssignmentRepository;
import org.example.service.state.TzStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Сервис управления Техническими заданиями.
 * Отвечает за создание ТЗ заказчиком и переходы по статусам, выполняемые конструктором.
 * Допустимость переходов проверяется через {@link TzStateMachine} (шаблон State).
 */
@Service
@Transactional
public class TechnicalAssignmentService {

    private final TechnicalAssignmentRepository tzRepository;
    private final TzStateMachine stateMachine;

    public TechnicalAssignmentService(TechnicalAssignmentRepository tzRepository,
                                      TzStateMachine stateMachine) {
        this.tzRepository = tzRepository;
        this.stateMachine = stateMachine;
    }

    public TechnicalAssignment create(TzCreateDto dto, User customer) {
        TechnicalAssignment tz = new TechnicalAssignment();
        tz.setTitle(dto.getTitle());
        tz.setDescription(dto.getDescription());
        tz.setNumberOfFloors(dto.getNumberOfFloors());
        tz.setTotalArea(dto.getTotalArea());
        tz.setBuildingType(dto.getBuildingType());
        tz.setAddress(dto.getAddress());
        tz.setCustomer(customer);
        return tzRepository.save(tz);
    }

    @Transactional(readOnly = true)
    public List<TechnicalAssignment> findByCustomer(Long customerId) {
        return tzRepository.findByCustomerIdOrderByCreatedDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<TechnicalAssignment> findNewTzs() {
        return tzRepository.findByStatusOrderByCreatedDateDesc(TzStatus.NEW);
    }

    @Transactional(readOnly = true)
    public List<TechnicalAssignment> findRegisteredTzs() {
        return tzRepository.findByStatusOrderByCreatedDateDesc(TzStatus.REGISTERED);
    }

    @Transactional(readOnly = true)
    public List<TechnicalAssignment> findAll() {
        return tzRepository.findAllByOrderByCreatedDateDesc();
    }

    @Transactional(readOnly = true)
    public Optional<TechnicalAssignment> findById(Long id) {
        return tzRepository.findById(id);
    }

    /** Регистрация ТЗ конструктором. Переход NEW -> REGISTERED. */
    public void registerTz(Long tzId) {
        TechnicalAssignment tz = tzRepository.findById(tzId).orElseThrow();
        stateMachine.validate(tz.getStatus(), TzStatus.REGISTERED);
        tz.setStatus(TzStatus.REGISTERED);
        tz.setRegisteredDate(LocalDateTime.now());
        tzRepository.save(tz);
    }

    /** Отклонение ТЗ конструктором. Переход NEW -> REJECTED либо REGISTERED -> REJECTED. */
    public void rejectTz(Long tzId) {
        TechnicalAssignment tz = tzRepository.findById(tzId).orElseThrow();
        stateMachine.validate(tz.getStatus(), TzStatus.REJECTED);
        tz.setStatus(TzStatus.REJECTED);
        tzRepository.save(tz);
    }

    public void updateStatus(Long tzId, TzStatus status) {
        TechnicalAssignment tz = tzRepository.findById(tzId).orElseThrow();
        stateMachine.validate(tz.getStatus(), status);
        tz.setStatus(status);
        tzRepository.save(tz);
    }
}
