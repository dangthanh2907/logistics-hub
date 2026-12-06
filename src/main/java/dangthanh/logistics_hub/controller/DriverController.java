package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.dto.DriverEarningsDTO;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = "*")
public class DriverController {
    @Autowired
    private DriverService driverService;
//
//    // hàm tạo một driver
//    @PostMapping
//    public DriverProfile create_driverProfile(@RequestBody DriverProfile driverProfile){
//        return driverService.create_driver(driverProfile);
//    }
//
//    // hàm lấy all driver
//    @GetMapping
//    public List<DriverProfile> get_driverProfile(){
//        return driverService.getAll_driver();
//    }
    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/total_tk")
    public ResponseEntity<DriverEarningsDTO> get_total_money_and_sl(){
            return ResponseEntity.ok(driverService.getTotalmoney());
    }

    // ✏️ MỚI: bật/tắt trực ca, gọi PUT /api/drivers/status?online=true|false, trả về {"statusWork": "..."}
    // - @PreAuthorize("hasRole('DRIVER')"): chỉ user đăng nhập có vai trò DRIVER mới gọi được, vai trò khác bị từ chối (403).
    // - @PutMapping("/status"): PUT thường dùng để CẬP NHẬT dữ liệu đã có (ở đây là trạng thái tài xế).
    // - @RequestParam boolean online: lấy tham số trên URL sau dấu ? (ví dụ ?online=true) và đổi sang boolean.
    // - Online => AVAILABLE, offline => OFFLINE; đang BUSY (đang chạy đơn) thì không được đổi (xử lý trong DriverService).
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/status")
    public ResponseEntity<Map<String, String>> updateWorkStatus(@RequestParam boolean online){
        return ResponseEntity.ok(Map.of("statusWork", driverService.updateWorkStatus(online)));
    }

}
