# Đồ án Nhóm 2 – AI Smart Notes (Sổ tay Học tập Tích hợp Gemini AI)

**Môn học:** Phát triển Ứng dụng Di động (Mobile App) Tích hợp AI  
**Đơn vị:** Trường Cao đẳng Văn Lang Sài Gòn (VLSC)  
**Repository:** [https://github.com/vobaolan/VLSC_MobileAI_Nhom2](https://github.com/vobaolan/VLSC_MobileAI_Nhom2)

---

## 1. Mô tả đề tài
**AI Smart Notes** là ứng dụng Android Native (Kotlin) giúp sinh viên và người tự học ghi chép bài giảng, quản lý tài liệu học tập cục bộ và khai thác sức mạnh của trí tuệ nhân tạo ngay trên điện thoại. Thay vì chỉ lưu văn bản tĩnh như sổ tay thông thường, ứng dụng cho phép người dùng lưu trữ ghi chú ngoại tuyến an toàn với Room Database (đầy đủ thêm, sửa, xóa, tìm kiếm) và gửi trực tiếp nội dung ghi chú lên Google Gemini AI. Chỉ với một chạm, AI có thể tóm tắt ý chính bài học, giải thích khái niệm khó hiểu bằng tiếng Việt dễ nhớ hoặc tự động sinh bộ câu hỏi trắc nghiệm ôn tập. Đối tượng người dùng mục tiêu là học sinh, sinh viên cần công cụ học tập gọn nhẹ, trực quan và tiết kiệm thời gian ôn thi. Ứng dụng được xây dựng theo kiến trúc Clean MVVM kết hợp Coroutines, StateFlow, ViewBinding và quản lý chặt chẽ trạng thái tải/lỗi mạng để đảm bảo trải nghiệm mượt mà, không treo ứng dụng (ANR).

---

## 2. Danh sách thành viên & Phân công vai trò (Vertical Slicing)

| STT | Họ và tên | MSSV | Vai trò chính | Phạm vi công việc & Nhánh Git |
|-----|-----------|------|---------------|-------------------------------|
| 1 | **Võ Bảo Lân** | `2500116096` | Nhóm trưởng / Tech Lead | Khởi tạo GitHub Repo, cấu hình `libs.versions.toml`, `ViewBinding`, `BuildConfig`, `.gitignore`, khung MVVM; review Pull Request; tổng hợp `ai-disclosure.md` & kiểm thử tích hợp (`main`, `feature/setup-core`). |
| 2 | **Phí Văn Công** | `2500116169` | Phụ trách AI & Networking | Xây dựng tầng `GeminiApi` / `GeminiClient` (Retrofit 2 + Gson + OkHttp Logging), `Repository`, Prompt Engineering (`systemInstruction` tóm tắt/giải thích/tạo câu hỏi), bắt lỗi mạng & HTTP 400/403/429 (`feature/gemini-ai`). |
| 3 | **Vũ Nguyễn Đức Trí** | `2500115657` | Phụ trách Room DB & UI/UX | Thiết kế `@Entity`, `@Dao`, `@Database` (CRUD lịch sử ghi chú & kết quả AI), kết nối `ViewModel` (`StateFlow`), thiết kế XML (`ConstraintLayout`, `MaterialCardView`, `RecyclerView` + `ListAdapter/DiffUtil`), kiểm thử UI & cập nhật `README.md` (`feature/room-ui`). |

---

## 3. Hướng AI dự kiến tích hợp
- **Hướng chính – Cloud AI (Generative AI):** Tích hợp **Google Gemini API (Text)** thông qua **Retrofit 2 + Gson + OkHttp** (`HttpLoggingInterceptor`), gửi API Key bảo mật qua header `x-goog-api-key` được đọc từ `local.properties` $\rightarrow$ `BuildConfig.GEMINI_API_KEY`.
- **Chức năng AI cốt lõi:** Tóm tắt ghi chú bài học, giải thích thuật ngữ chuyên ngành và tự động tạo câu hỏi ôn tập theo ngữ cảnh ghi chú người dùng đang xem.
- **Lưu trữ cục bộ:** Room Database lưu danh sách ghi chú và lịch sử phản hồi của AI để xem lại kể cả khi không có kết nối mạng.

---

## 4. Cấu trúc dự án & Hướng dẫn cấu hình
```text
VLSC_MobileAI_Nhom2/
├── app/src/main/java/vn/edu/vlsc/mobileainhom2/
│   ├── data/local/        # Room Entity, DAO, AppDatabase
│   ├── data/remote/       # GeminiApi, RetrofitClient, DTO
│   ├── repository/        # NoteRepository, AiRepository
│   ├── viewmodel/         # NoteViewModel, AiViewModel (StateFlow)
│   └── ui/                # MainActivity, DetailActivity, Adapter
├── gradle/libs.versions.toml
├── .gitignore
├── README.md
└── ai-disclosure.md
```

### Cách cấu hình & chạy dự án
1. Clone repository:
   ```bash
   git clone https://github.com/vobaolan/VLSC_MobileAI_Nhom2.git
   ```
2. Mở file `local.properties` ở thư mục gốc (file này đã được `.gitignore` loại trừ) và thêm khóa Gemini API cá nhân:
   ```properties
   GEMINI_API_KEY=your_api_key_here
   ```
3. Mở dự án bằng **Android Studio** $\rightarrow$ **Sync Project with Gradle Files** $\rightarrow$ **Run (`Shift + F10`)**.
