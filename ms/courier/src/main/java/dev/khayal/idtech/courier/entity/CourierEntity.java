package dev.khayal.idtech.courier.entity;

import dev.khayal.idtech.courier.enums.CourierStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class CourierEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private CourierStatus status;
    private String name;

    public Long getId() { return id; }
    public CourierStatus getStatus() { return status; }
    public void setStatus(CourierStatus status) { this.status = status; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
