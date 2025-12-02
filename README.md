## Demo Spring Boot REST API (JWT + RBAC)

Ứng dụng demo REST API viết bằng **Spring Boot 3** với:
- **JWT Authentication** (login, register, đổi mật khẩu)
- **Role-based access control** với `USER` và `ADMIN`
- Quản lý **Employees, Customers, Orders** dùng **Spring Data JPA** + **MySQL**

### 1. Công nghệ sử dụng

- **Java**: 17  
- **Spring Boot**: 3.5.7  
- **Spring Web, Spring Data JPA, Spring Security**  
- **Validation**: `spring-boot-starter-validation`  
- **CSDL**: MySQL  
- **JWT**: `io.jsonwebtoken (jjwt)`  
- **Hash mật khẩu**: `BCrypt` (`org.mindrot:jbcrypt`)  
- **Test**: JUnit 5, Mockito, `spring-security-test`

### 2. Cấu hình chạy

Sửa `src/main/resources/application.properties` cho phù hợp với môi trường của bạn:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/jbl05?useSSL=false
spring.datasource.username=root
spring.datasource.password=Admin@123

spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update

jwt.secret=...  # chuỗi Base64 >= 32 bytes
jwt.exp-minutes=60
```

### 3. Chạy ứng dụng

Trong thư mục project:

```bash
mvn clean install
mvn spring-boot:run
```

Mặc định ứng dụng chạy tại: `http://localhost:8080`

### 4. Các API chính

#### 4.1. Auth (`/api/auth`)

- **Đăng ký**  
  - `POST /api/auth/register`  
  - Body: `RegisterRequest` (username, password, role)  
  - Trả về: `RegisterResponse`

  **Ví dụ request:**

  ```json
  POST /api/auth/register
  {
    "username": "admin01",
    "password": "Admin@123",
    "role": "ADMIN"
  }
  ```

  **Ví dụ response 200:**

  ```json
  {
    "username": "admin01",
    "role": "ADMIN"
  }
  ```

- **Đăng nhập**  
  - `POST /api/auth/login`  
  - Trả về: `AuthResponse` chứa `token` JWT  
  - Dùng token này cho các request bảo vệ:  
    - Header: `Authorization: Bearer <token>`

- **Đổi mật khẩu**  
  - `POST /api/auth/change-password`  
  - Yêu cầu đã đăng nhập (JWT hợp lệ)

  **Ví dụ request:**

  ```json
  POST /api/auth/change-password
  Authorization: Bearer <token>
  {
    "oldPassword": "Admin@123",
    "newPassword": "NewPass@123",
    "confirmNewPassword": "NewPass@123"
  }
  ```

#### 4.2. Employees (`/api/employees`)

Bảo vệ bởi **role**:
- `GET /api/employees` – `USER` hoặc `ADMIN`
- `GET /api/employees/{id}` – `USER` hoặc `ADMIN`
- `POST /api/employees` – chỉ `ADMIN`
- `PUT /api/employees/{id}` – chỉ `ADMIN`
- `DELETE /api/employees/{id}` – chỉ `ADMIN`

Annotation chính trong `EmployeeController`:
- `@PreAuthorize("hasAnyRole('USER','ADMIN')")` cho các API đọc
- `@PreAuthorize("hasRole('ADMIN')")` cho các API ghi

**Ví dụ tạo mới nhân viên (ADMIN):**

```json
POST /api/employees
Authorization: Bearer <admin-token>
{
  "lastname": "Nguyen",
  "firstname": "Alice",
  "birthdate": "1999-01-01",
  "supervisor": null
}
```

**Ví dụ response 201:**

```json
{
  "id": 1,
  "lastname": "Nguyen",
  "firstname": "Alice",
  "birthdate": "1999-01-01",
  "supervisor": null
}
```

**Ví dụ GET danh sách:**

```json
GET /api/employees
Authorization: Bearer <user-or-admin-token>

[
  {
    "id": 1,
    "lastname": "Nguyen",
    "firstname": "Alice",
    "birthdate": "1999-01-01",
    "supervisor": null
  },
  {
    "id": 2,
    "lastname": "Tran",
    "firstname": "Bob",
    "birthdate": "1998-02-02",
    "supervisor": 1
  }
]
```

#### 4.3. Customers (`/api/customers`)

CRUD cơ bản cho khách hàng:
- `GET /api/customers`
- `GET /api/customers/{id}`
- `POST /api/customers`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`

**Ví dụ tạo mới customer:**

```json
POST /api/customers
{
  "customerName": "ABC Company",
  "contactName": "John Doe",
  "address": "123 Main St",
  "city": "Hanoi",
  "postalCode": "100000",
  "country": "Vietnam"
}
```

**Ví dụ response 201:**

```json
{
  "id": 1,
  "customerName": "ABC Company",
  "contactName": "John Doe",
  "address": "123 Main St",
  "city": "Hanoi",
  "postalCode": "100000",
  "country": "Vietnam"
}
```

#### 4.4. Orders (`/api/orders`)

- `GET /api/orders` – danh sách đơn hàng  
- `GET /api/orders/{id}` – chi tiết đơn hàng  
- `GET /api/orders/employee/{employeeId}` – đơn hàng theo nhân viên  
- `GET /api/orders/details/employee/{employeeId}` – đơn + thông tin nhân viên (dùng DTO `OrderDetails`)  
- `POST /api/orders` – tạo đơn  
- `PUT /api/orders/{id}` – cập nhật  
- `DELETE /api/orders/{id}` – xóa

**Ví dụ tạo mới order:**

```json
POST /api/orders
{
  "orderDate": "2025-01-01T10:30:00",
  "employeeId": 1,
  "customerId": 1
}
```

**Ví dụ response 201:**

```json
{
  "id": 10,
  "orderDate": "2025-01-01T10:30:00",
  "employeeId": 1,
  "customerId": 1
}
```

**Ví dụ GET chi tiết order:**

```json
GET /api/orders/10

{
  "id": 10,
  "orderDate": "2025-01-01T10:30:00",
  "employeeId": 1,
  "customerId": 1
}
```

### 5. Bảo mật & phân quyền

- Kích hoạt:
  - `@EnableWebSecurity`
  - `@EnableMethodSecurity` trong `SecurityConfig`
- `SecurityConfig`:
  - Cho phép `"/api/auth/**"` và `"/actuator/**"` không cần login
  - Các URL khác yêu cầu JWT hợp lệ
- Filter JWT: `JwtAuthenticationFilter` đọc header `Authorization`, validate token, load `UserDetails` và set vào `SecurityContext`.

### 6. Kiểm thử

Chạy toàn bộ test:

```bash
mvn test
```

Các test chính:
- `EmployeeServiceTest` – kiểm thử nghiệp vụ CRUD cho Employee (mock repository + mapper)

### 7. Hướng dẫn nhanh dùng Postman

1. **Đăng ký user ADMIN** qua `POST /api/auth/register`.  
2. **Đăng nhập** `POST /api/auth/login` để lấy `token`.  
3. Với các API cần bảo vệ (ví dụ `GET /api/employees`):  
   - Thêm header: `Authorization: Bearer <token>`  
4. Thử với role `USER` và `ADMIN` để thấy khác biệt quyền trên `employees`.

---

Nếu bạn muốn mình bổ sung phần ERD hoặc ví dụ cụ thể về body request/response cho từng API, hãy nói rõ mình sẽ thêm vào README.


