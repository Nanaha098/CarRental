# Thư mục db

- `seed-car-images.sql`: nạp 33 ảnh gallery cho 11 xe chính vào bảng `car_images`.
  - Chạy bằng DBeaver: kết nối TiDB `car_rental` → mở file → Execute SQL Script.
  - Script dùng `WHERE NOT EXISTS`, chạy lại nhiều lần không tạo dòng trùng.
- Điều kiện đi kèm: các file ảnh `*-demo-front.jpg / side / rear.jpg` phải có trong `web/images/cars/` và đã được build vào `dist/CarRental.war`.

Tham khảo chi tiết: `HUONG_DAN-THEM-ANH-XE.md` mục 4 và 5.
