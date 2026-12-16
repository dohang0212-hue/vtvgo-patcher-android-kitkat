# VTVgo TV Lite (Android 4.4 / API 19)

Bộ khung ứng dụng TV tinh gọn phong cách mới của VTVgo, tối ưu cho **Android 4.4 (KitKat)** và điều khiển bằng remote TV (D-pad).

## Tính năng đã tích hợp sẵn
- **TLS 1.2 trên Android 4.4:** `Tls12SocketFactory` + `OkHttp 3.12.13` nối vào **ExoPlayer 2.18.7** để phát mượt luồng `https://...m3u8`.
- **Lọc sạch nội dung thừa (`ContentFilter.java`):** Tự động loại bỏ quảng cáo, mua sắm, mua gói/Premium, ONE VTVgo Max, VTVgo Finance, VTVgo Shorts và Cổng Y tế Sức khỏe.
- **Điều khiển Remote TV:** Hỗ trợ phím Lên/Xuống/Trái/Phải, OK/Enter hiện OSD, phím Channel Up/Down chuyển kênh trực tiếp trong Player.
- **Build APK tự động trên GitHub:** Đã có sẵn `.github/workflows/build-apk.yml`.

## Cách đẩy lên GitHub và lấy file APK
1. Giải nén thư mục này và tạo repo mới trên GitHub.
2. Push toàn bộ file lên nhánh `main`:
   ```bash
   git init
   git add .
   git commit -m "Initial VTVgo TV KitKat starter"
   git branch -M main
   git remote add origin https://github.com/TEN_CUA_BAN/TEN_REPO.git
   git push -u origin main
   ```
3. Vào tab **Actions** trên GitHub -> chọn workflow **Build Android 4.4 TV APK** -> tải file `VTVgoTV-KitKat-debug` về cài lên TV/Android Box.
4. Thay các link `https://example.com/*.m3u8` trong `SampleCatalog.java` bằng nguồn stream thực tế của bạn.
