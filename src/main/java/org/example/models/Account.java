package org.example.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="accounts")
@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal balance;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    private boolean active;

    private BigDecimal creditLimit = BigDecimal.ZERO;
    private BigDecimal creditUsed = BigDecimal.ZERO;
    private boolean isBonus = false;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

}
