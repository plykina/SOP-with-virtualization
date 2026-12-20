package org.example;

import org.example.messaging.AuditEventListener;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class AuditServiceApplicationTests {

    @MockBean
    AuditEventListener auditEventListener;

    @Test
    void contextLoads() {
    }
}
