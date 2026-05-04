# Система Конструкторское Бюро

## Описание проекта
Веб-приложение для управления конструкторским бюро на Spring Boot + Hibernate. Система позволяет заказчикам создавать технические задания, конструкторам - регистрировать ТЗ, создавать проекты, формировать команды и выставлять счета.

---

## 1. ENTITY-КЛАССЫ

### 1.1 User (Пользователь)
**Таблица:** `users`

| Поле | Тип | Аннотации | Описание |
|------|-----|-----------|----------|
| id | Long | @Id, @GeneratedValue(IDENTITY) | Первичный ключ |
| username | String | @Column(nullable=false, unique=true) | Имя пользователя |
| password | String | @Column(nullable=false) | Пароль (хэш) |
| fullName | String | @Column(nullable=false) | ФИО |
| email | String | - | Email |
| phone | String | - | Телефон |
| role | Role (enum) | @Enumerated(STRING), @Column(nullable=false) | Роль |

**Связи:**
- OneToMany → ProjectTeam (команды проектов)
- OneToMany → TechnicalAssignment (ТЗ как заказчик)
- ManyToOne ← Project (как ведущий конструктор)
- ManyToOne ← Invoice (как заказчик)

---

### 1.2 TechnicalAssignment (Техническое задание)
**Таблица:** `technical_assignments`

| Поле | Тип | Аннотации | Описание |
|------|-----|-----------|----------|
| id | Long | @Id, @GeneratedValue(IDENTITY) | Первичный ключ |
| title | String | @Column(nullable=false) | Название ТЗ |
| description | String | @Column(length=2000) | Описание |
| numberOfFloors | Integer | - | Количество этажей |
| totalArea | Double | - | Общая площадь (м²) |
| buildingType | BuildingType (enum) | @Enumerated(STRING) | Тип здания |
| address | String | - | Адрес строительства |
| customerId | Long | @ManyToOne, @JoinColumn(nullable=false) | FK → users |
| status | TzStatus (enum) | @Enumerated(STRING), @Column(nullable=false) | Статус ТЗ |
| createdDate | LocalDateTime | - | Дата создания |
| registeredDate | LocalDateTime | - | Дата регистрации |

**Связи:**
- ManyToOne → User (заказчик)
- OneToOne → Project (проект по ТЗ)

**@PrePersist:** Автоматически устанавливает статус NEW и дату создания

---

### 1.3 Project (Проект)
**Таблица:** `projects`

| Поле | Тип | Аннотации | Описание |
|------|-----|-----------|----------|
| id | Long | @Id, @GeneratedValue(IDENTITY) | Первичный ключ |
| tzId | Long | @OneToOne(LAZY), @JoinColumn(unique=true, nullable=false) | FK → technical_assignments |
| leadConstructorId | Long | @ManyToOne(LAZY), @JoinColumn(nullable=false) | FK → users |
| designCost | Double | @Column(nullable=false) | Стоимость проектирования |
| constructionCost | Double | @Column(nullable=false) | Стоимость строительства |
| totalCost | Double | @Column(nullable=false) | Общая стоимость |
| status | ProjectStatus (enum) | @Enumerated(STRING), @Column(nullable=false) | Статус проекта |
| createdDate | LocalDateTime | - | Дата создания |

**Связи:**
- OneToOne → TechnicalAssignment
- ManyToOne → User (ведущий конструктор)
- OneToMany → ProjectTeam (cascade=ALL, orphanRemoval)
- OneToMany → Invoice

**@PrePersist:** Устанавливает статус CREATED, дату создания, вычисляет totalCost

**Паттерн Builder:** Вложенный класс для пошагового создания

---

### 1.4 ProjectTeam (Команда проекта)
**Таблица:** `project_teams`

| Поле | Тип | Аннотации | Описание |
|------|-----|-----------|----------|
| id | Long | @Id, @GeneratedValue(IDENTITY) | Первичный ключ |
| projectId | Long | @ManyToOne(LAZY), @JoinColumn(nullable=false) | FK → projects |
| constructorId | Long | @ManyToOne(LAZY), @JoinColumn(nullable=false) | FK → users |
| teamRole | TeamRole (enum) | @Enumerated(STRING), @Column(nullable=false) | Роль в команде |

**Связи:**
- ManyToOne → Project
- ManyToOne → User (конструктор)

---

### 1.5 Invoice (Счёт)
**Таблица:** `invoices`

| Поле | Тип | Аннотации | Описание |
|------|-----|-----------|----------|
| id | Long | @Id, @GeneratedValue(IDENTITY) | Первичный ключ |
| projectId | Long | @ManyToOne(LAZY), @JoinColumn(nullable=false) | FK → projects |
| customerId | Long | @ManyToOne(LAZY), @JoinColumn(nullable=false) | FK → users |
| amount | Double | @Column(nullable=false) | Сумма счёта |
| description | String | - | Описание |
| status | InvoiceStatus (enum) | @Enumerated(STRING), @Column(nullable=false) | Статус счёта |
| issuedDate | LocalDateTime | - | Дата выставления |
| paidDate | LocalDateTime | - | Дата оплаты |

**Связи:**
- ManyToOne → Project
- ManyToOne → User (заказчик)

**@PrePersist:** Устанавливает статус PENDING и дату выставления

---

### 1.6 ENUM-классы

| Enum | Значения |
|------|----------|
| **Role** | ADMIN, CUSTOMER, CONSTRUCTOR |
| **ProjectStatus** | CREATED, DESIGNING, COMPLETED |
| **TzStatus** | NEW, REGISTERED, IN_PROGRESS, COMPLETED, REJECTED |
| **InvoiceStatus** | PENDING, PAID, CANCELLED |
| **BuildingType** | RESIDENTIAL, COMMERCIAL, INDUSTRIAL, PUBLIC |
| **TeamRole** | LEAD, STRUCTURAL, ARCHITECTURAL, ELECTRICAL, PLUMBING, VENTILATION |

---

## 2. СТРУКТУРА БАЗЫ ДАННЫХ

### ER-Диаграмма

```
┌─────────────────┐       ┌──────────────────────┐       ┌─────────────────┐
│     users       │       │  technical_assignments│       │    projects     │
├─────────────────┤       ├──────────────────────┤       ├─────────────────┤
│ id (PK)         │◄──────│ customer_id (FK)     │       │ id (PK)         │
│ username        │       │ id (PK)              │◄──────│ tz_id (FK,UK)   │
│ password        │       │ title                │       │ lead_constructor│
│ fullName        │       │ description          │       │ design_cost     │
│ email           │       │ floors               │       │ construction_cost│
│ phone           │       │ area                 │       │ total_cost      │
│ role            │       │ building_type        │       │ status          │
└────────┬────────┘       │ address              │       │ created_date    │
         │                │ status               │       └────────┬────────┘
         │                │ created_date         │                │
         │                │ registered_date      │       ┌────────┴────────┐
         │                └──────────────────────┘       │  project_teams  │
         │                                               ├─────────────────┤
         │                ┌──────────────────────┐       │ id (PK)         │
         │                │      invoices        │       │ project_id (FK) │
         └───────────────►│ id (PK)              │       │ constructor_id  │
                          │ project_id (FK)      │       │ team_role       │
                          │ customer_id (FK)     │       └─────────────────┘
                          │ amount               │
                          │ description          │       ┌─────────────────┐
                          │ status               │       │    invoices     │
                          │ issued_date          │       ├─────────────────┤
                          │ paid_date            │       │ id (PK)         │
                          └──────────────────────┘       │ project_id (FK) │
                                                         │ customer_id (FK)│
                                                         │ amount          │
                                                         │ description     │
                                                         │ status          │
                                                         │ issued_date     │
                                                         │ paid_date       │
                                                         └─────────────────┘
```

### Таблицы БД (H2 Database)

| Таблица | Поля | Первичный ключ | Внешние ключи |
|---------|------|----------------|---------------|
| **users** | id, username, password, fullName, email, phone, role | id | - |
| **technical_assignments** | id, title, description, numberOfFloors, totalArea, buildingType, address, customer_id, status, createdDate, registeredDate | id | customer_id → users(id) |
| **projects** | id, tz_id, lead_constructor_id, designCost, constructionCost, totalCost, status, createdDate | id | tz_id → technical_assignments(id), lead_constructor_id → users(id) |
| **project_teams** | id, project_id, constructor_id, teamRole | id | project_id → projects(id), constructor_id → users(id) |
| **invoices** | id, project_id, customer_id, amount, description, status, issuedDate, paidDate | id | project_id → projects(id), customer_id → users(id) |

---

## 3. АРХИТЕКТУРА ПРИЛОЖЕНИЯ

### Структура пакетов

```
org.example/
├── ConstructionBureauApplication.java    # Главный класс приложения
├── config/
│   ├── SecurityConfig.java               # Конфигурация Spring Security
│   ├── DataInitializer.java              # Инициализация тестовых данных
│   └── I18nConfig.java                   # Интернационализация
├── controller/
│   ├── DashboardController.java          # Главная страница
│   ├── AuthController.java               # Регистрация/вход
│   ├── AdminController.java              # Админ-панель
│   ├── CustomerController.java           # Личный кабинет заказчика
│   └── ConstructorController.java        # Рабочее место конструктора
├── model/                                # Entity-классы и enums
├── repository/                           # JPA Repository интерфейсы
├── service/
│   ├── UserService.java
│   ├── ProjectService.java
│   ├── TechnicalAssignmentService.java
│   ├── InvoiceService.java
│   ├── ProjectTeamService.java
│   ├── CustomUserDetailsService.java
│   ├── state/                            # State Machine (State pattern)
│   │   ├── TzStateMachine.java
│   │   └── ProjectStateMachine.java
│   ├── command/                          # Command pattern
│   │   ├── TzCommand.java
│   │   ├── RegisterTzCommand.java
│   │   └── RejectTzCommand.java
│   ├── pricing/                          # Strategy + Factory patterns
│   │   ├── CostStrategy.java
│   │   ├── CostStrategyFactory.java
│   │   ├── ResidentialCostStrategy.java
│   │   ├── CommercialCostStrategy.java
│   │   ├── IndustrialCostStrategy.java
│   │   ├── PublicCostStrategy.java
│   │   └── CostEstimate.java
│   └── event/                            # Observer pattern
│       ├── InvoiceEventListener.java
│       └── LoggingInvoiceListener.java
└── dto/                                  # Data Transfer Objects
```

---

### Контроллеры и REST-эндпоинты

#### 3.1 AuthController (`/`)
| Метод | Путь | Описание |
|-------|------|----------|
| GET | /login | Страница входа |
| GET | /register | Страница регистрации |
| POST | /register | Регистрация пользователя |

#### 3.2 DashboardController (`/`)
| Метод | Путь | Описание |
|-------|------|----------|
| GET | / | Перенаправление по роли |

#### 3.3 AdminController (`/admin`)
| Метод | Путь | Описание |
|-------|------|----------|
| GET | /admin/users | Список пользователей |
| GET | /admin/tz | Все технические задания |
| GET | /admin/projects | Все проекты |
| GET | /admin/projects/new | Форма создания проекта |
| POST | /admin/projects/new | Создание проекта |

#### 3.4 CustomerController (`/customer`)
| Метод | Путь | Описание |
|-------|------|----------|
| GET | /customer/tz | Мои ТЗ |
| GET | /customer/tz/new | Форма создания ТЗ |
| POST | /customer/tz/new | Создание ТЗ |
| GET | /customer/tz/{id} | Детали ТЗ |
| GET | /customer/invoices | Мои счета |
| POST | /customer/invoices/{id}/pay | Оплата счёта |

#### 3.5 ConstructorController (`/constructor`)
| Метод | Путь | Описание |
|-------|------|----------|
| GET | /constructor/tz | Новые ТЗ для регистрации |
| GET | /constructor/tz/{id} | Детали ТЗ |
| POST | /constructor/tz/{id}/register | Регистрация ТЗ |
| POST | /constructor/tz/{id}/reject | Отклонение ТЗ |
| GET | /constructor/projects | Мои проекты |
| GET | /constructor/projects/new | Форма создания проекта |
| POST | /constructor/projects/new | Создание проекта |
| GET | /constructor/projects/{id} | Детали проекта |
| POST | /constructor/projects/{id}/team/add | Добавить в команду |
| POST | /constructor/projects/{id}/team/{tid}/remove | Удалить из команды |
| POST | /constructor/projects/{id}/complete | Завершить проект |
| POST | /constructor/projects/{id}/design | Начать проектирование |
| GET | /constructor/invoices/new | Форма выставления счёта |
| POST | /constructor/invoices/new | Выставить счёт |

---

### Сервисы и методы

| Сервис | Основные методы |
|--------|-----------------|
| **UserService** | registerUser(), findByUsername(), findAll(), findByRole(), findById() |
| **ProjectService** | createProject(), findByConstructor(), findByTzId(), findById(), completeProject(), startDesigning() |
| **TechnicalAssignmentService** | create(), findByCustomer(), findNewTzs(), findRegisteredTzs(), findById(), registerTz(), rejectTz() |
| **InvoiceService** | createInvoice(), findByCustomer(), findByProject(), findById(), payInvoice(), cancelInvoice() |
| **ProjectTeamService** | addMember(), removeMember(), findByProject() |
| **CustomUserDetailsService** | loadUserByUsername() |

---

### Repository-интерфейсы

| Repository | Методы |
|------------|--------|
| **UserRepository** | findByUsername(), existsByUsername(), findByRole() |
| **ProjectRepository** | findByLeadConstructorIdOrderByCreatedDateDesc(), findByTechnicalAssignmentId(), findAllByOrderByCreatedDateDesc() |
| **TechnicalAssignmentRepository** | findByCustomerIdOrderByCreatedDateDesc(), findByStatusOrderByCreatedDateDesc(), findAllByOrderByCreatedDateDesc() |
| **InvoiceRepository** | findByCustomerIdOrderByIssuedDateDesc(), findByProjectIdOrderByIssuedDateDesc() |
| **ProjectTeamRepository** | findByProjectId(), existsByProjectIdAndConstructorId() |

---

## 4. ПАТТЕРНЫ ПРОЕКТИРОВАНИЯ GoF

### 4.1 Builder (Строитель)
**Где реализован:** `Project.Builder` (внутри класса Project)

**Как работает:**
```java
Project project = Project.builder()
    .technicalAssignment(tz)
    .leadConstructor(leadConstructor)
    .designCost(dto.getDesignCost())
    .constructionCost(dto.getConstructionCost())
    .build();
```

**Преимущества:** Гарантирует создание валидного объекта с обязательными полями, инкапсулирует логику построения.

---

### 4.2 State (Состояние)
**Где реализован:** `TzStateMachine`, `ProjectStateMachine`

**Как работает:**
```java
// TzStateMachine определяет допустимые переходы
allowed.put(TzStatus.NEW, EnumSet.of(REGISTERED, REJECTED));
allowed.put(REGISTERED, EnumSet.of(IN_PROGRESS, REJECTED));
allowed.put(IN_PROGRESS, EnumSet.of(COMPLETED));

// Проверка перехода
stateMachine.validate(currentStatus, newStatus);
```

**Диаграмма состояний ТЗ:**
```
NEW ──► REGISTERED ──► IN_PROGRESS ──► COMPLETED
 │                              ▲
 └────────► REJECTED ◄─────────┘
```

**Диаграмма состояний Проекта:**
```
CREATED ──► DESIGNING ──► COMPLETED
```

---

### 4.3 Command (Команда)
**Где реализован:** `TzCommand`, `RegisterTzCommand`, `RejectTzCommand`

**Как работает:**
```java
// Интерфейс команды
public interface TzCommand {
    void execute();
}

// Конкретная команда
public class RegisterTzCommand implements TzCommand {
    private final TechnicalAssignmentService service;
    private final Long tzId;
    
    public void execute() {
        service.registerTz(tzId);
    }
}

// Использование в контроллере
TzCommand cmd = new RegisterTzCommand(tzService, id);
cmd.execute();
```

**Преимущества:** Инкапсуляция запросов, возможность отмены/логирования, разделение вызова и исполнения.

---

### 4.4 Strategy + Factory Method (Стратегия + Фабричный метод)
**Где реализован:** `CostStrategy`, `CostStrategyFactory`, конкретные стратегии

**Как работает:**
```java
// Интерфейс стратегии
public interface CostStrategy {
    BuildingType supportedType();
    CostEstimate calculate(TechnicalAssignment tz);
}

// Фабрика выбирает стратегию
@Component
public class CostStrategyFactory {
    private final Map<BuildingType, CostStrategy> registry;
    
    public CostEstimate estimate(TechnicalAssignment tz) {
        return forType(tz.getBuildingType()).calculate(tz);
    }
}

// Конкретная стратегия
@Component
public class ResidentialCostStrategy implements CostStrategy {
    public CostEstimate calculate(TechnicalAssignment tz) {
        double construction = area * 50_000 * floorMultiplier;
        double design = construction * 0.08;
        return new CostEstimate(design, construction);
    }
}
```

**Стратегии:**
- `ResidentialCostStrategy` — жилые здания (50 тыс./м², 8% на проектирование)
- `CommercialCostStrategy` — коммерческие (75 тыс./м², 10%)
- `IndustrialCostStrategy` — промышленные (60 тыс./м², 12%)
- `PublicCostStrategy` — общественные (65 тыс./м², 11%)

---

### 4.5 Observer (Наблюдатель)
**Где реализован:** `InvoiceEventListener`, `LoggingInvoiceListener`, `InvoiceService`

**Как работает:**
```java
// Интерфейс наблюдателя
public interface InvoiceEventListener {
    void onInvoicePaid(Invoice invoice);
    void onInvoiceCreated(Invoice invoice);
}

// Субъект рассылает уведомления
@Service
public class InvoiceService {
    private final List<InvoiceEventListener> listeners;
    
    public Invoice createInvoice(...) {
        Invoice saved = invoiceRepository.save(invoice);
        listeners.forEach(l -> l.onInvoiceCreated(saved));
        return saved;
    }
}

// Конкретный наблюдатель
@Component
public class LoggingInvoiceListener implements InvoiceEventListener {
    public void onInvoicePaid(Invoice invoice) {
        log.info("Счёт #{} оплачен", invoice.getId());
    }
}
```

---

## 5. ТЕХНОЛОГИЧЕСКИЙ СТЕК

| Компонент | Версия/Технология |
|-----------|-------------------|
| **Spring Boot** | 3.4.4 |
| **Spring Framework** | 6.x (в составе Boot 3.4.4) |
| **Hibernate/JPA** | Hibernate 6.x (через spring-boot-starter-data-jpa) |
| **Jakarta Persistence** | Jakarta EE 9+ (jakarta.persistence.*) |
| **СУБД** | H2 Database (встроенная, файл ./data/constructiondb) |
| **Система сборки** | Gradle Kotlin DSL (build.gradle.kts) |
| **Java** | 21 (toolchain) |
| **UI-технологии** | Thymeleaf + Spring Security Tags |
| **Пул соединений** | HikariCP (по умолчанию в Spring Boot) |
| **Безопасность** | Spring Security 6.x + BCrypt |
| **Валидация** | Hibernate Validator (spring-boot-starter-validation) |
| **DevTools** | spring-boot-devtools (hot reload) |

---

## 6. БИЗНЕС-ЛОГИКА

### 6.1 Управление проектами и изделиями

**Жизненный цикл:**
1. Заказчик создаёт Техническое Задание (ТЗ) → статус NEW
2. Конструктор просматривает новые ТЗ, регистрирует или отклоняет
3. При регистрации → статус REGISTERED
4. Создаётся Проект с расчётом стоимости через Strategy
5. Проект переходит в DESIGNING → COMPLETED

**Алгоритм создания проекта:**
```java
@Transactional
public Project createProject(ProjectCreateDto dto, User leadConstructor) {
    // 1. Проверяем существование проекта для ТЗ
    if (projectRepository.findByTechnicalAssignmentId(tz.getId()).isPresent()) {
        throw new IllegalArgumentException("Проект уже существует");
    }
    
    // 2. Создаём через Builder
    Project project = Project.builder()
        .technicalAssignment(tz)
        .leadConstructor(leadConstructor)
        .designCost(dto.getDesignCost())
        .constructionCost(dto.getConstructionCost())
        .build();
    
    // 3. Сохраняем проект
    Project saved = projectRepository.save(project);
    
    // 4. Меняем статус ТЗ через State Machine
    tzStateMachine.validate(tz.getStatus(), TzStatus.IN_PROGRESS);
    tz.setStatus(TzStatus.IN_PROGRESS);
    
    return saved;
}
```

---

### 6.2 Создание и версионирование чертежей

*В текущей реализации функционал чертежей не реализован явно, но архитектура готова к расширению:*
- Entity Project может иметь OneToMany → Drawing
- Drawing может иметь version field для версионирования
- State машина может управлять статусами чертежей

---

### 6.3 Назначение задач инженерам

**Механизм команд проекта:**
```java
@Transactional
public ProjectTeam addMember(Project project, User constructor, TeamRole teamRole) {
    // Проверка на дубликат
    if (teamRepository.existsByProjectIdAndConstructorId(...)) {
        throw new IllegalArgumentException("Уже в команде");
    }
    
    ProjectTeam member = new ProjectTeam();
    member.setProject(project);
    member.setConstructor(constructor);
    member.setTeamRole(teamRole);
    
    return teamRepository.save(member);
}
```

**Роли в команде:** LEAD, STRUCTURAL, ARCHITECTURAL, ELECTRICAL, PLUMBING, VENTILATION

---

### 6.4 Управление спецификациями

*Функционал спецификаций готов к реализации через:*
- Entity Specification с связью ManyToOne → Project
- Поля: name, quantity, material, partNumber
- Cascade операции при изменении проекта

---

### 6.5 Учёт деталей и материалов

*Архитектура поддерживает расширение:*
- Entity Part/Material с полями: name, cost, supplier, quantity
- Связь ManyToMany с Project через спецификации

---

### 6.6 Согласование документации

**Реализовано через:**
1. State Machine для ТЗ и Проектов
2. Команды для действий согласования
3. События (Observer) для уведомлений

**Процесс согласования:**
```
ТЗ: NEW → REGISTERED → IN_PROGRESS → COMPLETED
                    ↓
              (может быть REJECTED)

Проект: CREATED → DESIGNING → COMPLETED
```

---

### 6.7 Работа с сессиями

**Механизмы:**
- Spring Security сессионная аутентификация
- Cookie-based locale resolver (APP_LOCALE, 365 дней)
- Principal injection в контроллеры для получения текущего пользователя

```java
private User getCurrentUser(Principal principal) {
    return userService.findByUsername(principal.getName()).orElseThrow();
}
```

---

### 6.8 Фильтры и валидация

**Spring Security фильтры:**
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/register", "/css/**", "/h2-console/**").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/customer/**").hasRole("CUSTOMER")
    .requestMatchers("/constructor/**").hasRole("CONSTRUCTOR")
    .anyRequest().authenticated()
)
```

**Bean Validation (@Valid):**
```java
@PostMapping("/tz/new")
public String createTz(@Valid @ModelAttribute("tz") TzCreateDto dto,
                       BindingResult result, ...) {
    if (result.hasErrors()) {
        // Возврат на форму с ошибками
    }
}
```

**Примеры валидаторов:**
- `@NotBlank`, `@Size`, `@NotNull`, `@Positive`, `@Min`, `@Max`

---

## 7. ПРИМЕРЫ КОДА

### 7.1 Ключевой Entity: Project

```java
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tz_id", nullable = false, unique = true)
    private TechnicalAssignment technicalAssignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_constructor_id", nullable = false)
    private User leadConstructor;

    @Column(nullable = false)
    private Double designCost;

    @Column(nullable = false)
    private Double constructionCost;

    @Column(nullable = false)
    private Double totalCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    private LocalDateTime createdDate;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectTeam> teamMembers = new ArrayList<>();

    @OneToMany(mappedBy = "project")
    private List<Invoice> invoices = new ArrayList<>();

    @PrePersist
    void onCreate() {
        this.createdDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = ProjectStatus.CREATED;
        }
        this.totalCost = (designCost != null ? designCost : 0) + 
                         (constructionCost != null ? constructionCost : 0);
    }

    // Паттерн Builder
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private TechnicalAssignment technicalAssignment;
        private User leadConstructor;
        private Double designCost;
        private Double constructionCost;

        public Builder technicalAssignment(TechnicalAssignment tz) {
            this.technicalAssignment = tz;
            return this;
        }

        public Builder leadConstructor(User constructor) {
            this.leadConstructor = constructor;
            return this;
        }

        public Builder designCost(Double designCost) {
            this.designCost = designCost;
            return this;
        }

        public Builder constructionCost(Double constructionCost) {
            this.constructionCost = constructionCost;
            return this;
        }

        public Project build() {
            if (technicalAssignment == null || leadConstructor == null
                    || designCost == null || constructionCost == null) {
                throw new IllegalStateException("Не заполнены обязательные поля");
            }
            Project p = new Project();
            p.technicalAssignment = technicalAssignment;
            p.leadConstructor = leadConstructor;
            p.designCost = designCost;
            p.constructionCost = constructionCost;
            p.totalCost = designCost + constructionCost;
            return p;
        }
    }
}
```

---

### 7.2 Контроллер: ConstructorController (фрагмент)

```java
@Controller
@RequestMapping("/constructor")
public class ConstructorController {

    private final TechnicalAssignmentService tzService;
    private final ProjectService projectService;
    private final InvoiceService invoiceService;
    private final ProjectTeamService teamService;
    private final CostStrategyFactory costStrategyFactory;

    @GetMapping("/tz/{id}")
    public String tzDetail(@PathVariable Long id, Model model) {
        TechnicalAssignment tz = tzService.findById(id).orElse(null);
        model.addAttribute("tz", tz);
        projectService.findByTzId(id).ifPresent(p -> model.addAttribute("project", p));
        return "constructor/tz-detail";
    }

    @PostMapping("/tz/{id}/register")
    public String registerTz(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        TzCommand cmd = new RegisterTzCommand(tzService, id);
        try {
            cmd.execute();
            redirectAttributes.addFlashAttribute("successMessage", "ТЗ зарегистрировано!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/constructor/tz/" + id;
    }

    @GetMapping("/projects/new")
    public String projectNewForm(@RequestParam Long tzId, Model model) {
        TechnicalAssignment tz = tzService.findById(tzId).orElse(null);
        // Расчёт стоимости через Factory + Strategy
        CostEstimate ce = costStrategyFactory.estimate(tz);
        
        ProjectCreateDto dto = new ProjectCreateDto();
        dto.setTzId(tzId);
        dto.setDesignCost(ce.designCost());
        dto.setConstructionCost(ce.constructionCost());
        
        model.addAttribute("project", dto);
        model.addAttribute("tz", tz);
        return "constructor/project-new";
    }

    @PostMapping("/projects/new")
    public String createProject(@Valid @ModelAttribute ProjectCreateDto dto,
                                BindingResult result,
                                Principal principal) {
        if (result.hasErrors()) {
            return "constructor/project-new";
        }
        User constructor = getCurrentUser(principal);
        Project project = projectService.createProject(dto, constructor);
        return "redirect:/constructor/projects/" + project.getId();
    }
}
```

---

### 7.3 Сервис: ProjectService

```java
@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TechnicalAssignmentRepository tzRepository;
    private final ProjectStateMachine projectStateMachine;
    private final TzStateMachine tzStateMachine;

    @Transactional
    public Project createProject(ProjectCreateDto dto, User leadConstructor) {
        TechnicalAssignment tz = tzRepository.findById(dto.getTzId())
            .orElseThrow();

        // Проверка на дубликат
        if (projectRepository.findByTechnicalAssignmentId(tz.getId()).isPresent()) {
            throw new IllegalArgumentException("Проект для этого ТЗ уже существует");
        }

        // Создание через Builder
        Project project = Project.builder()
            .technicalAssignment(tz)
            .leadConstructor(leadConstructor)
            .designCost(dto.getDesignCost())
            .constructionCost(dto.getConstructionCost())
            .build();

        Project saved = projectRepository.save(project);

        // Перевод ТЗ в статус IN_PROGRESS через State Machine
        tzStateMachine.validate(tz.getStatus(), TzStatus.IN_PROGRESS);
        tz.setStatus(TzStatus.IN_PROGRESS);
        tzRepository.save(tz);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Project> findByConstructor(Long constructorId) {
        return projectRepository.findByLeadConstructorIdOrderByCreatedDateDesc(constructorId);
    }

    public void completeProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        
        // Проверка перехода состояния
        projectStateMachine.validate(project.getStatus(), ProjectStatus.COMPLETED);
        project.setStatus(ProjectStatus.COMPLETED);
        projectRepository.save(project);

        // Синхронизация статуса ТЗ
        TechnicalAssignment tz = project.getTechnicalAssignment();
        tzStateMachine.validate(tz.getStatus(), TzStatus.COMPLETED);
        tz.setStatus(TzStatus.COMPLETED);
        tzRepository.save(tz);
    }

    public void startDesigning(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        projectStateMachine.validate(project.getStatus(), ProjectStatus.DESIGNING);
        project.setStatus(ProjectStatus.DESIGNING);
        projectRepository.save(project);
    }
}
```

---

### 7.4 Конфигурация подключения к БД (application.properties)

```properties
spring.application.name=construction-bureau

# Подключение к H2 (файловая база)
spring.datasource.url=jdbc:h2:file:./data/constructiondb;DB_CLOSE_ON_EXIT=FALSE;AUTO_RECONNECT=TRUE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Hibernate настройки
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Console для отладки
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Thymeleaf
spring.thymeleaf.cache=false

# Инициализация данных
spring.jpa.defer-datasource-initialization=true
```

---

## 8. ДИАГРАММЫ

### 8.1 Диаграмма классов (UML-подобная)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           MODEL LAYER                                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────┐         ┌──────────────────┐         ┌──────────────┐ │
│  │    User     │         │TechnicalAssignment│        │   Project    │ │
│  ├─────────────┤         ├──────────────────┤        ├──────────────┤ │
│  │ -id: Long   │◄────────│ -id: Long        │◄───────│ -id: Long    │ │
│  │ -username   │  1    * │ -title           │  1  1  │ -designCost  │ │
│  │ -password   │         │ -buildingType    │        │ -status      │ │
│  │ -role: Role │         │ -status: TzStatus│        │ +builder()   │ │
│  └──────┬──────┘         └──────────────────┘        └──────┬───────┘ │
│         │                     │                             │         │
│         │ 1                   │ 1                           │ 1       │
│         │ *                   │                             │ *       │
│  ┌──────▼──────┐         ┌────▼────────┐           ┌──────▼───────┐  │
│  │ ProjectTeam │         │             │           │   Invoice    │  │
│  ├─────────────┤         │             │           ├──────────────┤  │
│  │ -teamRole   │         │             │           │ -amount      │  │
│  └─────────────┘         │             │           └──────────────┘  │
│                          │             │                              │
│  ┌─────────────────────────────────────────────────────────────────┐  │
│  │                        ENUMS                                    │  │
│  │  Role, ProjectStatus, TzStatus, InvoiceStatus,                  │  │
│  │  BuildingType, TeamRole                                         │  │
│  └─────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                        SERVICE LAYER                                    │
├─────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────────────────────┐   │
│  │ProjectService│  │TzStateMachine│  │     CostStrategyFactory     │   │
│  │+createProj()│  │+validate()    │  │  +estimate(): CostEstimate  │   │
│  └─────────────┘  └──────────────┘  └──────────────┬──────────────┘   │
│                                                    │                   │
│                    ┌───────────────────────────────┼───────────────┐   │
│                    │                               │               │   │
│           ┌────────▼───────┐            ┌──────────▼─────┐ ┌──────▼──┐│
│           │CostStrategy    │            │ResidentialCS   │ │Commercial││
│           │+calculate()    │            │                │ │CS       ││
│           └────────────────┘            └────────────────┘ └─────────┘│
└─────────────────────────────────────────────────────────────────────────┘
```

---

### 8.2 ER-диаграмма базы данных

```mermaid
erDiagram
    USERS ||--o{ TECHNICAL_ASSIGNMENTS : creates
    USERS ||--o{ PROJECT_TEAMS : participates_in
    USERS ||--o{ INVOICES : pays
    
    TECHNICAL_ASSIGNMENTS ||--|| PROJECTS : has_one
    PROJECTS ||--o{ PROJECT_TEAMS : contains
    PROJECTS ||--o{ INVOICES : generates
    
    USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar full_name
        varchar email
        varchar phone
        enum role
    }
    
    TECHNICAL_ASSIGNMENTS {
        bigint id PK
        varchar title
        text description
        int number_of_floors
        double total_area
        enum building_type
        varchar address
        bigint customer_id FK
        enum status
        datetime created_date
        datetime registered_date
    }
    
    PROJECTS {
        bigint id PK
        bigint tz_id FK UK
        bigint lead_constructor_id FK
        double design_cost
        double construction_cost
        double total_cost
        enum status
        datetime created_date
    }
    
    PROJECT_TEAMS {
        bigint id PK
        bigint project_id FK
        bigint constructor_id FK
        enum team_role
    }
    
    INVOICES {
        bigint id PK
        bigint project_id FK
        bigint customer_id FK
        double amount
        varchar description
        enum status
        datetime issued_date
        datetime paid_date
    }
```

---

## Быстрый старт

### Требования
- Java 21+
- Gradle 8.x

### Запуск приложения
```bash
./gradlew bootRun
```

### Доступ к приложению
- Главная страница: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/constructiondb`
  - Username: `sa`
  - Password: (пустой)

### Тестовые учётные данные
- Admin: `admin` / `admin123`
- Constructor: `constructor` / `const123`
- Customer: `customer` / `cust123`

---

## Заключение

Проект представляет собой полноценную систему управления конструкторским бюро с:

✅ **5 entity-классами** со сложными связями  
✅ **6 enum-типами** для статусов и ролей  
✅ **5 контроллерами** с 25+ эндпоинтами  
✅ **7 сервисами** с бизнес-логикой  
✅ **5 репозиториями** с custom query методами  
✅ **5 паттернами GoF** (Builder, State, Command, Strategy, Factory, Observer)  
✅ **Spring Boot 3.4.4** с полной экосистемой  
✅ **H2 базой данных** с файловым хранением  
✅ **Thymeleaf шаблонами** для UI  
✅ **Spring Security** с ролевой моделью  
✅ **Валидацией** на уровне DTO  
✅ **I18n поддержкой** (русский/английский)
