package dangthanh.logistics_hub.service;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;// khai báo cloudinary



    //khởi tạo constructor
    public CloudinaryService(@Value("${cloudinary.cloud-name}") String cloudName,
                             @Value("${cloudinary.api-key}") String apiKey,
                             @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }


    //hàm upload ảnh lên cloudinary
    public String uploadFile(MultipartFile file) // MultipartFile là 1 interfacce dùng để đại dện cho 1 file đc gửi lên server thông qua http request such as jpg,png
    {
        try{
            Map<String,Object> result = cloudinary.uploader().upload(file.getBytes(),ObjectUtils.emptyMap());// uploader là đối tượng có chưcs năng upload ,đổi thành byte và không truyề thêm tuỳ chọn upload
            // dùng map để đựng kết quả khi gửi request bởi bị request có dạng key: value nên dùng map đựng ví dụ secure_url : dsjfnaiuhfgig
            return result.get("secure_url").toString(); // lấy phần url của ảnh để đưa vào sql server
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
