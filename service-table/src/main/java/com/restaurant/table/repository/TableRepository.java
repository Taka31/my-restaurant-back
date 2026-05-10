package com.restaurant.table.repository;

import com.restaurant.table.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {

    Optional<RestaurantTable> findByNumber(Integer number);

    boolean existsByNumber(Integer number);

    List<RestaurantTable> findByAvailable(boolean available);

    List<RestaurantTable> findByCapacityGreaterThanEqualAndAvailable(Integer capacity, boolean available);

    List<RestaurantTable> findByLocation(RestaurantTable.TableLocation location);
}
