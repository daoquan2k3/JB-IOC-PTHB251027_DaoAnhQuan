# FastShop Microservices

Hệ thống bán hàng thương mại điện tử **FastShop** sử dụng kiến trúc Microservices và được tự động hóa quy trình CI/CD.

## Cấu trúc dự án
- `api-gateway`: Cổng giao tiếp, định tuyến (Port 8080).
- `product-service`: Dịch vụ quản lý sản phẩm (Port 8081).
- `order-service`: Dịch vụ quản lý đơn đặt hàng (Port 8082).
- `docker-compose.yml`: File orchestration quản lý toàn bộ hệ thống bằng Docker.
- `.github/workflows/deploy.yml`: File cấu hình CI/CD trên GitHub Actions.

## Báo Cáo Kiến Trúc & Vận Hành

### Câu 1 (Docker & Multi-stage):
**Tại sao việc sử dụng Multi-stage build lại là tiêu chuẩn bắt buộc khi đóng gói container trên môi trường Production? So sánh sự khác biệt về dung lượng và bảo mật so với Dockerfile đơn tầng thông thường.**
- **Dung lượng**: Multi-stage build giúp loại bỏ các công cụ build (như JDK, Maven, Gradle) và mã nguồn ở môi trường runtime. Image cuối cùng chỉ chứa file binary/jar và JRE (môi trường chạy), giúp giảm dung lượng image từ hàng trăm MB xuống còn vài chục MB.
- **Bảo mật**: Nhờ việc tách biệt môi trường build và runtime, image cuối cùng không chứa các mã nguồn gốc, token hay credential dùng trong quá trình build, qua đó giảm thiểu bề mặt tấn công (attack surface) và tránh rò rỉ mã nguồn.

### Câu 2 (Service Scaling):
**Trong môi trường Docker Compose, nếu muốn mở rộng (scale-out) `order-service` lên 3 containers (`docker compose up --scale order-service=3`), hệ thống Gateway cần cấu hình thêm gì để phân tải (Load Balancing) request đến 3 containers này?**
- Trong môi trường Docker Compose và Spring Cloud, thay vì trỏ trực tiếp url trong Gateway đến hostname `http://order-service:8082`, ta cần cấu hình Gateway kết hợp với Service Registry (như Eureka) hoặc cấu hình Gateway sử dụng giao thức `lb://` (Load Balancer).
- Cụ thể: Sửa `uri: http://order-service:8082` thành `uri: lb://order-service`. 
- Khi đó Spring Cloud LoadBalancer tích hợp trong Gateway sẽ tự động phát hiện và phân tải (Round Robin) các request tới 3 container đang chạy của `order-service`.

### Câu 3 (CI/CD Failure & Rollback):
**Trong quy trình CI/CD thực tế, nếu giai đoạn `test` hoặc `docker-build` bị lỗi (Failed), pipeline sẽ xử lý như thế nào và cơ chế đảm bảo an toàn cho môi trường Production ra sao?**
- **Xử lý khi lỗi**: Pipeline sẽ ngay lập tức bị dừng (Fail-fast) và các stage tiếp theo (như `push` hay `deploy`) sẽ không được thực thi. Điều này ngăn chặn việc đưa code lỗi hoặc image lỗi ra các môi trường tiếp theo. Cảnh báo sẽ được gửi cho đội ngũ phát triển (qua Email, Slack...).
- **Cơ chế đảm bảo an toàn Production (Rollback)**: 
  - Nếu lỗi xảy ra trước hoặc trong khi deploy, hệ thống giữ nguyên phiên bản cũ (Blue/Green Deployment hoặc Canary Release).
  - Nếu lỗi xảy ra sau khi deploy, cơ chế Rollback sẽ được kích hoạt bằng cách tự động (hoặc thủ công qua 1 click) trỏ lại tag version của Docker Image ổn định trước đó (previous stable tag), đảm bảo downtime gần như bằng không.
