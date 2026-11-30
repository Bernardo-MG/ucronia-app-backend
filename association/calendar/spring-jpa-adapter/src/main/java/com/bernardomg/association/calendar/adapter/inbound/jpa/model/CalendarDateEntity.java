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
import java.util.Objects;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "CalendarDate")
@Table(schema = "calendar", name = "calendar_dates")
@EntityListeners(AuditingEntityListener.class)
public class CalendarDateEntity implements Serializable {

    @Transient
    private static final long  serialVersionUID = 370515764532595412L;

    @Embedded
    private AuditMetadata      audit            = new AuditMetadata();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_info_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_calendar_dates_calendar_info"))
    private CalendarInfoEntity calendarInfo;

    @Column(name = "end_date", nullable = false)
    private Instant            end;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long               id;

    @Column(name = "start_date", nullable = false)
    private Instant            start;

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof final CalendarDateEntity other)) {
            return false;
        }
        return (id != null) && Objects.equals(id, other.id);
    }

    public AuditMetadata getAudit() {
        return audit;
    }

    public CalendarInfoEntity getCalendarInfo() {
        return calendarInfo;
    }

    public Instant getEnd() {
        return end;
    }

    public Long getId() {
        return id;
    }

    public Instant getStart() {
        return start;
    }

    @Override
    public int hashCode() {
        return CalendarDateEntity.class.hashCode();
    }

    public void setAudit(final AuditMetadata audit) {
        this.audit = audit;
    }

    public void setCalendarInfo(final CalendarInfoEntity calendarInfo) {
        this.calendarInfo = calendarInfo;
    }

    public void setEnd(final Instant end) {
        this.end = end;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setStart(final Instant start) {
        this.start = start;
    }

    @Override
    public String toString() {
        return "CalendarEntity [id=" + id + ", start=" + start + ", end=" + end + "]";
    }

}
