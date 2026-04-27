package com.sportygroup.bettingsettlement.service;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import com.sportygroup.bettingsettlement.messaging.rocketmq.BetSettlementRocketProducer;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import com.sportygroup.bettingsettlement.repository.ProcessedEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetMatchingServiceTest {

    @Mock private BetRepository betRepository;
    @Mock private ProcessedEventRepository processedEventRepository;
    @Mock private BetSettlementRocketProducer rocketProducer;

    @InjectMocks
    private BetMatchingService betMatchingService;

    private static final EventOutcomeMessage EVENT_100 =
        new EventOutcomeMessage("event-100", "Arsenal vs Chelsea", "team-arsenal");

    @Test
    void skipsAlreadyProcessedEvent() {
        when(processedEventRepository.existsByEventId("event-100")).thenReturn(true);

        betMatchingService.processEventOutcome(EVENT_100);

        verifyNoInteractions(betRepository, rocketProducer);
    }

    @Test
    void dispatchesCorrectSettlementMessagesForPendingBets() {
        when(processedEventRepository.existsByEventId("event-100")).thenReturn(false);
        when(betRepository.findByEventIdAndStatus("event-100", BetStatus.PENDING)).thenReturn(List.of(
            new Bet("bet-001", "user-1", "event-100", "market-1x2", "team-arsenal", new BigDecimal("50.00"), BetStatus.PENDING),
            new Bet("bet-002", "user-2", "event-100", "market-1x2", "team-chelsea", new BigDecimal("30.00"), BetStatus.PENDING)
        ));

        betMatchingService.processEventOutcome(EVENT_100);

        ArgumentCaptor<BetSettlementMessage> captor = ArgumentCaptor.forClass(BetSettlementMessage.class);
        verify(rocketProducer, times(2)).send(captor.capture());

        List<BetSettlementMessage> messages = captor.getAllValues();
        assertThat(messages).anySatisfy(m -> {
            assertThat(m.getBetId()).isEqualTo("bet-001");
            assertThat(m.isWon()).isTrue();
            assertThat(m.getActualWinnerId()).isEqualTo("team-arsenal");
            assertThat(m.getSelectedWinnerId()).isEqualTo("team-arsenal");
        });
        assertThat(messages).anySatisfy(m -> {
            assertThat(m.getBetId()).isEqualTo("bet-002");
            assertThat(m.isWon()).isFalse();
            assertThat(m.getActualWinnerId()).isEqualTo("team-arsenal");
            assertThat(m.getSelectedWinnerId()).isEqualTo("team-chelsea");
        });
    }

    @Test
    void savesProcessedEventAfterDispatch() {
        when(processedEventRepository.existsByEventId("event-100")).thenReturn(false);
        when(betRepository.findByEventIdAndStatus("event-100", BetStatus.PENDING)).thenReturn(List.of());

        betMatchingService.processEventOutcome(EVENT_100);

        verify(processedEventRepository).save(any());
    }

    @Test
    void dispatchesNoMessagesWhenNoPendingBetsExist() {
        when(processedEventRepository.existsByEventId("event-100")).thenReturn(false);
        when(betRepository.findByEventIdAndStatus("event-100", BetStatus.PENDING)).thenReturn(List.of());

        betMatchingService.processEventOutcome(EVENT_100);

        verifyNoInteractions(rocketProducer);
    }
}
