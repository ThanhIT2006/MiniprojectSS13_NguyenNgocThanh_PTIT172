# TechNova Smart E-Shop API

Backend Spring Boot cho đồ án AI-assisted System Analysis & Web Service Development.

## Công nghệ

- Java 21
- Spring Boot 3.3.5
- Spring Security 6 + JWT
- Spring Data JPA/Hibernate
- MySQL
- Bean Validation

## Cách chạy

1. Tạo MySQL database `technova_shop` hoặc để URL tự tạo database.
2. Cập nhật `src/main/resources/application.properties` nếu username/password MySQL khác.
3. Chạy:

```bash
mvn spring-boot:run
```

## API chính

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/public/products`
- `POST /api/v1/orders`
- `GET /api/v1/orders/me`
- `POST /api/v1/orders/{id}/pay`
- `POST /api/v1/admin/products` - role `STAFF` hoặc `MANAGER`
- `PUT /api/v1/admin/products/{id}` - role `STAFF` hoặc `MANAGER`
- `DELETE /api/v1/admin/products/{id}` - role `STAFF` hoặc `MANAGER`
- `PUT /api/v1/admin/users/{id}/roles` - role `MANAGER`
- `GET /api/v1/admin/reports/revenue` - role `MANAGER`

## Tài khoản demo

- Manager: `manager@technova.com`
- Password: `Manager@123`

## Ghi chú N+1 Query

- Entity relationships đều dùng `FetchType.LAZY`.
- Repository dùng `@EntityGraph` ở các truy vấn cần đọc quan hệ:
  - `UserRepository.findWithRolesByEmail`
  - `UserRepository.findWithRolesById`
  - `OrderRepository.findWithItemsById`
  - `OrderRepository.findByUserIdOrderByCreatedAtDesc`
- `spring.jpa.open-in-view=false` để tránh lazy loading ngoài transaction.
