# BÀI TẬP TỔNG HỢP 1: INVENTORY MANAGEMENT SYSTEM (Mức độ: Trung bình - Khá)

> **Nội dung tích hợp:** Kiến trúc 3 lớp, Spring Data JPA, MySQL, JPQL/HQL, Bean Validation, Spring AOP cơ bản (`@Before`, `@AfterReturning`, `@Around` với Pointcut biểu thức). *Không sử dụng Global Exception Handler.*

### 1. Bối cảnh & Nghiệp vụ

Hệ thống quản lý kho của một công ty Logistics đang gặp hiện tượng rối mã (Tangling). Code xử lý quyền hạn, ghi log và đo thời gian đang nằm đan xen vào các hàm tính toán số lượng sản phẩm tại tầng Service. Bạn hãy dùng AOP để bóc tách các khía cạnh này, trả lại tầng Service siêu sạch.

* **Thực thể dữ liệu:**
* `Product`: `id` (Long), `sku` (String, unique), `name` (String), `quantity` (Integer), `price` (Double).
* `InventoryLog`: `id` (Long), `timestamp` (LocalDateTime), `username` (String), `action` (String), `detail` (String).


* **Quy tắc nghiệp vụ & Khía cạnh cắt ngang:**
* **Stock In / Stock Out:** Tăng/giảm số lượng tồn kho của sản phẩm dựa trên mã SKU. Nếu xuất kho vượt quá số lượng hiện có, ném ra một `RuntimeException`.
* **Security Check (`@Before`):** Thao tác xóa sản phẩm (`deleteProduct`) chỉ dành cho người dùng có quyền `ADMIN`. Nếu user có quyền `STAFF` gọi hàm này, Aspect phải chặn lại ngay lập tức và ném ra `SecurityException`.
* **Activity Logging (`@AfterReturning`):** Khi `stockIn` hoặc `stockOut` chạy **thành công**, Aspect tự động lưu một bản ghi vào bảng `InventoryLog` trong MySQL với cấu trúc: `"[Timestamp] - User: [username] performed [Action] successfully. Quantity changed: [X]"`.
* **Performance Tracking (`@Around`):** Hàm kiểm kê kho (`inspectInventory`) cần được đo chính xác thời gian thực thi (mili-giây) và in ra Console hệ thống.



### 2. Hệ thống Endpoint (REST API)

Thông tin người dùng (`username` và `role`) được giả lập bằng cách truyền qua **HTTP Request Headers**.

| Method | Endpoint | Request Headers | Request Body / Param | Mô tả |
| --- | --- | --- | --- | --- |
| `POST` | `/api/products/stock-in` | `X-User`, `X-Role` | `{ "sku": "IPHONE15", "quantity": 50 }` | Nhập thêm hàng vào kho. |
| `POST` | `/api/products/stock-out` | `X-User`, `X-Role` | `{ "sku": "IPHONE15", "quantity": 10 }` | Xuất hàng khỏi kho. |
| `GET` | `/api/products/inspect` | `X-User`, `X-Role` | Không có | Tính tổng số lượng và giá trị kho. |
| `DELETE` | `/api/products/{id}` | `X-User`, `X-Role` | Path Variable: `id` | Xóa sản phẩm (Chỉ ADMIN). |

### 3. Ràng buộc kỹ thuật & Bẫy dữ liệu

* **Validation:** Dùng `jakarta.validation.constraints` tại DTO đầu vào của Controller. Chặn đứng lỗi nếu người dùng truyền `quantity` là số âm hoặc số 0 (`@Min(1)` hoặc `@Positive`), hoặc để trống `sku`.
* **JPA/JPQL Constraint:** Đối với thao tác thay đổi số lượng, **không** được lấy thực thể lên bộ nhớ Java rồi lưu lại. Bắt buộc viết câu lệnh **JPQL Update** kết hợp `@Modifying` và `@Transactional` trong Repository để cập nhật trực tiếp số lượng dưới MySQL nhằm đảm bảo hiệu năng.
* **AOP Pointcut:** Sử dụng cơ chế bóc tách tham số `args()` trong biểu thức Pointcut để lấy thông tin `sku`, `quantity`, `username`, `role` từ các hàm ở tầng Service một cách tự động.

---