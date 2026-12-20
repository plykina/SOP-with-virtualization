package org.example.api.storage;

import org.example.contract.dto.enums.PositionEnum;
import org.example.contract.dto.enums.StatusDelaEnum;
import org.example.contract.dto.responses.CaseResponse;
import org.example.contract.dto.responses.UserResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {

    public final Map<Long, UserResponse> users = new ConcurrentHashMap<>();
    public final Map<Long, CaseResponse> cases = new ConcurrentHashMap<>();

    public final AtomicLong userSequence = new AtomicLong(0);
    public final AtomicLong caseSequence = new AtomicLong(0);

    @PostConstruct
    public void init() {
        UserResponse user1 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Елена")
                .lastName("Соколова")
                .fullName("Елена Соколова")
                .email("elena.sokolova@police.gov")
                .position(PositionEnum.INVESTIGATOR)
                .birthDate(LocalDate.of(1985, 3, 12))
                .accessibleCasesCount(2L)
                .build();

        UserResponse user2 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Дмитрий")
                .lastName("Волков")
                .fullName("Дмитрий Волков")
                .email("dmitry.volkov@police.gov")
                .position(PositionEnum.CASE_OFFICER)
                .birthDate(LocalDate.of(1978, 11, 5))
                .accessibleCasesCount(1L)
                .build();

        UserResponse user3 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Анна")
                .lastName("Морозова")
                .fullName("Анна Морозова")
                .email("anna.morozova@press.ru")
                .position(PositionEnum.JOURNALIST)
                .birthDate(LocalDate.of(1990, 7, 19))
                .accessibleCasesCount(0L)
                .build();

        UserResponse user4 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Игорь")
                .lastName("Степанов")
                .fullName("Игорь Степанов")
                .email("igor.stepanov@police.gov")
                .position(PositionEnum.POLICE_CHIEF)
                .birthDate(LocalDate.of(1972, 8, 30))
                .accessibleCasesCount(3L)
                .build();

        UserResponse user5 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Мария")
                .lastName("Кузнецова")
                .fullName("Мария Кузнецова")
                .email("maria.kuznetsova@citizen.ru")
                .position(PositionEnum.CITIZEN)
                .birthDate(LocalDate.of(2000, 1, 15))
                .accessibleCasesCount(0L)
                .build();

        UserResponse user6 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Павел")
                .lastName("Хромов")
                .fullName("Павел Хромов")
                .email("pavelX@citizen.ru")
                .position(PositionEnum.CITIZEN)
                .birthDate(LocalDate.of(2000, 7, 19))
                .accessibleCasesCount(0L)
                .build();

        UserResponse user7 = UserResponse.builder()
                .id(userSequence.incrementAndGet())
                .firstName("Илья")
                .lastName("Вавилов")
                .fullName("Илья Вавилова")
                .email("iluxatop@citizen.ru")
                .position(PositionEnum.CITIZEN)
                .birthDate(LocalDate.of(2005, 8, 5))
                .accessibleCasesCount(0L)
                .build();

        users.put(user1.getId(), user1);
        users.put(user2.getId(), user2);
        users.put(user3.getId(), user3);
        users.put(user4.getId(), user4);
        users.put(user5.getId(), user5);
        users.put(user6.getId(), user6);
        users.put(user7.getId(), user7);

        long caseId1 = caseSequence.incrementAndGet();
        cases.put(caseId1, CaseResponse.builder()
                .id(caseId1)
                .title("Кража велосипеда у дома 15 по ул. Лесной")
                .caseNumber("2025-001")
                .description("По заявлению гражданина Кузнецова о пропаже велосипеда 'Stels' чёрного цвета.")
                .securityLevel(0)
                .assignedTo(user1)
                .status(StatusDelaEnum.IN_PROGRESS)
                .createdAt(LocalDate.now().minusDays(3))
                .build());

        long caseId2 = caseSequence.incrementAndGet();
        cases.put(caseId2, CaseResponse.builder()
                .id(caseId2)
                .title("Мошенничество при продаже автомобиля")
                .caseNumber("2025-008")
                .description("Гражданин Сидоров продал автомобиль, после чего документы оказались поддельными.")
                .securityLevel(1)
                .assignedTo(user1)
                .status(StatusDelaEnum.IN_PROGRESS)
                .createdAt(LocalDate.now().minusDays(10))
                .build());

        long caseId3 = caseSequence.incrementAndGet();
        cases.put(caseId3, CaseResponse.builder()
                .id(caseId3)
                .title("Хранение наркотических средств в крупном размере")
                .caseNumber("2024-203")
                .description("В ходе обыска в квартире обнаружено 2 кг марихуаны.")
                .securityLevel(3)
                .assignedTo(user2)
                .status(StatusDelaEnum.CLOSED)
                .createdAt(LocalDate.now().minusMonths(2))
                .build());

        long caseId4 = caseSequence.incrementAndGet();
        cases.put(caseId4, CaseResponse.builder()
                .id(caseId4)
                .title("Нарушение правил дорожного движения с причинением тяжкого вреда")
                .caseNumber("2025-015")
                .description("Сбит пешеход на переходе, водитель скрылся.")
                .securityLevel(1)
                .assignedTo(user2)
                .status(StatusDelaEnum.IN_PROGRESS)
                .createdAt(LocalDate.now().minusDays(1))
                .build());

        long caseId5 = caseSequence.incrementAndGet();
        cases.put(caseId5, CaseResponse.builder()
                .id(caseId5)
                .title("Подделка документов")
                .caseNumber("2019-089")
                .description("Группа лиц изготавливала поддельные паспорта.")
                .securityLevel(2)
                .assignedTo(user4)
                .status(StatusDelaEnum.ARCHIVED)
                .createdAt(LocalDate.now().minusYears(2))
                .build());
    }
}
