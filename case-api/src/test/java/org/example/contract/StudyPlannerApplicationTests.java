package org.example.contract;

import org.example.api.event.CaseEventPublisher;
import org.example.api.event.UserEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class StudyPlannerApplicationTests {

    @MockBean
    UserEventPublisher studentEventPublisher;

    @MockBean
    CaseEventPublisher courseEventPublisher;

    @Test
    void contextLoads() {
    }
}
