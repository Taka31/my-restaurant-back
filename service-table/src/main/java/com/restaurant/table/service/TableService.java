package com.restaurant.table.service;

import com.restaurant.table.dto.TableRequest;
import com.restaurant.table.dto.TableResponse;
import com.restaurant.table.exception.ResourceNotFoundException;
import com.restaurant.table.model.RestaurantTable;
import com.restaurant.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableService {

    private final TableRepository tableRepository;

    public List<TableResponse> findAll() {
        return tableRepository.findAll().stream().map(TableResponse::from).toList();
    }

    public TableResponse findById(Long id) {
        return tableRepository.findById(id)
                .map(TableResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Table introuvable avec l'id : " + id));
    }

    public List<TableResponse> findByMinCapacity(Integer minCapacity) {
        return tableRepository.findByCapacityGreaterThanEqualAndAvailable(minCapacity, true)
                .stream().map(TableResponse::from).toList();
    }

    @Transactional
    public TableResponse create(TableRequest request) {
        if (tableRepository.existsByNumber(request.number())) {
            throw new IllegalArgumentException("Une table avec le numéro " + request.number() + " existe déjà");
        }
        RestaurantTable table = RestaurantTable.builder()
                .number(request.number())
                .capacity(request.capacity())
                .location(request.location())
                .available(request.available() != null ? request.available() : true)
                .build();
        return TableResponse.from(tableRepository.save(table));
    }

    @Transactional
    public TableResponse update(Long id, TableRequest request) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table introuvable avec l'id : " + id));

        if (!table.getNumber().equals(request.number()) && tableRepository.existsByNumber(request.number())) {
            throw new IllegalArgumentException("Une table avec le numéro " + request.number() + " existe déjà");
        }
        table.setNumber(request.number());
        table.setCapacity(request.capacity());
        table.setLocation(request.location());
        if (request.available() != null) {
            table.setAvailable(request.available());
        }
        return TableResponse.from(tableRepository.save(table));
    }

    @Transactional
    public void delete(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Table introuvable avec l'id : " + id);
        }
        tableRepository.deleteById(id);
    }
}
