package com.example.medical.controller;

import com.example.medical.dto.ApiResponse;
import com.example.medical.dto.SupplyDTO;
import com.example.medical.entity.Supply;
import com.example.medical.service.SupplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
@Slf4j
public class SupplyController {

    private final SupplyService supplyService;

    // Chức năng 1: POST /api/v1/supplies
    @PostMapping
    public ResponseEntity<ApiResponse<Supply>> createSupply(@Valid @RequestBody SupplyDTO supplyDTO) {
        Supply created = supplyService.createSupply(supplyDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(created));
    }

    // Chức năng 2: PUT /api/v1/supplies/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Supply>> updateSupply(
            @PathVariable Long id,
            @RequestBody SupplyDTO supplyDTO) {
        Supply updated = supplyService.updateSupply(id, supplyDTO);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    // Chức năng 3: DELETE /api/v1/supplies/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupply(@PathVariable Long id) {
        supplyService.deleteSupply(id);
        return ResponseEntity.noContent().build();
    }

    // Chức năng 4: GET /api/v1/supplies
    @GetMapping
    public ResponseEntity<ApiResponse<List<Supply>>> getAllSupplies() {
        List<Supply> supplies = supplyService.getAllActiveSupplies();
        return ResponseEntity.ok(ApiResponse.success(supplies));
    }

    // Chức năng 5: GET /api/v1/supplies/search?name=...
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Supply>>> searchSupplies(
            @RequestParam("name") String name) {
        List<Supply> supplies = supplyService.searchByName(name);
        return ResponseEntity.ok(ApiResponse.success(supplies));
    }

    // Chức năng 6: PATCH /api/v1/supplies/{id}/export
    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<Supply>> exportSupply(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer amount = body.get("amount");
        Supply updated = supplyService.exportSupply(id, amount);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    // Chức năng 7: PATCH /api/v1/supplies/{id}/import
    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<Supply>> importSupply(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer amount = body.get("amount");
        Supply updated = supplyService.importSupply(id, amount);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    // Chức năng 8: GET /api/v1/supplies/statistics/daily-export
    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDailyExport() {
        List<Map<String, Object>> statistics = supplyService.getDailyExportStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    // Chức năng 9: GET /api/v1/supplies/statistics/top-export
    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTopExport() {
        Map<String, Object> topSupply = supplyService.getTopExportSupply();
        return ResponseEntity.ok(ApiResponse.success(topSupply));
    }
}