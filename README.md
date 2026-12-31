# Đồ án Nhóm 2 – AI Smart Notes (Sổ tay Học tập Tích hợp Gemini AI & ML Kit OCR)

**Môn học:** Phát triển Ứng dụng Di động (Mobile App) Tích hợp AI  
**Đơn vị:** Trường Cao đẳng Văn Lang Sài Gòn (VLSC)  
**Repository:** [https://github.com/vobaolan/VLSC_MobileAI_Nhom2](https://github.com/vobaolan/VLSC_MobileAI_Nhom2)

---

## 1. Mô tả đề tài
**AI Smart Notes** là ứng dụng Android Native (Kotlin) giúp sinh viên lưu trữ ghi chú bài học ngoại tuyến an toàn với **Room Database** (đầy đủ CRUD: Thêm, Xem, Sửa, Xóa) kết hợp **kiến trúc Hybrid AI**:
- **On-device AI (`CameraX` + `Google ML Kit Text Recognition 16.0.1`):** Quét văn bản trực tiếp từ sách/slide/bảng ngay trên thiết bị, hoàn toàn offline, ảnh không rời máy.
- **Cloud AI (`Google Gemini API` qua `Retrofit 2` + `OkHttp`):** Gửi chuỗi văn bản đã lưu lên Gemini với 3 chế độ học tập (**Tóm tắt ý chính**, **Giải thích khái niệm**, **Tạo 3 câu hỏi trắc nghiệm ôn tập**) và tự động lưu kết quả vào Room DB.

---

## 2. Danh sách thành viên & Phân công vai trò (Vertical Slicing)

| STT | Họ và tên | MSSV | Vai trò chính | Phạm vi công việc & Nhánh Git |
|-----|-----------|------|---------------|-------------------------------|
| 1 | **Võ Bảo Lân** | `2500116096` | Nhóm trưởng / Tech Lead | Khởi tạo GitHub Repo, cấu hình `libs.versions.toml`, `ViewBinding`, `BuildConfig`, `.gitignore`, khung MVVM; review & merge Pull Request; tích hợp `OcrScanActivity`, tổng hợp `docs/` & `ai-disclosure.md` (`main`, `develop`, `feature/setup-core`). |
| 2 | **Phí Văn Công** | `2500116169` | Phụ trách AI & Networking | Xây dựng `GeminiModels`, `GeminiApiService` (header `x-goog-api-key`), `RetrofitClient` (`OkHttp Level.BASIC`), `AiRepository` (3 chế độ prompt & bắt lỗi mạng/HTTP `400`/`403`/`429`) (`feature/gemini-ai`). |
| 3 | **Vũ Nguyễn Đức Trí** | `2500115657` | Phụ trách Room DB & UI/UX | Thiết kế `NoteEntity`, `NoteDao`, `AppDatabase` (CRUD), `NoteRepository`, `NoteViewModel` (`StateFlow`), `NoteAdapter` (`ListAdapter`/`DiffUtil`), giao diện `MainActivity` & `NoteDetailActivity` (`feature/room-ui`). |

---

## 3. Cấu trúc dự án & Tài liệu nộp bài
```text
VLSC_MobileAI_Nhom2/
├── app/src/main/java/vn/edu/vlsc/mobileainhom2/
│   ├── data/local/        # NoteEntity, NoteDao, AppDatabase (Room + KSP)
│   ├── data/remote/       # GeminiModels, GeminiApiService, RetrofitClient
│   ├── repository/        # NoteRepository, AiRepository (3 chế độ AI)
│   ├── viewmodel/         # NoteViewModel, AiUiState (StateFlow)
│   └── ui/                # MainActivity, NoteDetailActivity, OcrScanActivity, NoteAdapter
├── docs/
│   ├── BaoCao_DoAn_Nhom2_AI_Smart_Notes.docx
│   ├── Slide_ThuyetTrinh_Nhom2_AI_Smart_Notes.pptx
│   └── README.md          # Liên kết / video demo sản phẩm
├── screenshots/           # Ảnh chụp màn hình thực tế
├── gradle/libs.versions.toml
├── .gitignore
├── README.md
└── ai-disclosure.md
```

---

## 4. Hướng dẫn cấu hình & chạy dự án
1. Clone repository:
   ```bash
   git clone https://github.com/vobaolan/VLSC_MobileAI_Nhom2.git
   ```
2. Mở file `local.properties` ở thư mục gốc (file này đã được `.gitignore` loại trừ, tuyệt đối không commit) và thêm khóa Gemini API:
   ```properties
   GEMINI_API_KEY=your_api_key_here
   GEMINI_MODEL=gemini-3.5-flash-lite
   ```
3. Mở dự án trong **Android Studio** → **Sync Project with Gradle Files** → **Build → Rebuild Project** → **Run (`Shift + F10`)**.

---

## 5. Ảnh chụp màn hình thực tế
![Màn hình chính — Danh sách ghi chú Room DB](screenshots/screen_main.png)

![Màn hình chi tiết — Sửa ghi chú & 3 chế độ Gemini AI](screenshots/screen_detail_ai.png)

![Màn hình quét chữ — CameraX + ML Kit OCR](screenshots/screen_ocr.png)

---

## 6. Kết quả tự kiểm thử 4 kịch bản lỗi

| STT | Kịch bản lỗi | Thao tác kiểm thử | Kết quả mong đợi & thực tế | Trạng thái |
|-----|--------------|-------------------|----------------------------|------------|
| 1 | **Mất mạng (Offline)** | Tắt Wi-Fi/4G rồi bấm Tóm tắt / Giải thích / Tạo câu hỏi | App không crash; Room DB vẫn thêm/sửa/xóa bình thường; `AiRepository` bắt `IOException` và hiển thị thông báo kiểm tra Internet. | Đạt |
| 2 | **HTTP `400` / `403` / `429`** | Thử sai API Key (`403`) hoặc vượt hạn mức (`429`) | Bắt `HttpException` phân loại rõ mã lỗi (`400`/`403`/`429`), tắt `LinearProgressIndicator` và mở lại nút bấm. | Đạt |
| 3 | **Từ chối quyền Camera** | Mở **Quét chữ OCR** và chọn **Không cho phép** | Hiển thị thông báo tiếng Việt (`ocr_permission_denied`), không crash ứng dụng. | Đạt |
| 4 | **Xoay màn hình** | Xoay ngang/dọc ở cả 3 màn hình (`MainActivity`, `NoteDetailActivity`, `OcrScanActivity`) | `NoteViewModel` + `StateFlow` giữ nguyên dữ liệu & trạng thái; CameraX tự khôi phục, không rò rỉ hay đứng hình nhờ đóng `imageProxy.close()`. | Đạt |
