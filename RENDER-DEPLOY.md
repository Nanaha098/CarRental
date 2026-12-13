# Triển khai CarRental trên Render (Docker + Tomcat 10.1)

## Build

Render chọn **Docker** và dùng `Dockerfile` ở thư mục gốc. Dockerfile gọi `build-war.sh` để biên dịch toàn bộ `src/java` bằng JDK 21, đóng gói nội dung `web/` (bao gồm JSP, CSS, ảnh và thư viện trong `WEB-INF/lib`) thành `CarRental.war`, sau đó cài vào Tomcat dưới context ROOT. Không cần commit thư mục `build/` hoặc `dist/`.

## Biến môi trường trên Render

Thiết lập các biến sau trong Environment của Web Service:

- `DB_HOST`: hostname TiDB Cloud.
- `DB_PORT`: `4000`.
- `DB_NAME`: tên database, ví dụ `car_rental`.
- `DB_USER`: username TiDB.
- `DB_PASSWORD`: password TiDB.
- `DB_SSL_MODE`: `REQUIRED` (TiDB Cloud).

Có thể dùng `DB_URL` thay cho `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_SSL_MODE`. `DB_URL` phải là JDBC URL của MySQL/TiDB. Không lưu password hoặc JDBC URL chứa thông tin bí mật trong GitHub.

## Kiểm tra sau deploy

- Trang chủ: `/home`
- Chi tiết xe: `/car-detail?id=30017` (đổi ID nếu cần)
- Giỏ hàng: `/cart` (không bắt buộc đăng nhập; danh sách xe được lưu tạm trong HTTP session)
- Kiểm tra ảnh: mở trực tiếp một URL như `/images/cars/c300.jpg`.

Nếu `/cart` vẫn báo lỗi, kiểm tra Render Logs để xác nhận build mới đã chạy và kiểm tra `CarRental.war` có chứa `cart.jsp`.

## Cách hoạt động của danh sách xe đã lưu

- Tại trang chi tiết xe, nút **Lưu xe vào giỏ hàng** gửi `POST /cart` với `action=add` và `carId`.
- `CartServlet` lưu các ID xe vào `HttpSession` dưới khóa `savedCarIds`; một xe chỉ xuất hiện một lần.
- `/cart` nạp lại thông tin xe mới nhất từ bảng `cars`, cho phép xem chi tiết, chuyển sang quy trình đặt thuê trực tiếp hoặc xóa xe khỏi danh sách.
- Danh sách này chỉ là danh sách lưu tạm: không tạo rental, không thanh toán và không sử dụng bảng `cart_items`.
- Dữ liệu session sẽ mất khi session hết hạn (mặc định 30 phút không hoạt động), người dùng xóa cookie/session, hoặc instance Render khởi động lại/được deploy lại. Đây không phải danh sách lưu trữ lâu dài.
- Đặt thuê trực tiếp vẫn sử dụng luồng `/rental` → `/checkout` → thanh toán như trước.

## Quan trọng khi push lên GitHub / Render

- Dockerfile phải nằm ngay tại thư mục gốc của repository mà Render clone (cùng cấp với `src/`, `web/`, `build.xml`).
- Không dùng Dockerfile cũ có dòng `COPY dist/CarRental.war ...`; `dist/` là thư mục build và không được commit.
- Dockerfile hiện tại tự biên dịch Java và tạo WAR trong quá trình Docker build.
- Trong Render, dùng Docker runtime và để ứng dụng nhận biến môi trường `PORT` do Render cấp. Không tự đặt một `PORT` khác với cổng dịch vụ.
