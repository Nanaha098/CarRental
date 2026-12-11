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
- Giỏ hàng: `/cart` (cần đăng nhập)
- Kiểm tra ảnh: mở trực tiếp một URL như `/images/cars/c300.jpg`.

Nếu `/cart` vẫn báo lỗi, kiểm tra Render Logs để xác nhận build mới đã chạy và kiểm tra `CarRental.war` có chứa `cart.jsp`. Nếu trang giỏ hiển thị nhưng không có dữ liệu, kiểm tra schema/bảng `cart_items` và quyền truy cập TiDB.

## Quan trọng khi push lên GitHub / Render

- Dockerfile phải nằm ngay tại thư mục gốc của repository mà Render clone (cùng cấp với `src/`, `web/`, `build.xml`).
- Không dùng Dockerfile cũ có dòng `COPY dist/CarRental.war ...`; `dist/` là thư mục build và không được commit.
- Dockerfile hiện tại tự biên dịch Java và tạo WAR trong quá trình Docker build.
- Trong Render, dùng Docker runtime và để ứng dụng nhận biến môi trường `PORT` do Render cấp. Không tự đặt một `PORT` khác với cổng dịch vụ.
