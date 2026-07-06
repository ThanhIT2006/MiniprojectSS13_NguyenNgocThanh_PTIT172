# AI Prompt Log - TechNova Smart E-Shop

## 1. Business Analysis - Role Prompting

**Prompt 01**

Bạn hãy đóng vai Senior Business Analyst có kinh nghiệm phân tích hệ thống thương mại điện tử. Dựa trên yêu cầu thô sau của khách hàng TechNova, hãy bóc tách thành Actors, Functional Requirements và Non-functional Requirements. Hãy viết rõ ràng, có mã FR/NFR, tránh bỏ sót phân quyền Admin.

Yêu cầu thô:
"Tôi muốn một cái hệ thống web để bán hàng. Khách hàng có thể lên đó xem điện thoại, laptop, bỏ vào giỏ hàng rồi thanh toán. Cơ mà trước khi mua họ phải đăng ký tài khoản và đăng nhập nhé. Hệ thống phải bảo mật, không được để lộ thông tin khách. Về phần nhân viên của tôi, họ cần một trang quản trị (Admin). Trong đó, nhân viên kho thì chỉ được thêm, sửa, xóa sản phẩm. Còn quản lý (Manager) thì được xem thống kê doanh thu và cấp quyền cho nhân viên khác. Khách hàng tuyệt đối không được mò vào trang của Admin. Hệ thống sau này dự kiến có hàng chục ngàn người truy cập cùng lúc nên API phải chạy nhanh, cơ sở dữ liệu không được sập."

**AI Output Summary**

- Actors: Guest, Customer, Staff, Manager, System Admin/Security Service.
- FR: đăng ký, đăng nhập, xem sản phẩm, giỏ hàng, đặt hàng/thanh toán, quản lý sản phẩm, xem doanh thu, cấp quyền.
- NFR: bảo mật, RBAC, hiệu năng, khả năng mở rộng, ổn định CSDL, JSON error response.

## 2. UML Design - Mermaid

**Prompt 02**

Từ danh sách actor và FR ở trên, hãy sinh mã Mermaid cho Use Case Diagram tổng quan của hệ thống Smart E-Shop. Sơ đồ phải thể hiện rõ Guest/Customer/Staff/Manager và các quyền của từng nhóm.

**AI Output Mermaid**

```mermaid
flowchart LR
    Guest[Guest] --> UC1((View public products))
    Guest --> UC2((Register account))
    Guest --> UC3((Login))
    Customer[Customer] --> UC1
    Customer --> UC4((Manage cart))
    Customer --> UC5((Create order / checkout))
    Staff[Staff] --> UC6((Create product))
    Staff --> UC7((Update product))
    Staff --> UC8((Delete product))
    Manager[Manager] --> UC6
    Manager --> UC7
    Manager --> UC8
    Manager --> UC9((View revenue report))
    Manager --> UC10((Assign roles to employees))
```

**Prompt 03**

Hãy sinh mã Mermaid ERD cho database lõi của TechNova gồm Users, Roles, Products, Orders, Order_Items. Phải thể hiện quan hệ N-N User-Role thông qua bảng user_roles, User 1-N Orders, Order 1-N Order_Items, Product 1-N Order_Items.

**AI Output Mermaid**

```mermaid
erDiagram
    USERS ||--o{ ORDERS : places
    USERS }o--o{ ROLES : has
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : appears_in

    USERS {
      bigint id PK
      varchar full_name
      varchar email UK
      varchar password
      boolean enabled
      datetime created_at
    }
    ROLES {
      bigint id PK
      varchar name UK
    }
    PRODUCTS {
      bigint id PK
      varchar name
      varchar category
      decimal price
      int stock_quantity
      varchar description
      boolean active
    }
    ORDERS {
      bigint id PK
      bigint user_id FK
      varchar status
      decimal total_amount
      datetime created_at
    }
    ORDER_ITEMS {
      bigint id PK
      bigint order_id FK
      bigint product_id FK
      int quantity
      decimal unit_price
    }
```

## 3. SRS Creation

**Prompt 04**

Bạn hãy tổng hợp toàn bộ phân tích TechNova thành tài liệu SRS theo chuẩn IEEE. Tài liệu cần có Scope, Overall Description, Product Perspective, User Classes, Functional Requirements, Non-functional Requirements, External Interface Requirements, Data Requirements, Security Requirements, Performance Requirements và Acceptance Criteria. Hãy viết bằng tiếng Việt, văn phong học thuật nhưng dễ đọc.

**AI Output Summary**

AI tạo bản SRS gồm phạm vi hệ thống Smart E-Shop, mô tả người dùng, FR/NFR chi tiết, ràng buộc bảo mật RBAC, yêu cầu API JSON, MySQL database, và tiêu chí nghiệm thu theo vai trò.

## 4. AI-Assisted Coding - Entity/JPA

**Prompt 05**

Đóng vai Senior Spring Boot Developer. Từ ERD TechNova, hãy sinh các Entity JPA/Hibernate cho Users, Roles, Products, Orders, Order_Items. Yêu cầu bắt buộc: mọi quan hệ collection hoặc many-to-one đều phải cân nhắc N+1 Query; mặc định dùng FetchType.LAZY; không bật EAGER tùy tiện.

**Correction Prompt 06**

Hãy rà soát lại thiết kế Entity để xử lý triệt để N+1 Query. Sinh Repository dùng @EntityGraph cho các truy vấn cần load User.roles, Order.items và OrderItem.product. Đồng thời tắt Open Session In View bằng `spring.jpa.open-in-view=false`.

## 5. AI-Assisted Coding - Security/RBAC

**Prompt 07**

Hãy sinh cấu hình Spring Security 6 với JWT cho TechNova. Phân quyền route như sau:
- `/api/v1/public/**`: permit all
- `/api/v1/admin/products/**`: role STAFF hoặc MANAGER
- `/api/v1/admin/users/**`: role MANAGER
- `/api/v1/admin/reports/**`: role MANAGER
Yêu cầu stateless session, BCrypt password, JWT expiration, filter đọc Authorization Bearer token.

**Correction Prompt 08**

Spring Security thường trả HTML hoặc response mặc định. Hãy bổ sung Custom AuthenticationEntryPoint cho lỗi 401 và AccessDeniedHandler cho lỗi 403, response JSON gồm timestamp, status, error, message, path.

## 6. AI-Assisted Coding - Business Logic

**Prompt 09**

Sinh các tầng Controller, Service, DTO cho TechNova theo Layered Architecture. Controller không chứa business logic. DTO phải có Bean Validation: tên sản phẩm không trống, giá > 0, số lượng tồn kho >= 0, email hợp lệ, password tối thiểu 8 ký tự.

**Correction Prompt 10**

Hãy thêm GlobalExceptionHandler để gom lỗi validation, lỗi nghiệp vụ và not found thành JSON. Kiểm tra lại các endpoint tạo sản phẩm, cập nhật sản phẩm, tạo đơn hàng, đăng ký, đăng nhập, cấp quyền và xem doanh thu.

## 7. Final Review Prompt

Hãy review source code TechNova theo rubric: Prompt Engineering, SRS, Clean Code, N+1 Query, Security JWT/RBAC. Chỉ ra các điểm đã đáp ứng và các điểm cần nhấn mạnh trong README để giảng viên dễ chấm.
