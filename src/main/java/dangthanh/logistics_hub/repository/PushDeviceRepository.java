package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.PushDevice;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface PushDeviceRepository extends JpaRepository<PushDevice, String> {
    @Query("select d.expoPushToken from PushDevice d where d.sender.user_Id = :id")
    List<String> findTokensBySenderId(@Param("id") Long id);

    @Modifying
    @Query("delete from PushDevice d where d.expoPushToken = :token and d.sender.user_Id = :id")
    int unregister(@Param("token") String token, @Param("id") Long id);
}
