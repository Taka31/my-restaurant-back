package com.restaurant.reservation.client;

import com.restaurant.reservation.dto.TableDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "service-table", fallback = TableClientFallback.class)
public interface TableClient {

    @GetMapping("/api/tables/{id}")
    TableDto getById(@PathVariable Long id);

    @GetMapping("/api/tables/disponibles")
    List<TableDto> getAvailable(@RequestParam Integer convives);
}
