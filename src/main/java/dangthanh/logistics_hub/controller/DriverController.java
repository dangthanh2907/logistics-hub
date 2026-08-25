package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = "*")
public class DriverController {
    @Autowired
    private DriverService driverService;

    // hàm tạo một driver
    @PostMapping
    public DriverProfile create_driverProfile(@RequestBody DriverProfile driverProfile){
        return driverService.create_driver(driverProfile);
    }

    // hàm lấy all driver
    @GetMapping
    public List<DriverProfile> get_driverProfile(){
        return driverService.getAll_driver();
    }
}
