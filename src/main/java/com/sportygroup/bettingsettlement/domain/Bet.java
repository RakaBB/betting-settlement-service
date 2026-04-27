package com.sportygroup.bettingsettlement.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bets")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String betId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String eventMarketId;

    /** The winner the user predicted when placing the bet. */
    @Column(nullable = false)
    private String eventWinnerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal betAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatus status;

    /** Optimistic lock — prevents concurrent double-settlement. */
    @Version
    private Long version;

    public Bet() {}

    public Bet(String betId, String userId, String eventId, String eventMarketId,
               String eventWinnerId, BigDecimal betAmount, BetStatus status) {
        this.betId = betId;
        this.userId = userId;
        this.eventId = eventId;
        this.eventMarketId = eventMarketId;
        this.eventWinnerId = eventWinnerId;
        this.betAmount = betAmount;
        this.status = status;
    }

    public Long getId()              { return id; }
    public String getBetId()         { return betId; }
    public String getUserId()        { return userId; }
    public String getEventId()       { return eventId; }
    public String getEventMarketId() { return eventMarketId; }
    public String getEventWinnerId() { return eventWinnerId; }
    public BigDecimal getBetAmount() { return betAmount; }
    public BetStatus getStatus()     { return status; }
    public Long getVersion()         { return version; }

    public void setStatus(BetStatus status) { this.status = status; }
}
