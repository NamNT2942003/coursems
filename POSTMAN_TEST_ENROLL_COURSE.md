# Postman Test Cases - Enroll in Course API

## API Information
- **Endpoint**: `POST /api/v1/enrollments`
- **Description**: Đăng ký khóa học
- **Authorization**: Bearer Token (Required)
- **Required Role**: STUDENT
- **Content-Type**: application/json

## Base URL
```
http://localhost:8080/api/v1/enrollments
```

---

## Kết quả kiểm tra format response

**⚠️ Lưu ý:** Status code hiện tại là 200 OK, nhưng theo chuẩn REST nên là 201 CREATED cho việc tạo mới enrollment.

**✅ Format response ĐÚNG yêu cầu:**
- `success`: true
- `message`: "Đăng ký khóa học thành công"
- `data`: EnrollmentResponse object
- `errors`: null
- `timestamp`: Có, format `yyyy-MM-dd'T'HH:mm:ss`

**Response mẫu:**
```json
{
  "success": true,
  "message": "Đăng ký khóa học thành công",
  "data": {
    "enrollmentId": 1,
    "courseId": 1,
    "courseTitle": "Java Programming",
    "teacherName": "Nguyen Van A",
    "enrollmentDate": "2026-08-05T10:00:00",
    "status": "ACTIVE",
    "progressPercentage": 0
  },
  "errors": null,
  "timestamp": "2026-08-05T10:00:00"
}
```

---

## 8 Test Cases Quan Trọng

### 1. HAPPY PATH - Đăng ký khóa học thành công

#### TC-01: Đăng ký khóa học thành công
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Đăng ký khóa học thành công",
    "data": {
      "enrollmentId": 1,
      "courseId": 1,
      "courseTitle": "Java Programming",
      "teacherName": "Nguyen Van A",
      "enrollmentDate": "2026-08-05T10:00:00",
      "status": "ACTIVE",
      "progressPercentage": 0
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK (Nên đổi thành 201 CREATED)

---

#### TC-02: Đăng ký khóa học miễn phí
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 2
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": true,
    "message": "Đăng ký khóa học thành công",
    "data": {
      "enrollmentId": 2,
      "courseId": 2,
      "courseTitle": "Introduction to Programming",
      "teacherName": "Nguyen Van B",
      "enrollmentDate": "2026-08-05T10:00:00",
      "status": "ACTIVE",
      "progressPercentage": 0
    },
    "errors": null,
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 200 OK

---

### 2. INVALID INPUT - Dữ liệu đầu vào không hợp lệ

#### TC-03: Thiếu courseId (bắt buộc)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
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
        "field": "courseId",
        "message": "ID khóa học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-04: CourseId bị null
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": null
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
        "field": "courseId",
        "message": "ID khóa học không được để trống"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-05: CourseId không hợp lệ (số âm)
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": -1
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

### 3. UNAUTHORIZED - Thiếu hoặc sai token

#### TC-06: Không có Authorization header
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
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

#### TC-07: Token không hợp lệ
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer invalid.token.here
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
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

#### TC-08: User có role ADMIN cố gắng đăng ký
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <ADMIN_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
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

#### TC-09: User có role TEACHER cố gắng đăng ký
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <TEACHER_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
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

#### TC-10: CourseId không tồn tại trong hệ thống
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 999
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

### 6. BUSINESS LOGIC - Xung đột logic nghiệp vụ

#### TC-11: Đăng ký khóa học đã đăng ký trước đó
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 1
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Bạn đã đăng ký khóa học này rồi",
    "data": null,
    "errors": [
      {
        "field": "courseId",
        "message": "Bạn đã đăng ký khóa học này rồi"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 409 Conflict

---

#### TC-12: Đăng ký khóa học không được công bố
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 3
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không thể đăng ký khóa học chưa được công bố",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không thể đăng ký khóa học chưa được công bố"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

---

#### TC-13: Đăng ký khóa học đã bị vô hiệu hóa
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/enrollments`
- **Headers**:
  ```
  Authorization: Bearer <STUDENT_TOKEN>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "courseId": 4
  }
  ```
- **Expected Response**:
  ```json
  {
    "success": false,
    "message": "Không thể đăng ký khóa học đã bị vô hiệu hóa",
    "data": null,
    "errors": [
      {
        "field": null,
        "message": "Không thể đăng ký khóa học đã bị vô hiệu hóa"
      }
    ],
    "timestamp": "2026-08-05T10:00:00"
  }
  ```
- **Status Code**: 400 Bad Request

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
- URL: `{{BASE_URL}}/api/v1/enrollments`
- Header: `Authorization: Bearer {{STUDENT_TOKEN}}`

---

## Test Script (Postman Tests)
Thêm vào tab "Tests" trong Postman để validate response:

```javascript
// Validate response structure
pm.test("Status code is correct", function () {
    pm.response.to.have.status(200); // hoặc 201 nếu đã sửa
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
    pm.expect(jsonData.data).to.have.property("status");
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
- [ ] TC-01: Đăng ký khóa học thành công
- [ ] TC-02: Đăng ký khóa học miễn phí

### Invalid Input (3 cases)
- [ ] TC-03: Thiếu courseId
- [ ] TC-04: CourseId bị null
- [ ] TC-05: CourseId số âm

### Unauthorized (2 cases)
- [ ] TC-06: Không có Authorization header
- [ ] TC-07: Token không hợp lệ

### Forbidden (2 cases)
- [ ] TC-08: ADMIN role
- [ ] TC-09: TEACHER role

### Not Found (1 case)
- [ ] TC-10: CourseId không tồn tại

### Business Logic (3 cases)
- [ ] TC-11: Đăng ký khóa học đã đăng ký
- [ ] TC-12: Đăng ký khóa học chưa công bố
- [ ] TC-13: Đăng ký khóa học bị vô hiệu hóa

---

**Total Test Cases: 13**
**Minimum Required: 3**
**Recommended: All 13 cases for comprehensive testing**

**Lưu ý cải thiện:**
- Đổi status code từ 200 OK sang 201 CREATED để phù hợp với chuẩn REST API
