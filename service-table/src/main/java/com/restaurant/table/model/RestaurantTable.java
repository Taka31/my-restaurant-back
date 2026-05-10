package com.restaurant.table.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "restaurant_tables")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotNull
    @Min(1)
    private Integer number;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @NotNull
    private TableLocation location;

    @Builder.Default
    private boolean available = true;

    public enum TableLocation {
        INTERIEUR, EXTERIEUR, TERRASSE, VIP
    }
}
