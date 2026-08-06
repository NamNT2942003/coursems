# Postman Test Cases - Update Lesson API

## API Information
- **Endpoint**: `PUT /api/v1/courses/lessons/{lessonId}`
- **Description**: Cập nhật thông tin bài học
- **Authorization**: Bearer Token (Required)
- **Required Role**: ADMIN hoặc TEACHER
- **Content-Type**: application/json

## Base URL
```
http://localhost:8080/api/v1/courses/lessons/{lessonId}
```

---

## Kết quả kiểm tra format response

**✅ Đúng format yêu cầu:**
- `success`: true
- `message`: "Cập nhật bài học thành công"
- `data`: LessonDetailResponse object
- `errors`: null
- `timestamp`: Có, format `yyyy-MM-dd'T'HH:mm:ss`
- **Status Code**: 200 OK (đúng chuẩn cho PUT update)

**Response mẫu:**
```json
{
  "success": true,
  "message": "Cập nhật bài học thành công",
  "data": {
    "lessonId": 1,
    "courseId": 1,
    "title": "Java Advanced - Updated",
    "contentUrl": "https://example.com/video1-updated.mp4",
    "textContent": "Nội dung bài học đã cập nhật",
    "orderIndex": 1,
    "isPublished": false,
    "createdAt": "05/08/2026 09:00:00",
    "updatedAt": "05/08/2026 10:00:00"
  },
  "errors": null,
  "timestamp": "2026-08-05T10:00:00"
}
```

---

## 8 Test Cases Quan Trọng

### 1. HAPPY PATH - Cập nhật bài học thành công

#### TC-01: Cập nhật bài học đầy đủ thông tin (Admin)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced - Updated",
    "contentUrl": "https://example.com/video1-updated.mp4",
    "textContent": "Nội dung bài học đã cập nhật",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Cập nhật bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Java Advanced - Updated",
      "contentUrl": "https://example.com/video1-updated.mp4",
      "textContent": "Nội dung bài học đã cập nhật",
      "orderIndex": 1,
      "isPublished": false,
      "createdAt": "05/08/2026 09:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

#### TC-02: Cập nhật bài học đầy đủ thông tin (Teacher)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Variables - Updated",
    "contentUrl": "https://example.com/video2-updated.mp4",
    "textContent": "Học về biến trong Java - cập nhật",
    "orderIndex": 2
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Cập nhật bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Java Variables - Updated",
      "contentUrl": "https://example.com/video2-updated.mp4",
      "textContent": "Học về biến trong Java - cập nhật",
      "orderIndex": 2,
      "isPublished": false,
      "createdAt": "05/08/2026 09:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

### 2. INVALID INPUT - Dữ liệu đầu vào không hợp lệ

#### TC-03: Thiếu title (bắt buộc)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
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

#### TC-04: LessonId không hợp lệ (số âm)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/-1`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "ID bài học phải là số dương",
    "data": null,
    "errors": [
      {
        "field": "lessonId",
        "message": "ID bài học phải là số dương"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-05: OrderIndex nhỏ hơn 1
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced",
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

### 3. UNAUTHORIZED - Thiếu hoặc sai token

#### TC-06: Không có Authorization header
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
- **Headers**:
  ```
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced",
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

### 4. FORBIDDEN - Không có quyền truy cập

#### TC-07: User có role STUDENT cố gắng cập nhật
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced",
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

#### TC-08: LessonId không tồn tại trong hệ thống
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/999`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "title": "Java Advanced",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không tìm thấy bài học với ID: 999",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không tìm thấy bài học với ID: 999"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 404 Not Found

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

### Request Configuration
Sử dụng cú pháp trong Postman:
- URL: `{{BASE_URL}}/api/v1/courses/lessons/1`
- Header: `Authorization: Bearer {{ADMIN_TOKEN}}`

---

## Test Script (Postman Tests)
Thêm vào tab "Tests" trong Postman để validate response:

```javascript
// Validate response structure
pm.test("Status code is correct", function () {
    pm.response.to.have.status(200); // 200 cho update thành công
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

### Happy Path (2 cases)
- [ ] TC-01: Cập nhật bài học (Admin)
- [ ] TC-02: Cập nhật bài học (Teacher)

### Invalid Input (3 cases)
- [ ] TC-03: Thiếu title
- [ ] TC-04: LessonId số âm
- [ ] TC-05: OrderIndex nhỏ hơn 1

### Unauthorized (1 case)
- [ ] TC-06: Không có Authorization header

### Forbidden (1 case)
- [ ] TC-07: STUDENT role

### Not Found (1 case)
- [ ] TC-08: LessonId không tồn tại

---

**Total Test Cases: 8**
**Minimum Required: 3**
**Recommended: All 8 cases for comprehensive testing**
