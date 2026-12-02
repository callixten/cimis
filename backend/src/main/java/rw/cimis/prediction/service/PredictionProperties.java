package rw.cimis.prediction.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/** {@code app.progress.*}: the two knobs of the rule-based forecast. */
@ConfigurationProperties(prefix = "app.progress")
@Getter
@Setter
public class PredictionProperties {

    /** Pace = validated periods per teaching week over this many most recent teaching weeks. */
    private int paceWindowWeeks = 4;

    /** Fraction of the remaining weeks kept as a safety margin before AT_RISK. */
    private double atRiskMargin = 0.15;
}
