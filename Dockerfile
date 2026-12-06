# ✏️ MỚI (đợt 3): build 2 giai đoạn. Giai đoạn 1 dùng JDK để build jar, giai đoạn 2 chỉ dùng JRE nên image nhẹ hơn.
# FROM: chọn image nền. eclipse-temurin:17-jdk có Java 17 + công cụ biên dịch (khớp java.version=17 trong pom.xml)
# "AS build" đặt tên cho giai đoạn này để giai đoạn sau lấy file từ đây
FROM eclipse-temurin:17-jdk AS build
# WORKDIR: thư mục làm việc trong container, các lệnh sau chạy tại /app
WORKDIR /app
# Copy thư mục .mvn và mvnw/pom.xml TRƯỚC, chưa copy src.
# Lý do: Docker cache theo từng lớp; pom.xml ít đổi nên bước tải thư viện bên dưới được cache, build lần sau nhanh hơn
COPY .mvn .mvn
COPY mvnw pom.xml ./
# Bỏ ký tự xuống dòng kiểu Windows (CRLF) của mvnw, nếu không script không chạy được trên Linux
# chmod +x: cấp quyền chạy cho mvnw; dependency:go-offline: tải sẵn toàn bộ thư viện Maven (lớp được cache)
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q dependency:go-offline
# Giờ mới copy mã nguồn; sửa code chỉ làm lại từ bước này trở xuống
COPY src src
# Đóng gói ra file .jar trong /app/target. -DskipTests: bỏ qua test (test cần SQL Server thật nên không chạy được lúc build image)
RUN ./mvnw -q -DskipTests package

# Giai đoạn 2: image chạy thật. Chỉ dùng JRE (không có công cụ build) nên nhỏ và an toàn hơn
FROM eclipse-temurin:17-jre
WORKDIR /app
# Chỉ lấy file jar đã build từ giai đoạn "build", bỏ lại mã nguồn và thư viện build
COPY --from=build /app/target/*.jar app.jar
# EXPOSE chỉ là ghi chú cổng; cổng thật do biến PORT quyết định (xem server.port trong application.properties)
EXPOSE 8080
# Lệnh chạy khi container khởi động. Biến môi trường (DB_PASSWORD, JWT_SECRET...) được truyền vào lúc chạy, KHÔNG nằm trong image
ENTRYPOINT ["java", "-jar", "app.jar"]
