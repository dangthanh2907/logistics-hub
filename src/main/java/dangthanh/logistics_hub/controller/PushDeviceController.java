package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.entity.PushDevice;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.PushDeviceRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.security.Principal;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users/me/push-device")
@PreAuthorize("hasRole('SENDER')")
@RequiredArgsConstructor
public class PushDeviceController {
    private final PushDeviceRepository devices;
    private final UserRepository users;
    private static final Pattern TOKEN = Pattern.compile("(?:Expo|Exponent)PushToken\\[[A-Za-z0-9_-]+\\]");

    public record DeviceRequest(String expoPushToken) {
        String validatedToken() {
            if (expoPushToken == null || expoPushToken.length() > 255 || !TOKEN.matcher(expoPushToken).matches())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Expo push token");
            return expoPushToken;
        }
    }

    private User sender(Principal principal) {
        return users.findByPhoneNumber(principal.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void register(Principal principal, @RequestBody DeviceRequest body) {
        // Token là khóa chính: đăng nhập tài khoản khác trên cùng máy sẽ đổi chủ thiết bị.
        devices.save(new PushDevice(body.validatedToken(), sender(principal)));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void unregister(Principal principal, @RequestBody DeviceRequest body) {
        devices.unregister(body.validatedToken(), sender(principal).getUser_Id());
    }
}
