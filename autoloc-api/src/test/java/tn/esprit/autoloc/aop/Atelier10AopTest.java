package tn.esprit.autoloc.aop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.dto.AgenceRequest;
import tn.esprit.autoloc.dto.AgenceResponse;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceService;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class Atelier10AopTest {

    @Autowired
    private IAgenceService agenceService;

    private ListAppender<ILoggingEvent> listAppender;
    private Logger aspectLogger;

    @BeforeEach
    void setUp() {
        aspectLogger = (Logger) LoggerFactory.getLogger(ServiceLoggingAspect.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        aspectLogger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        aspectLogger.detachAppender(listAppender);
    }

    @Test
    void aopAdvicesShouldLogBeforeAroundAfterReturningAndAfterOnServiceSuccess() {
        AgenceResponse created = agenceService.create(
                new AgenceRequest("AutoLoc Lac", "Tunis", "Rue du Lac", "71111222"));
        assertThat(created.idAgence()).isNotNull();

        List<String> messages = listAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();

        assertThat(messages).anyMatch(m -> m.contains("[AOP @Before]") && m.contains("AgenceServiceImpl.create()"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @Around]") && m.contains("exécutée en"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @AfterReturning]") && m.contains("AgenceServiceImpl.create()"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @After]") && m.contains("AgenceServiceImpl.create()"));
    }

    @Test
    void aopAdvicesShouldLogAfterThrowingAndAfterOnServiceException() {
        assertThatThrownBy(() -> agenceService.findById(999999L))
                .isInstanceOf(ResourceNotFoundException.class);

        List<String> messages = listAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();

        assertThat(messages).anyMatch(m -> m.contains("[AOP @Before]") && m.contains("AgenceServiceImpl.findById()"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @AfterThrowing]") && m.contains("ResourceNotFoundException"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @Around]") && m.contains("interrompue après"));
        assertThat(messages).anyMatch(m -> m.contains("[AOP @After]") && m.contains("AgenceServiceImpl.findById()"));
    }
}
