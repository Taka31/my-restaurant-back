package com.restaurant.reservation.client;

import com.restaurant.reservation.dto.TableDto;
import com.restaurant.reservation.exception.ServiceUnavailableException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TableClientFallback implements TableClient {

    @Override
    public TableDto getById(Long id) {
        throw new ServiceUnavailableException("Le service des tables est indisponible. Impossible de valider la table.");
    }

    @Override
    public List<TableDto> getAvailable(Integer convives) {
        throw new ServiceUnavailableException("Le service des tables est indisponible. Impossible de lister les tables disponibles.");
    }
}
