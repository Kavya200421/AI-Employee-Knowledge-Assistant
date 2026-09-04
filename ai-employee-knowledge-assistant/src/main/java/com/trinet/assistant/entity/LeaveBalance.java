package com.trinet.assistant.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "leave_balances")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true)
    private Long employeeId;

    @Column(name = "casual_leaves", nullable = false)
    private Integer casualLeaves;

    @Column(name = "sick_leaves", nullable = false)
    private Integer sickLeaves;

    @Column(name = "earned_leaves", nullable = false)
    private Integer earnedLeaves;

    public LeaveBalance() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public Integer getCasualLeaves() { return casualLeaves; }
    public void setCasualLeaves(Integer casualLeaves) { this.casualLeaves = casualLeaves; }

    public Integer getSickLeaves() { return sickLeaves; }
    public void setSickLeaves(Integer sickLeaves) { this.sickLeaves = sickLeaves; }

    public Integer getEarnedLeaves() { return earnedLeaves; }
    public void setEarnedLeaves(Integer earnedLeaves) { this.earnedLeaves = earnedLeaves; }
}
