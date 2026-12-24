
package com.bernardomg.association.guest.adapter.inbound.jpa.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;

import com.bernardomg.association.profile.adapter.inbound.jpa.model.ProfileEntity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "ReadGuest")
@Table(schema = "directory", name = "guests")
public class ReadGuestEntity implements Serializable {

    /**
     *
     */
    @Transient
    private static final long   serialVersionUID = 8139806507534262996L;

    @ElementCollection
    @CollectionTable(schema = "directory", name = "guest_games", joinColumns = @JoinColumn(name = "guest_id"))
    @Column(name = "date", nullable = false)
    private Collection<Instant> games            = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long                id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id", referencedColumnName = "id", insertable = false, updatable = false)
    private ProfileEntity       profile;

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof final ReadGuestEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    public Collection<Instant> getGames() {
        return games;
    }

    public Long getId() {
        return id;
    }

    public ProfileEntity getProfile() {
        return profile;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void setGames(final Collection<Instant> games) {
        this.games = games;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setProfile(final ProfileEntity profile) {
        this.profile = profile;
    }

    @Override
    public String toString() {
        return "ReadGuestEntity [id=" + id + ", games=" + games + ", profile=" + profile + "]";
    }

}
