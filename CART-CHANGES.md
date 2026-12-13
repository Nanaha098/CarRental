# Thay đổi chức năng giỏ hàng (danh sách xe lưu tạm)

## Cách sử dụng

1. Mở trang chi tiết một xe.
2. Nhấn **Lưu xe vào giỏ hàng**.
3. Mở **Giỏ hàng** trên thanh điều hướng để xem các xe đã lưu.
4. Từ danh sách có thể mở chi tiết, bắt đầu đặt thuê trực tiếp hoặc xóa xe đã lưu.

## Thiết kế

- Danh sách lưu tạm trong `HttpSession` bằng khóa `savedCarIds` (tập ID xe có thứ tự).
- Khách chưa đăng nhập vẫn có thể lưu xe.
- Một ID xe chỉ xuất hiện một lần.
- Khi mở `/cart`, thông tin xe được tải lại từ bảng `cars`; xe đã bị xóa khỏi database sẽ tự bị loại khỏi danh sách.
- Danh sách xe đã lưu không tạo đơn thuê, không tạo thanh toán và không can thiệp vào luồng đặt thuê hiện có.
- Luồng đặt thuê trực tiếp vẫn là `/rental` → `/checkout` → thanh toán.

## Lưu ý về tính tạm thời

Danh sách tồn tại theo session của trình duyệt. Session mặc định hết hạn sau 30 phút không hoạt động theo `web.xml`. Danh sách có thể mất khi session bị xóa, cookie session bị xóa, hoặc Render khởi động lại/deploy lại instance. Đây không phải dữ liệu lưu bền vững trong TiDB.
