# AI Disclosure – Đồ án Nhóm 2 (AI Smart Notes)

## 1. Công cụ AI sử dụng
- **Trong ứng dụng:**
  - **On-device AI:** Google ML Kit Text Recognition v2 (bundled `16.0.1`) kết hợp CameraX (`1.6.2`) để quét văn bản offline.
  - **Cloud AI:** Google Gemini API (Text) tích hợp qua Retrofit `2.12.0` + OkHttp `5.5.1` (khóa đọc từ `local.properties` → `BuildConfig`, truyền qua header `x-goog-api-key`).
- **Hỗ trợ lập trình:** Tham khảo tài liệu chuẩn môn học (Lab 7 Room DB, Lab 8a/8b Gemini API, Lab 9 ML Kit OCR) và rà soát cấu hình Gradle/KSP.

## 2. Nhật ký sử dụng & Kiểm chứng

| STT | Giai đoạn | Phần mã / nội dung liên quan | Người kiểm chứng | Cách kiểm chứng |
|-----|-----------|------------------------------|------------------|-----------------|
| 1 | Buổi 10 (Khởi tạo) | Đề tài, cấu trúc thư mục MVVM, `.gitignore` và `README.md` | Võ Bảo Lân (`2500116096`) | Kiểm tra `git check-ignore -v local.properties`, sync Gradle thành công. |
| 2 | Buổi 11 (MVP) | Room DB (`NoteEntity`, `NoteDao`, `AppDatabase`), `GeminiApiService`, `AiRepository`, `NoteViewModel` | Phí Văn Công (`2500116169`), Vũ Nguyễn Đức Trí (`2500115657`) | Chạy thử CRUD Room DB, test gọi Gemini API trả về kết quả và lưu vào DB. |
| 3 | Buổi 14 (Hoàn thiện) | `NoteDetailActivity` (Update + 3 chế độ AI), `OcrScanActivity` (CameraX + ML Kit OCR), tài liệu `docs/` | Cả 3 thành viên Nhóm 2 | Kiểm thử 4 kịch bản lỗi (mất mạng, HTTP 400/403/429, từ chối Camera, xoay màn hình) và rà soát không lộ API Key trong mã nguồn. |

## 3. Xác nhận của nhóm
Cả 3 thành viên đã đọc, chạy thử trên thiết bị/máy ảo, đối chiếu Logcat và nắm vững phần mã nguồn mình phụ trách để sẵn sàng vấn đáp ở Buổi 15.

## 4. Hạn chế đã biết
- Ứng dụng gọi trực tiếp Gemini API từ thiết bị Android qua `BuildConfig` (chưa có backend proxy trung gian), chỉ dùng cho mục đích học tập và tuyệt đối không commit `local.properties` lên GitHub.
- Mô hình ML Kit Latin bundled (`16.0.1`) có thể nhận nhầm một số dấu chồng tiếng Việt (`ệ`, `ữ`, `đ`, `ổ`, `ơ`, `ư`) khi ảnh mờ hoặc thiếu sáng.
- Chức năng Gemini AI phụ thuộc kết nối Internet và giới hạn lượt gọi (rate limit) của khóa API.
