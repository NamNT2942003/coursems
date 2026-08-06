# Postman Test Cases - Add Lesson to Course API

## API Information
- **Endpoint**: `POST /api/v1/courses/{courseId}/lessons`
- **Description**: Thêm bài học mới vào khóa học
- **Authorization**: Bearer Token (Required)
- **Required Role**: ADMIN hoặc TEACHER
- **Content-Type**: application/json

## Base URL
```
http://localhost:8080/api/v1/courses/{courseId}/lessons
```

---

## Kết quả kiểm tra format response

**✅ Đúng format yêu cầu:**
- `success`: true
- `message`: "Thêm bài học thành công"
- `data`: LessonDetailResponse object
- `errors`: null
- `timestamp`: Có, format `yyyy-MM-dd'T'HH:mm:ss`
- **Status Code**: 201 CREATED (đúng chuẩn cho POST tạo mới)

**Response mẫu:**
```json
{
  "success": true,
  "message": "Thêm bài học thành công",
  "data": {
    "lessonId": 1,
    "courseId": 1,
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học về Java cơ bản",
    "orderIndex": 1,
    "isPublished": false,
    "createdAt": "05/08/2026 10:00:00",
    "updatedAt": "05/08/2026 10:00:00"
  },
  "errors": null,
  "timestamp": "2026-08-05T10:00:00"
}
```

---

## Test Cases Quan Trọng

### 1. HAPPY PATH - Thêm bài học thành công

#### TC-01: Thêm bài học đầy đủ thông tin (Admin)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học về Java cơ bản",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Thêm bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Introduction to Java",
      "contentUrl": "https://example.com/video1.mp4",
      "textContent": "Nội dung bài học về Java cơ bản",
      "orderIndex": 1,
      "isPublished": false,
      "createdAt": "05/08/2026 10:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 201 CREATED

---

#### TC-02: Thêm bài học đầy đủ thông tin (Teacher)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Variables",
    "contentUrl": "https://example.com/video2.mp4",
    "textContent": "Học về biến trong Java",
    "orderIndex": 2
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Thêm bài học thành công",
    "data": {
      "lessonId": 2,
      "courseId": 1,
      "title": "Java Variables",
      "contentUrl": "https://example.com/video2.mp4",
      "textContent": "Học về biến trong Java",
      "orderIndex": 2,
      "isPublished": false,
      "createdAt": "05/08/2026 10:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 201 CREATED

---

#### TC-03: Thêm bài học chỉ có textContent (không có video)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Concepts",
    "contentUrl": null,
    "textContent": "Các khái niệm cơ bản về Java",
    "orderIndex": 3
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Thêm bài học thành công",
    "data": {
      "lessonId": 3,
      "courseId": 1,
      "title": "Java Concepts",
      "contentUrl": null,
      "textContent": "Các khái niệm cơ bản về Java",
      "orderIndex": 3,
      "isPublished": false,
      "createdAt": "05/08/2026 10:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 201 CREATED

---

#### TC-04: Thêm bài học chỉ có contentUrl (không có text)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Installation",
    "contentUrl": "https://example.com/video3.mp4",
    "textContent": null,
    "orderIndex": 4
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Thêm bài học thành công",
    "data": {
      "lessonId": 4,
      "courseId": 1,
      "title": "Java Installation",
      "contentUrl": "https://example.com/video3.mp4",
      "textContent": null,
      "orderIndex": 4,
      "isPublished": false,
      "createdAt": "05/08/2026 10:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 201 CREATED

---

### 2. INVALID INPUT - Dữ liệu đầu vào không hợp lệ

#### TC-05: CourseId không hợp lệ (số âm)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/-1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "ID khóa học phải là số dương",
    "data": null,
    "errors": [
      {
        "field": "courseId",
        "message": "ID khóa học phải là số dương"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-06: CourseId bằng 0
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/0/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "ID khóa học phải là số dương",
    "data": null,
    "errors": [
      {
        "field": "courseId",
        "message": "ID khóa học phải là số dương"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-07: Thiếu title (bắt buộc)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "title",
        "message": "Tiêu đề bài học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-08: Title bị rỗng (blank)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "   ",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "title",
        "message": "Tiêu đề bài học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-09: Thiếu orderIndex (bắt buộc)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học"
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "orderIndex",
        "message": "Thứ tự bài học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-10: OrderIndex nhỏ hơn 1
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 0
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "orderIndex",
        "message": "Thứ tự bài học (orderIndex) phải từ 1 trở lên"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-11: OrderIndex là số âm
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": -1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "orderIndex",
        "message": "Thứ tự bài học (orderIndex) phải từ 1 trở lên"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-12: Request body trống
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {}
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "title",
        "message": "Tiêu đề bài học không được để trống"
      },
      {
        "field": "orderIndex",
        "message": "Thứ tự bài học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

### 3. UNAUTHORIZED - Thiếu hoặc sai token

#### TC-13: Không có Authorization header
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Unauthorized",
    "data": null,
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 401 Unauthorized

---

#### TC-14: Token không hợp lệ
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer invalid.token.here
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Chuỗi JWT không đúng",
    "data": null,
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 401 Unauthorized

---

### 4. FORBIDDEN - Không có quyền truy cập

#### TC-15: User có role STUDENT cố gắng thêm bài học
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Forbidden",
    "data": null,
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 403 Forbidden

---

#### TC-16: User có role INSTRUCTOR (không phải TEACHER) cố gắng thêm
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <INSTRUCTOR_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Forbidden",
    "data": null,
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 403 Forbidden

---

### 5. NOT FOUND - Tài nguyên không tồn tại

#### TC-17: CourseId không tồn tại trong hệ thống
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/999/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không tìm thấy khóa học với ID: 999",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không tìm thấy khóa học với ID: 999"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 404 Not Found

---

#### TC-18: CourseId là chuỗi thay vì số
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/abc/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bad Request",
    "data": null,
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

### 6. BUSINESS LOGIC - Xung đột logic nghiệp vụ

#### TC-19: Teacher thêm bài học vào khóa học không phải của mình
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/2/lessons` (courseId=2 là khóa học của teacher khác)
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN_1>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bạn không có quyền thêm bài học vào khóa học này",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Bạn không có quyền thêm bài học vào khóa học này"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 403 Forbidden

---

#### TC-20: OrderIndex bị trùng trong cùng khóa học
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Variables",
    "contentUrl": "https://example.com/video2.mp4",
    "textContent": "Học về biến trong Java",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Thứ tự bài học đã tồn tại trong khóa học này",
    "data": null,
    "errors": [
      {
        "field": "orderIndex",
        "message": "Thứ tự bài học đã tồn tại trong khóa học này"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 409 Conflict

---

#### TC-21: Thêm bài học vào khóa học đã bị vô hiệu hóa
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/5/lessons` (course bị vô hiệu hóa)
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không thể thêm bài học vào khóa học đã bị vô hiệu hóa",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không thể thêm bài học vào khóa học đã bị vô hiệu hóa"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-22: ContentUrl không hợp lệ (không phải URL)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/courses/1/lessons`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Introduction to Java",
    "contentUrl": "not-a-valid-url",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Dữ liệu không hợp lệ",
    "data": null,
    "errors": [
      {
        "field": "contentUrl",
        "message": "URL không hợp lệ"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

## Cách lấy Token cho Test

### 1. Đăng nhập để lấy ADMIN Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- Copy token từ response và thay vào `<ADMIN_TOKEN>`

### 2. Đăng nhập để lấy TEACHER Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "teacher01",
    "password": "password123"
  }
  ```
- Copy token từ response và thay vào `<TEACHER_TOKEN>`

### 3. Đăng nhập để lấy STUDENT Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "student01",
    "password": "password123"
  }
  ```
- Copy token từ response và thay vào `<STUDENT_TOKEN>`

### 4. Đăng nhập để lấy INSTRUCTOR Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "instructor01",
    "password": "password123"
  }
  ```
- Copy token từ response và thay vào `<INSTRUCTOR_TOKEN>`

---

## Postman Collection Setup

### Environment Variables
Tạo các biến môi trường trong Postman:

| Variable Name | Initial Value | Description |
|---------------|---------------|-------------|
| `BASE_URL` | `http://localhost:8080` | Base URL của API |
| `ADMIN_TOKEN` | - | Token của user ADMIN |
| `TEACHER_TOKEN` | - | Token của user TEACHER |
| `STUDENT_TOKEN` | - | Token của user STUDENT |
| `INSTRUCTOR_TOKEN` | - | Token của user INSTRUCTOR |

### Request Configuration
Sử dụng cú pháp trong Postman:
- URL: `{{BASE_URL}}/api/v1/courses/1/lessons`
- Header: `Authorization: Bearer {{ADMIN_TOKEN}}`

---

## Test Script (Postman Tests)
Thêm vào tab "Tests" trong Postman để validate response:

```javascript
// Validate response structure
pm.test("Status code is correct", function () {
    pm.response.to.have.status(201); // 201 cho tạo mới thành công
});

pm.test("Response has correct structure", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property("success");
    pm.expect(jsonData).to.have.property("message");
    pm.expect(jsonData).to.have.property("data");
    pm.expect(jsonData).to.have.property("errors");
    pm.expect(jsonData).to.have.property("timestamp");
});

// Test cho success case
pm.test("Success is true", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.success).to.eql(true);
    pm.expect(jsonData.data).to.have.property("lessonId");
    pm.expect(jsonData.data).to.have.property("courseId");
    pm.expect(jsonData.data).to.have.property("title");
    pm.expect(jsonData.data).to.have.property("orderIndex");
});

// Test cho error case
pm.test("Success is false", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.success).to.eql(false);
    pm.expect(jsonData.errors).to.be.an("array");
});
```

---

## Checklist Test Execution

Sử dụng checklist này để theo dõi tiến độ test:

### Happy Path (4 cases)
- [ ] TC-01: Thêm bài học đầy đủ thông tin (Admin)
- [ ] TC-02: Thêm bài học đầy đủ thông tin (Teacher)
- [ ] TC-03: Thêm bài học chỉ có textContent
- [ ] TC-04: Thêm bài học chỉ có contentUrl

### Invalid Input (8 cases)
- [ ] TC-05: CourseId số âm
- [ ] TC-06: CourseId bằng 0
- [ ] TC-07: Thiếu title
- [ ] TC-08: Title bị rỗng
- [ ] TC-09: Thiếu orderIndex
- [ ] TC-10: OrderIndex nhỏ hơn 1
- [ ] TC-11: OrderIndex số âm
- [ ] TC-12: Request body trống

### Unauthorized (2 cases)
- [ ] TC-13: Không có Authorization header
- [ ] TC-14: Token không hợp lệ

### Forbidden (2 cases)
- [ ] TC-15: STUDENT role
- [ ] TC-16: INSTRUCTOR role

### Not Found (2 cases)
- [ ] TC-17: CourseId không tồn tại
- [ ] TC-18: CourseId là chuỗi

### Business Logic (4 cases)
- [ ] TC-19: Teacher thêm vào course không phải của mình
- [ ] TC-20: OrderIndex bị trùng
- [ ] TC-21: Thêm vào course bị vô hiệu hóa
- [ ] TC-22: ContentUrl không hợp lệ

---

**Total Test Cases: 22**
**Minimum Required: 3**
**Recommended: All 22 cases for comprehensive testing**
