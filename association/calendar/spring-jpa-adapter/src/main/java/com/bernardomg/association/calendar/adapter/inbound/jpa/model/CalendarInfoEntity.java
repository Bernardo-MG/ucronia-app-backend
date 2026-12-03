/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.calendar.adapter.inbound.jpa.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "CalendarInfo")
@Table(schema = "calendar", name = "calendar_info")
@Inheritance(strategy = InheritanceType.JOINED)
@EntityListeners(AuditingEntityListener.class)
public class CalendarInfoEntity implements Serializable {

    @Transient
    private static final long serialVersionUID = 4603617058960663867L;

    private static boolean sameDate(final CalendarDateEntity first, final CalendarDateEntity second) {
        return Objects.equals(first.getStart(), second.getStart()) && Objects.equals(first.getEnd(), second.getEnd());
    }

    @Embedded
    private AuditMetadata                        audit         = new AuditMetadata();

    @OneToMany(mappedBy = "calendarInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("start, end ASC")
    private final Collection<CalendarDateEntity> calendarDates = new ArrayList<>();

    @Column(name = "description", length = 200)
    private String                               description;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long                                 id;

    @Column(name = "image", length = 200)
    private String                               image;

    @Column(name = "location", length = 200)
    private String                               location;

    @Column(name = "number", nullable = false, unique = true)
    private Long                                 number;

    @Embedded
    private CalendarInfoRecurrence               recurrence;

    @Column(name = "start_date")
    private Instant                              start;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_status_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_calendar_info_calendar_status"))
    private CalendarStatusEntity                 status;

    @Column(name = "title", length = 100)
    private String                               title;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(schema = "calendar", name = "calendar_info_types",
            joinColumns = @JoinColumn(name = "calendar_info_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "calendar_type_id", nullable = false))
    private Set<CalendarTypeEntity>              types;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_visibility_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_calendar_info_calendar_visibility"))
    private CalendarVisibilityEntity             visibility;

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof final CalendarInfoEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    public AuditMetadata getAudit() {
        return audit;
    }

    public Collection<CalendarDateEntity> getCalendarDates() {
        return calendarDates;
    }

    public String getDescription() {
        return description;
    }

    public Long getId() {
        return id;
    }

    public String getImage() {
        return image;
    }

    public String getLocation() {
        return location;
    }

    public Long getNumber() {
        return number;
    }

    public CalendarInfoRecurrence getRecurrence() {
        return recurrence;
    }

    public Instant getStart() {
        return start;
    }

    public CalendarStatusEntity getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public Set<CalendarTypeEntity> getTypes() {
        return types;
    }

    public CalendarVisibilityEntity getVisibility() {
        return visibility;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void setAudit(final AuditMetadata audit) {
        this.audit = audit;
    }

    public void setCalendarDates(final Collection<CalendarDateEntity> calendarDates) {
        // Retain existing occurrences when their dates have not changed.
        this.calendarDates.removeIf(existing -> {
            if (calendarDates.stream()
                .anyMatch(date -> sameDate(existing, date))) {
                return false;
            }
            existing.setCalendarInfo(null);
            return true;
        });

        for (final CalendarDateEntity date : calendarDates) {
            if (this.calendarDates.stream()
                .noneMatch(existing -> sameDate(existing, date))) {
                date.setCalendarInfo(this);
                this.calendarDates.add(date);
            }
        }
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setImage(final String image) {
        this.image = image;
    }

    public void setLocation(final String location) {
        this.location = location;
    }

    public void setNumber(final Long number) {
        this.number = number;
    }

    public void setRecurrence(final CalendarInfoRecurrence recurrence) {
        this.recurrence = recurrence;
    }

    public void setStart(final Instant start) {
        this.start = start;
    }

    public void setStatus(final CalendarStatusEntity status) {
        this.status = status;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setTypes(final Set<CalendarTypeEntity> types) {
        this.types = types;
    }

    public void setVisibility(final CalendarVisibilityEntity visibility) {
        this.visibility = visibility;
    }

    @Override
    public String toString() {
        return "CalendarInfoEntity [id=" + id + ", number=" + number + ", title=" + title + ", start=" + start
                + ", recurrence=" + recurrence + ", calendarDates=" + calendarDates + ", description=" + description
                + ", image=" + image + ", location=" + location + ", status=" + status + ", types=" + types
                + ", visibility=" + visibility + ", audit=" + audit + "]";
    }

}
