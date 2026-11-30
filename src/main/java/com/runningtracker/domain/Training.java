package com.runningtracker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * A recorded Training (REQ-F-4).
 *
 * <p>The Date is a calendar date with no time or timezone. Distance is stored as a whole number of
 * metres and Duration as a whole number of seconds, so Month totals and chart points can be summed
 * as integers (REQ-F-6, REQ-F-7). Every Training belongs to exactly one account and has its own
 * database identity.
 */
@Entity
@Table(name = "trainings")
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "training_date", nullable = false)
    private LocalDate date;

    @Column(name = "distance_metres", nullable = false)
    private int distanceMetres;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount owner;

    protected Training() {}

    /**
     * <p>The values are stored as supplied: the field validators run before this constructor, so it
     * performs no range check or normalisation.
     *
     * @param date the calendar date of the run
     * @param distanceMetres the Distance in whole metres
     * @param durationSeconds the Duration in whole seconds
     * @param owner the account the Training belongs to; must not be {@code null}
     */
    public Training(LocalDate date, int distanceMetres, int durationSeconds, UserAccount owner) {
        this.date = date;
        this.distanceMetres = distanceMetres;
        this.durationSeconds = durationSeconds;
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getDistanceMetres() {
        return distanceMetres;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public UserAccount getOwner() {
        return owner;
    }

    /**
     * <p>A new Date may move the Training to another Month; Month totals are derived from the
     * stored Date on every read, so no separate total has to be corrected. The values are expected
     * to have already passed the field validators.
     *
     * @param date the new calendar date of the run
     * @param distanceMetres the new Distance in whole metres
     * @param durationSeconds the new Duration in whole seconds
     */
    public void update(LocalDate date, int distanceMetres, int durationSeconds) {
        this.date = date;
        this.distanceMetres = distanceMetres;
        this.durationSeconds = durationSeconds;
    }
}
