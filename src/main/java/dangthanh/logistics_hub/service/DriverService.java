package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverService {
    @Autowired
    private DriverRepository driverRepository;

    // hàm tạo driver
    public DriverProfile create_driver(DriverProfile driverProfile){
        return driverRepository.save(driverProfile);
    }

    // hàm lấy all driver
    public List<DriverProfile> getAll_driver(){
        return driverRepository.findAll();
    }


//    //hàm cập nhật driver
//    public DriverProfile update_driver(Long id, DriverProfile driverProfile){
//        DriverProfile existing = driverRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: "+ id));
//    }
}
