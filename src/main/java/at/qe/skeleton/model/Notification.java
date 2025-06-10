package at.qe.skeleton.model;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.sql.Timestamp;

@Entity
public class Notification implements Comparable<Notification>, Persistable<Long>, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private Timestamp timestamp;

    @ManyToOne(optional = false)
    private Userx actuator;

    @ManyToOne(optional = false)
    private Userx recipient;

    @Column(nullable = false)
    private boolean read;

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String message) {
        this.content = message;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public Userx getActuator() {
        return actuator;
    }

    public void setActuator(Userx actuator) {
        this.actuator = actuator;
    }

    public Userx getRecipient() {
        return recipient;
    }

    public void setRecipient(Userx recipient) {
        this.recipient = recipient;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }

    @Override
    public int compareTo(Notification o) {
        return this.id.compareTo(o.getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Notification notification)) {
            return false;
        }
        return id.equals(notification.id);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, content, timestamp, actuator, recipient, read);
    }
}
