# AI Disclosure – Đồ án Nhóm 2 (AI Smart Notes)

## 1. Công cụ AI sử dụng
- **Trong ứng dụng:** Google Gemini API (Text) tích hợp qua Retrofit 2 + OkHttp (header `x-goog-api-key`).
- **Hỗ trợ lập trình:** Sử dụng tài liệu hướng dẫn môn học (Lab 7, Lab 8a, Lab 8b) và hỗ trợ kiểm tra cấu hình Gradle/KSP.

## 2. Nhật ký sử dụng & Kiểm chứng
| STT | Giai đoạn | Nội dung AI gợi ý | Người kiểm chứng | Cách kiểm chứng |
|-----|-----------|-------------------|------------------|-----------------|
| 1 | Mốc 1 (Buổi 10) | Gợi ý đề tài, cấu trúc thư mục MVVM và mẫu `README.md` | Võ Bảo Lân (`2500116096`) | Kiểm tra cấu hình `build.gradle.kts`, `.gitignore` và chạy `git check-ignore -v local.properties`. |
| 2 | Mốc 2 (Buổi 11 - MVP) | Cấu hình Room + KSP, Retrofit + Gemini API, khung MVP | Võ Bảo Lân (`2500116096`), Phí Văn Công (`2500116169`), Vũ Nguyễn Đức Trí (`2500115657`) | Sync Gradle, biên dịch `develop`, kiểm thử lưu Note bằng Room và gọi Gemini API. |

## 3. Xác nhận của nhóm
Các thành viên đã đọc, chạy thử và hiểu rõ phần mã nguồn mình phụ trách (Tech Lead, AI & Networking, Room DB & UI).

## 4. Hạn chế đã biết
- Ứng dụng gọi trực tiếp Gemini API từ thiết bị Android qua `BuildConfig` (chưa có backend proxy trung gian), chỉ dùng cho mục đích học tập và tuyệt đối không commit `local.properties` lên GitHub.
- Chức năng AI phụ thuộc kết nối Internet và hạn mức (rate limit) của khóa API.
