# Postman Test Cases - Update Lesson Status API

## API Information
- **Endpoint**: `PUT /api/v1/courses/lessons/{lessonId}/publish`
- **Description**: Cập nhật trạng thái công bố bài học (publish/unpublish)
- **Authorization**: Bearer Token (Required)
- **Required Role**: ADMIN hoặc TEACHER
- **Content-Type**: application/json

## Base URL
```
http://localhost:8080/api/v1/courses/lessons/{lessonId}/publish
```

---

## Kết quả kiểm tra format response

**✅ Đúng format yêu cầu:**
- `success`: true
- `message**: "Cập nhật trạng thái bài học thành công"
- `data`: LessonDetailResponse object
- `errors`: null
- `timestamp`: Có, format `yyyy-MM-dd'T'HH:mm:ss`
- **Status Code**: 200 OK (đúng chuẩn cho PUT update)

**Response mẫu:**
```json
{
  "success": true,
  "message": "Cập nhật trạng thái bài học thành công",
  "data": {
    "lessonId": 1,
    "courseId": 1,
    "title": "Introduction to Java",
    "contentUrl": "https://example.com/video1.mp4",
    "textContent": "Nội dung bài học",
    "orderIndex": 1,
    "isPublished": true,
    "createdAt": "05/08/2026 09:00:00",
    "updatedAt": "05/08/2026 10:00:00"
  },
  "errors": null,
  "timestamp": "2026-08-05T10:00:00"
}
```

---

## 8 Test Cases Quan Trọng

### 1. HAPPY PATH - Cập nhật trạng thái thành công

#### TC-01: Publish bài học (isPublished = true)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Cập nhật trạng thái bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Introduction to Java",
      "contentUrl": "https://example.com/video1.mp4",
      "textContent": "Nội dung bài học",
      "orderIndex": 1,
      "isPublished": true,
      "createdAt": "05/08/2026 09:00:00",
      "updatedAt": "05/08/2026 10:00:00"
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

#### TC-02: Unpublish bài học (isPublished = false)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": false
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Cập nhật trạng thái bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Introduction to Java",
      "contentUrl": "https://example.com/video1.mp4",
      "textContent": "Nội dung bài học",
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

#### TC-03: Teacher publish bài học của mình
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Cập nhật trạng thái bài học thành công",
    "data": {
      "lessonId": 1,
      "courseId": 1,
      "title": "Introduction to Java",
      "contentUrl": "https://example.com/video1.mp4",
      "textContent": "Nội dung bài học",
      "orderIndex": 1,
      "isPublished": true,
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

#### TC-04: isPublished bị null
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": null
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
        "field": "isPublished",
        "message": "Trạng thái hiển thị (isPublished) không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-05: Thiếu trường isPublished trong request body
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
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
        "field": "isPublished",
        "message": "Trạng thái hiển thị (isPublished) không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-06: LessonId không hợp lệ (số âm)
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/-1/publish`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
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

### 3. UNAUTHORIZED - Thiếu hoặc sai token

#### TC-07: Không có Authorization header
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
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

#### TC-08: User có role STUDENT cố gắng cập nhật
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/1/publish`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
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

#### TC-09: LessonId không tồn tại trong hệ thống
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/999/publish`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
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

### 6. BUSINESS LOGIC - Xung đột logic nghiệp vụ

#### TC-10: Teacher cập nhật bài học không phải của mình
- **Method**: PUT
- **URL**: `http://localhost:8080/api/v1/courses/lessons/2/publish` (lessonId=2 là bài học của teacher khác)
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN_1>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "isPublished": true
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bạn không có quyền cập nhật bài học này",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Bạn không có quyền cập nhật bài học này"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 403 Forbidden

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
- URL: `{{BASE_URL}}/api/v1/courses/lessons/1/publish`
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
    pm.expect(jsonData.data).to.have.property("isPublished");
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

### Happy Path (3 cases)
- [ ] TC-01: Publish bài học (isPublished = true)
- [ ] TC-02: Unpublish bài học (isPublished = false)
- [ ] TC-03: Teacher publish bài học của mình

### Invalid Input (3 cases)
- [ ] TC-04: isPublished bị null
- [ ] TC-05: Thiếu trường isPublished
- [ ] TC-06: LessonId số âm

### Unauthorized (1 case)
- [ ] TC-07: Không có Authorization header

### Forbidden (1 case)
- [ ] TC-08: STUDENT role

### Not Found (1 case)
- [ ] TC-09: LessonId không tồn tại

### Business Logic (1 case)
- [ ] TC-10: Teacher cập nhật bài học không phải của mình

---

**Total Test Cases: 10**
**Minimum Required: 3**
**Recommended: All 10 cases for comprehensive testing**
