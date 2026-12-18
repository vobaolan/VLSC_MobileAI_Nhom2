# AI Disclosure – Đồ án Nhóm 2 (AI Smart Notes)

## 1. Công cụ AI sử dụng
- **Trong ứng dụng:** Google Gemini API (dự kiến tích hợp từ Buổi 11).
- **Hỗ trợ lập trình:** Sẽ cập nhật chi tiết theo từng giai đoạn triển khai từ Buổi 11–14.

## 2. Nhật ký sử dụng & Kiểm chứng
| STT | Giai đoạn | Nội dung AI gợi ý | Người kiểm chứng | Cách kiểm chứng |
|-----|-----------|-------------------|------------------|-----------------|
| 1 | Mốc 1 (Buổi 10) | Gợi ý đề tài, cấu trúc thư mục MVVM và mẫu `README.md` | Võ Bảo Lân (`2500116096`) | Kiểm tra cấu hình `build.gradle.kts`, `.gitignore` và chạy `git check-ignore -v local.properties`. |

## 3. Hạn chế đã biết
- Ứng dụng dự kiến gọi trực tiếp Gemini API từ thiết bị Android qua `BuildConfig` (chưa có backend proxy trung gian), chỉ dùng cho mục đích học tập và tuyệt đối không commit `local.properties` lên GitHub.
