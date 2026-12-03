package com.team1.wine.dto;

import java.math.BigDecimal;

public class Profile {

    private final BigDecimal sweetness;
    private final BigDecimal acidity;
    private final BigDecimal body;
    private final BigDecimal tannin;
    private final Integer baseNoteCount;

    public Profile(BigDecimal sweetness, BigDecimal acidity, BigDecimal body, BigDecimal tannin,
                   Integer baseNoteCount) {
        this.sweetness = sweetness;
        this.acidity = acidity;
        this.body = body;
        this.tannin = tannin;
        this.baseNoteCount = baseNoteCount;
    }

    public BigDecimal getSweetness() {
        return sweetness;
    }

    public BigDecimal getAcidity() {
        return acidity;
    }

    public BigDecimal getBody() {
        return body;
    }

    public BigDecimal getTannin() {
        return tannin;
    }

    public Integer getBaseNoteCount() {
        return baseNoteCount;
    }
}
