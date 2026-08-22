# KIỂM TRA THỰC HÀNH KẾT THÚC MÔN

<div align="center">

### KIỂM TRA THỰC HÀNH KẾT THÚC MÔN

## ĐỀ BÀI: DEVOPS THỰC CHIẾN VỚI MICROSERVICES (BE-105)

### THỜI GIAN: 180 phút

********************

</div>

### <u>Yêu cầu:</u>

* *Tạo github repository theo cú pháp : **[Tên lớp]_[Họ Tên]***
* *Ví dụ: **TSU-PTON-DEVOPS260428_NguyenVanA***
* *Sau khi hoàn thành, đẩy code lên github repo và nộp link cho người phụ trách*
* *Công nghệ sử dụng: **Java 17 (Spring Boot, Spring Cloud Gateway, Spring Cloud OpenFeign), Docker & Docker Compose, MySQL / PostgreSQL, CI/CD (GitHub Actions)***
* *IDE : **IntelliJ IDEA / VSCode / Docker Desktop / Postman***
* *Thực hành bài trong repository, tổ chức cấu trúc dự án và các file cấu hình Docker, CI/CD theo đúng yêu cầu đề bài.*


---

## I. BỐI CẢNH BÀI TOÁN KINH DOANH

Doanh nghiệp thương mại điện tử **FastShop** cần hiện đại hóa hệ thống bán hàng sang kiến trúc **Microservices** và tự động hóa toàn bộ quy trình kiểm thử, đóng gói Docker và CI/CD Pipeline sẵn sàng cho môi trường Production.

Hệ thống bao gồm 4 thành phần chính:
1.  **API Gateway (`api-gateway` — Port 8080)**: Cổng giao tiếp duy nhất cho Client, đảm nhiệm định tuyến request và ghi log tập trung.
2.  **Product Service (`product-service` — Port 8081)**: Quản lý thông tin sản phẩm và số lượng tồn kho (kèm Database riêng).
3.  **Order Service (`order-service` — Port 8082)**: Tiếp nhận đơn hàng, giao tiếp với Product Service để kiểm tra tồn kho và xác nhận tạo đơn (kèm Database riêng).
4.  **DevOps Pipeline & Orchestration**: Đóng gói toàn bộ hệ sinh thái bằng Docker, chạy đồng bộ qua Docker Compose và tự động hóa quy trình CI/CD.

```
       [ Client / Postman ]
                 │
                 ▼
     ┌───────────────────────┐
     │  API GATEWAY (:8080)  │ (Spring Cloud Gateway + Global Log Filter)
     └───────────┬───────────┘
                 │
       ┌─────────┴─────────┐
       ▼                   ▼
┌──────────────┐    ┌────────────────┐
│Order Service │    │Product Service │
│   (:8082)    │───►│   (:8081)      │ (Giao tiếp qua OpenFeign)
└──────┬───────┘    └──────┬─────────┘
       ▼                   ▼
┌──────────────┐    ┌────────────────┐
│  DB Orders   │    │ DB Products    │
└──────────────┘    └────────────────┘
```

---

## II. YÊU CẦU ĐỀ THI

---

###  TASK 1: XÂY DỰNG MICROSERVICES & API GATEWAY (30 ĐIỂM)

#### 1.1. Product Service (`product-service` — Port 8081)
* Khởi tạo CSDL bảng `products`: `id`, `name`, `price`, `stock_quantity`.
* Thêm dữ liệu mẫu khởi tạo khi ứng dụng chạy:
  * ID 1: `"Bàn phím cơ DareU"`, Price: `650000`, Stock: `15`
  * ID 2: `"Chuột Logitech G102"`, Price: `400000`, Stock: `0`
* Tạo API lấy thông tin sản phẩm theo mã:
  * **Endpoint:** `GET /api/products/{id}`
  * **Response mẫu (200 OK):**
    ```json
    {
      "id": 1,
      "name": "Bàn phím cơ DareU",
      "price": 650000,
      "stockQuantity": 15
    }
    ```
* Nếu không tìm thấy sản phẩm, trả về mã lỗi HTTP `404 Not Found`.

#### 1.2. Order Service (`order-service` — Port 8082)
* Khởi tạo CSDL bảng `orders`: `id`, `product_id`, `quantity`, `total_price`, `customer_name`, `status`.
* Tạo API đặt hàng:
  * **Endpoint:** `POST /api/orders`
  * **Request Body:**
    ```json
    {
      "productId": 1,
      "quantity": 2,
      "customerName": "Nguyen Van A"
    }
    ```
* **Nghiệp vụ (Business Logic):**
  * `order-service` sử dụng **Spring Cloud OpenFeign/Kafka/Redis** để gọi sang `product-service` kiểm tra:
    * Nếu sản phẩm không tồn tại hoặc `stockQuantity < quantity`: Trả về HTTP `400 Bad Request` kèm thông báo *"Sản phẩm không đủ số lượng tồn kho"*.
    * Nếu tồn kho đủ: Lưu đơn hàng vào Database với trạng thái `CONFIRMED`, trả về HTTP `201 Created` kèm thông tin đơn hàng vừa tạo (gồm `orderId`, `totalPrice = price * quantity`, `status`).

#### 1.3. API Gateway (`api-gateway` — Port 8080)
* Cấu hình định tuyến (Routing) trong `application.yml`:
  * Route `/api/products/**` $\rightarrow$ chuyển tiếp tới `product-service`.
  * Route `/api/orders/**` $\rightarrow$ chuyển tiếp tới `order-service`.
* Viết **Global Filter** để ghi log ra màn hình console mỗi khi có request đi qua:  
  `[Timestamp] [HTTP_METHOD] [PATH] - Processing Request`

---

###  TASK 2: CONTAINERIZATION & DOCKER COMPOSE (30 ĐIỂM)

#### 2.1. Viết Dockerfile chuẩn Production
* Viết file `Dockerfile` cho từng service (`api-gateway`, `product-service`, `order-service`).
* **Yêu cầu bắt buộc:** Sử dụng kỹ thuật **Multi-stage build**:
  * **Stage 1 (Build):** Dùng image `maven:3.9-eclipse-temurin-17` (hoặc Gradle) để build ra file `.jar`.
  * **Stage 2 (Run):** Dùng base image siêu nhẹ `eclipse-temurin:17-jre-alpine` chỉ để chạy file `.jar` đã build.
  * Thiết lập `EXPOSE` port và `ENTRYPOINT` chuẩn xác.

#### 2.2. Xây dựng docker-compose.yml hoàn chỉnh
* Viết file `docker-compose.yml` tại thư mục gốc để khởi chạy đồng loạt toàn bộ hệ thống bằng câu lệnh:  
  `docker compose up -d`
  1. **Database Service:** Cung cấp ít nhất 1 container Database (`PostgreSQL` hoặc `MySQL`) phục vụ lưu trữ dữ liệu.
  2. **3 Service Application:** `api-gateway`, `product-service`, `order-service`.
  3. **Custom Network:** Tạo riêng một mạng bridge (ví dụ: `fastshop-network`) để các service kết nối với nhau qua tên service (`http://product-service:8081`, `http://order-service:8082`).
  4. **Volume Persistence:** Cấu hình volume cho Database để không bị mất dữ liệu khi restart container.
  5. **Environment Variables:** Sử dụng biến môi trường (qua file `.env` hoặc block `environment:`) để truyền cấu hình kết nối DB, không hardcode credentials trong code.
  6. **Cấu hình depends_on:** Cấu hình `depends_on` đảm bảo các service khởi động sau khi Database đã sẵn sàng.

---

###  TASK 3: TỰ ĐỘNG HÓA CI/CD PIPELINE (20 ĐIỂM)

Tạo file cấu hình CI/CD Pipeline bằng GitHub Actions (`.github/workflows/deploy.yml`):

* Pipeline phải định nghĩa tối thiểu **4 Stages / Jobs** tuần tự:
  1. `build`: Biên dịch mã nguồn Java với Maven (`mvn clean compile` hoặc `mvn package -DskipTests`).
  2. `test`: Chạy Unit Test kiểm tra logic của ứng dụng.
  3. `docker-build`: Tự động build Docker Image cho các microservice và gắn tag định danh commit SHA (`${{ github.sha }}`).
  4. `push`: Đăng nhập vào Container Registry (Docker Hub / GitHub Container Registry) và đẩy (push) các Docker image lên kho lưu trữ.
* **Yêu cầu an toàn thông tin:**
  * Thông tin nhạy cảm (như `DOCKER_USER`, `DOCKER_PASSWORD` / `Registry Token`) phải được sử dụng thông qua biến môi trường bí mật của GitHub Secrets (**Repository Secrets**), **tuyệt đối không ghi mật khẩu trực tiếp vào file cấu hình pipeline**.

---

###  TASK 4: OBSERVABILITY & BÁO CÁO KIẾN TRÚC TRONG `README.md` (20 ĐIỂM)

#### 4.1. Cấu hình Observability / Logging
* Thí sinh thực hiện **một trong hai** yêu cầu sau:
  * **Option 1 (Structured Logging & Traceability):** Cấu hình định dạng log ra Console/File dưới dạng chuẩn **JSON**, trong đó mỗi log message từ Gateway đến các service đều chứa trường thông tin truy vết (`traceId` hoặc `correlationId`).
  * **Option 2 (Metrics Monitoring):** Tích hợp dependency `spring-boot-starter-actuator` và `micrometer-registry-prometheus` vào ít nhất 1 service, kích hoạt endpoint `/actuator/prometheus` phục vụ cho việc thu thập chỉ số hiệu năng (Metrics).

#### 4.2. Trả lời câu hỏi kiến trúc & Vận hành trong `README.md`
Trình bày câu trả lời ngắn gọn, đúng trọng tâm cho 3 câu hỏi sau vào file `README.md`:

1. **Câu 1 (Docker & Multi-stage):** Tại sao việc sử dụng Multi-stage build lại là tiêu chuẩn bắt buộc khi đóng gói container trên môi trường Production? So sánh sự khác biệt về dung lượng và bảo mật so với Dockerfile đơn tầng thông thường.
2. **Câu 2 (Service Scaling):** Trong môi trường Docker Compose, nếu muốn mở rộng (scale-out) `order-service` lên 3 containers (`docker compose up --scale order-service=3`), hệ thống Gateway cần cấu hình thêm gì để phân tải (Load Balancing) request đến 3 containers này?
3. **Câu 3 (CI/CD Failure & Rollback):** Trong quy trình CI/CD thực tế, nếu giai đoạn `test` hoặc `docker-build` bị lỗi (Failed), pipeline sẽ xử lý như thế nào và cơ chế đảm bảo an toàn cho môi trường Production ra sao?

---

## III. HƯỚNG DẪN NỘP BÀI

1. Tổ chức cấu trúc thư mục repo như sau:
   ```text
   fastshop-microservices/
   ├── api-gateway/
   │   ├── src/...
   │   ├── pom.xml (hoặc build.gradle)
   │   └── Dockerfile
   ├── product-service/
   │   ├── src/...
   │   ├── pom.xml
   │   └── Dockerfile
   ├── order-service/
   │   ├── src/...
   │   ├── pom.xml
   │   └── Dockerfile
   ├── docker-compose.yml
   ├── .env.example
   ├── .github/workflows/deploy.yml
   └── README.md
   ```
2. Đẩy toàn bộ mã nguồn lên kho chứa GitHub cá nhân.
3. Đính kèm đường dẫn GitHub Repository vào hệ thống nộp bài thi trước thời hạn quy định.

---
*Chúc các bạn thí sinh hoàn thành tốt bài thi!*
