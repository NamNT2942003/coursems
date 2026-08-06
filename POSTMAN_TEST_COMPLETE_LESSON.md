# Postman Test Cases - Complete Lesson API

## API Information
- **Endpoint**: `POST /api/v1/enrollments/{enrollmentId}/complete_lesson/{lessonId}`
- **Description**: Đánh dấu bài học đã hoàn thành
- **Authorization**: Bearer Token (Required)
- **Required Role**: STUDENT
- **Parameters**: enrollmentId và lessonId trong URL path

## Base URL
```
http://localhost:8080/api/v1/enrollments/{enrollmentId}/complete_lesson/{lessonId}
```

---

## Kết quả kiểm tra format response

**✅ Đúng format yêu cầu:**
- `success`: true
- `message`: "Hoàn thành bài học thành công"
- `data`: EnrollmentDetailResponse object (chứa thông tin enrollment và progress)
- `errors`: null
- `timestamp`: Có, format `yyyy-MM-dd'T'HH:mm:ss`
- **Status Code**: 200 OK

**Response mẫu:**
```json
{
  "success": true,
  "message": "Hoàn thành bài học thành công",
  "data": {
    "enrollmentId": 1,
    "courseId": 1,
    "courseTitle": "Java Programming",
    "status": "ACTIVE",
    "progressPercentage": 33.33,
    "lessonsProgress": [
      {
        "lessonId": 1,
        "title": "Introduction to Java",
        "isCompleted": true,
        "completedAt": "2026-08-05T10:00:00"
      },
      {
        "lessonId": 2,
        "title": "Java Variables",
        "isCompleted": false,
        "completedAt": null
      },
      {
        "lessonId": 3,
        "title": "Java Methods",
        "isCompleted": false,
        "completedAt": null
      }
    ]
  },
  "errors": null,
  "timestamp": "2026-08-05T10:00:00"
}
```

---

## 10 Test Cases Quan Trọng

### 1. HAPPY PATH - Hoàn thành bài học thành công

#### TC-01: Hoàn thành bài học thành công
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Body**: (Không cần body)
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Hoàn thành bài học thành công",
    "data": {
      "enrollmentId": 1,
      "courseId": 1,
      "courseTitle": "Java Programming",
      "status": "ACTIVE",
      "progressPercentage": 33.33,
      "lessonsProgress": [
        {
          "lessonId": 1,
          "title": "Introduction to Java",
          "isCompleted": true,
          "completedAt": "2026-08-05T10:00:00"
        },
        {
          "lessonId": 2,
          "title": "Java Variables",
          "isCompleted": false,
          "completedAt": null
        },
        {
          "lessonId": 3,
          "title": "Java Methods",
          "isCompleted": false,
          "completedAt": null
        }
      ]
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

#### TC-02: Hoàn thành bài học thứ 2 trong cùng khóa học
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/2`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Body**: (Không cần body)
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Hoàn thành bài học thành công",
    "data": {
      "enrollmentId": 1,
      "courseId": 1,
      "courseTitle": "Java Programming",
      "status": "ACTIVE",
      "progressPercentage": 33.33,
      "lessonsProgress": [
        {
          "lessonId": 1,
          "title": "Introduction to Java",
          "isCompleted": true,
          "completedAt": "2026-08-05T10:00:00"
        },
        {
          "lessonId": 2,
          "title": "Java Variables",
          "isCompleted": false,
          "completedAt": null
        },
        {
          "lessonId": 3,
          "title": "Java Methods",
          "isCompleted": false,
          "completedAt": null
        }
      ]
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

### 2. INVALID INPUT - Dữ liệu đầu vào không hợp lệ

#### TC-03: EnrollmentId không hợp lệ (số âm)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/-1/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "ID đăng ký phải là số dương",
    "data": null,
    "errors": [
      {
        "field": "enrollmentId",
        "message": "ID đăng ký phải là số dương"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-04: LessonId không hợp lệ (số âm)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/-1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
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

#### TC-05: EnrollmentId bằng 0
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/0/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "ID đăng ký phải là số dương",
    "data": null,
    "errors": [
      {
        "field": "enrollmentId",
        "message": "ID đăng ký phải là số dương"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

### 3. UNAUTHORIZED - Thiếu hoặc sai token

#### TC-06: Không có Authorization header
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1`
- **Headers**: (không có Authorization)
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

#### TC-07: Token không hợp lệ
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer invalid.token.here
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

#### TC-08: User có role ADMIN cố gắng hoàn thành bài học
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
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

#### TC-09: User có role TEACHER cố gắng hoàn thành bài học
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN>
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

#### TC-10: EnrollmentId không tồn tại trong hệ thống
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/999/complete_lesson/1`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không tìm thấy đăng ký với ID: 999",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không tìm thấy đăng ký với ID: 999"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 404 Not Found

---

#### TC-11: LessonId không tồn tại trong hệ thống
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/999`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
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

#### TC-12: Hoàn thành bài học không thuộc enrollment
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/5` (lessonId=5 không thuộc enrollmentId=1)
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bài học không thuộc khóa học đã đăng ký",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Bài học không thuộc khóa học đã đăng ký"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-13: Hoàn thành bài học đã hoàn thành trước đó
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/1` (đã hoàn thành từ trước)
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bài học này đã được hoàn thành rồi",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Bài học này đã được hoàn thành rồi"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 409 Conflict

---

#### TC-14: Hoàn thành bài học không được công bố
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/1/complete_lesson/3` (lesson chưa publish)
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không thể hoàn thành bài học chưa được công bố",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không thể hoàn thành bài học chưa được công bố"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-15: Student hoàn thành bài học của enrollment khác
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments/2/complete_lesson/1` (enrollmentId=2 là của student khác)
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN_1>
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bạn không có quyền hoàn thành bài học này",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Bạn không có quyền hoàn thành bài học này"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 403 Forbidden

---

## Cách lấy Token cho Test

### 1. Đăng nhập để lấy STUDENT Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "student01",
    "password": "password123"
  }
  ```
- Copy token từ response và thay vào `<STUDENT_TOKEN>`

### 2. Đăng nhập để lấy ADMIN Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- Copy token từ response và thay vào `<ADMIN_TOKEN>`

### 3. Đăng nhập để lấy TEACHER Token
- **Endpoint**: `POST /api/v1/auth/login`
- **Body**:
  ```json
  {
    "username": "teacher01",
    "password": "password123"
  }
  ```
- Copy token từ response và thay vào `<TEACHER_TOKEN>`

---

## Postman Collection Setup

### Environment Variables
Tạo các biến môi trường trong Postman:

| Variable Name | Initial Value | Description |
|---------------|---------------|-------------|
| `BASE_URL` | `http://localhost:8080` | Base URL của API |
| `STUDENT_TOKEN` | - | Token của user STUDENT |
| `ADMIN_TOKEN` | - | Token của user ADMIN |
| `TEACHER_TOKEN` | - | Token của user TEACHER |

### Request Configuration
Sử dụng cú pháp trong Postman:
- URL: `{{BASE_URL}}/api/v1/enrollments/1/complete_lesson/1`
- Header: `Authorization: Bearer {{STUDENT_TOKEN}}`

---

## Test Script (Postman Tests)
Thêm vào tab "Tests" trong Postman để validate response:

```javascript
// Validate response structure
pm.test("Status code is correct", function () {
    pm.response.to.have.status(200); // 200 cho thành công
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
    pm.expect(jsonData.data).to.have.property("enrollmentId");
    pm.expect(jsonData.data).to.have.property("courseId");
    pm.expect(jsonData.data).to.have.property("progressPercentage");
    pm.expect(jsonData.data).to.have.property("lessonsProgress");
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
- [ ] TC-01: Hoàn thành bài học thành công
- [ ] TC-02: Hoàn thành bài học thứ 2

### Invalid Input (3 cases)
- [ ] TC-03: EnrollmentId số âm
- [ ] TC-04: LessonId số âm
- [ ] TC-05: EnrollmentId bằng 0

### Unauthorized (2 cases)
- [ ] TC-06: Không có Authorization header
- [ ] TC-07: Token không hợp lệ

### Forbidden (2 cases)
- [ ] TC-08: ADMIN role
- [ ] TC-09: TEACHER role

### Not Found (2 cases)
- [ ] TC-10: EnrollmentId không tồn tại
- [ ] TC-11: LessonId không tồn tại

### Business Logic (4 cases)
- [ ] TC-12: Bài học không thuộc enrollment
- [ ] TC-13: Bài học đã hoàn thành
- [ ] TC-14: Bài học chưa công bố
- [ ] TC-15: Student hoàn thành của enrollment khác

---

**Total Test Cases: 15**
**Minimum Required: 3**
**Recommended: All 15 cases for comprehensive testing**
