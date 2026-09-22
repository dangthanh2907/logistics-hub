package dangthanh.logistics_hub.exception;


import dangthanh.logistics_hub.dto.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestControllerAdvice // khai báo hàm class này là 1 lưới lọc toàn bộ lỗi
public class GlobalExceptionHandler {
    @ExceptionHandler // hàm dưới đây sẽ tự động gọi khi mà trong springboot đưua ra một runtimeexception
    public ResponseEntity<ErrorResponseDTO> handRuntimeException (RuntimeException ex){
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .timestamp(currentTime)
                .build();
        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }


    // hàm lọc lỗi khoá lạc quan khi 2 driver bấm nhận đơn cùng 1 lúc
    @ExceptionHandler
    public  ResponseEntity<ErrorResponseDTO> handOptimisticLocking(ObjectOptimisticLockingFailureException ob){
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .statusCode(HttpStatus.CONFLICT.value())
                .message(ob.getMessage())
                .timestamp(currentTime)
                .build();
        return new ResponseEntity<>(errorResponseDTO,HttpStatus.CONFLICT);
    }
}
