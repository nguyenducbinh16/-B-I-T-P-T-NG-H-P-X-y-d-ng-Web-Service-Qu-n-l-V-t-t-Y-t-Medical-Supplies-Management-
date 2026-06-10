package com.example.medical.service;

import com.example.medical.dto.SupplyDTO;
import com.example.medical.entity.*;
import com.example.medical.exception.BusinessException;
import com.example.medical.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyService {

    private final SupplyRepository supplyRepository;
    private final TransactionRepository transactionRepository;

    // Chức năng 1: Thêm mới vật tư
    @Transactional
    public Supply createSupply(SupplyDTO dto) {
        // Kiểm tra tên không được trống
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new BusinessException("Tên vật tư không được trống");
        }

        Supply supply = Supply.builder()
                .name(dto.getName())
                .specification(dto.getSpecification())
                .provider(dto.getProvider())
                .unit(dto.getUnit())
                .quantity(0)  // Mặc định = 0
                .build();

        Supply saved = supplyRepository.save(supply);
        log.info("Đã tạo mới vật tư: {} với ID: {}", saved.getName(), saved.getId());
        return saved;
    }

    // Chức năng 2: Cập nhật vật tư
    @Transactional
    public Supply updateSupply(Long id, SupplyDTO dto) {
        // Kiểm tra nếu client gửi id hoặc quantity
        if (dto.getId() != null) {
            log.warn("Client cố tình gửi trường id khi cập nhật");
            throw new BusinessException("Không được phép cập nhật trường id");
        }
        if (dto.getQuantity() != null) {
            log.warn("Client cố tình gửi trường quantity khi cập nhật");
            throw new BusinessException("Không được phép cập nhật trường quantity");
        }

        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy vật tư với ID: " + id));

        if (supply.getIsDeleted()) {
            throw new BusinessException("Vật tư đã bị xóa, không thể cập nhật");
        }

        // Chỉ cập nhật các trường được phép
        if (dto.getName() != null) supply.setName(dto.getName());
        if (dto.getSpecification() != null) supply.setSpecification(dto.getSpecification());
        if (dto.getProvider() != null) supply.setProvider(dto.getProvider());
        if (dto.getUnit() != null) supply.setUnit(dto.getUnit());

        return supplyRepository.save(supply);
    }

    // Chức năng 3: Xóa mềm
    @Transactional
    public void deleteSupply(Long id) {
        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("ID không tồn tại hoặc đã bị xóa"));

        if (supply.getIsDeleted()) {
            throw new BusinessException("ID không tồn tại hoặc đã bị xóa");
        }

        supply.setIsDeleted(true);
        supplyRepository.save(supply);
        log.info("Đã xóa mềm vật tư ID: {}", id);
    }

    // Chức năng 4: Hiển thị danh sách vật tư hiện có
    public List<Supply> getAllActiveSupplies() {
        List<Supply> supplies = supplyRepository.findByIsDeletedFalse();
        log.debug("Số lượng bản ghi vừa truy vấn được: {}", supplies.size());
        return supplies;
    }

    // Chức năng 5: Tìm kiếm theo tên
    public List<Supply> searchByName(String name) {
        List<Supply> result = supplyRepository.findByIsDeletedFalseAndNameContainingIgnoreCase(name);
        if (result.isEmpty()) {
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: {}", name);
        }
        return result;
    }

    // Chức năng 6: Xuất kho
    @Transactional
    public Supply exportSupply(Long id, Integer amount) {
        if (amount == null || amount <= 0) {
            throw new BusinessException("Số lượng xuất phải lớn hơn 0");
        }

        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy vật tư"));

        if (supply.getQuantity() < amount) {
            log.error("Thất bại khi xuất kho ID {}: Yêu cầu {}, hiện có {}",
                    id, amount, supply.getQuantity());
            throw new BusinessException("Số lượng tồn kho không đủ để xuất");
        }

        int oldQuantity = supply.getQuantity();
        supply.setQuantity(oldQuantity - amount);

        // Lưu giao dịch
        Transaction transaction = Transaction.builder()
                .supply(supply)
                .type(TransactionType.EXPORT)
                .amount(amount)
                .transactionDate(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);

        log.info("Xuất kho thành công ID {}: số lượng -{}, tồn cũ {}, tồn mới {}",
                id, amount, oldQuantity, supply.getQuantity());

        return supplyRepository.save(supply);
    }

    // Chức năng 7: Nhập kho
    @Transactional
    public Supply importSupply(Long id, Integer amount) {
        if (amount == null || amount <= 0) {
            throw new BusinessException("Số lượng nhập phải lớn hơn 0");
        }

        Supply supply = supplyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy vật tư"));

        int oldQuantity = supply.getQuantity();
        supply.setQuantity(oldQuantity + amount);

        // Lưu giao dịch
        Transaction transaction = Transaction.builder()
                .supply(supply)
                .type(TransactionType.IMPORT)
                .amount(amount)
                .transactionDate(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);

        import org.slf4j.LoggerFactory;
        private static final Logger historyLogger = LoggerFactory.getLogger("historyLogger");

        // Thay vì log.info, dùng:
        historyLogger.info("Nhập kho ID {}, số lượng +{}, tồn cũ {}", id, amount, oldQuantity);

        return supplyRepository.save(supply);
    }

    // Chức năng 8: Thống kê xuất kho trong ngày
    public List<Map<String, Object>> getDailyExportStatistics() {
        log.info("Bắt đầu thống kê xuất kho trong ngày");
        long startTime = System.currentTimeMillis();

        List<Object[]> results = transactionRepository.getDailyExportStatistics();
        List<Map<String, Object>> statistics = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", row[0]);
            item.put("name", row[1]);
            item.put("totalExported", row[2]);
            statistics.add(item);
        }

        long endTime = System.currentTimeMillis();
        log.info("Hoàn thành thống kê trong {} ms", (endTime - startTime));

        return statistics;
    }

    // Chức năng 9: Thống kê vật tư xuất kho nhiều nhất
    public Map<String, Object> getTopExportSupply() {
        List<Object[]> results = transactionRepository.getTopExportSupplies();

        if (results.isEmpty()) {
            throw new BusinessException("Chưa có dữ liệu giao dịch để thống kê");
        }

        Object[] top = results.get(0);
        Map<String, Object> result = new HashMap<>();
        result.put("topSupplyId", top[0]);
        result.put("topSupplyName", top[1]);
        result.put("totalExportQuantity", top[2]);

        return result;
    }
}