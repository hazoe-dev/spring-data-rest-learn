# Spring Data REST

Mình chia làm **3 tầng**:

* 🔴 **Bắt buộc phải biết (không biết là dùng sai)**
* 🟡 **Nên biết (dùng cho đúng & đỡ đau khổ)**
* 🟢 **Nâng cao (để kiểm soát & customize)**

---

# 🔴 I. Core

## 1️⃣ Spring Data REST là gì 

* Tự động expose **Repository → REST API**
* Không cần viết `@RestController`
* API được tạo dựa trên:

    * Entity
    * Repository
    * Relationship

👉 Nếu bạn muốn **toàn quyền kiểm soát API** → **đừng dùng Spring Data REST**

---

## 2️⃣ HATEOAS & `_links` 

* Response **không phải JSON thuần**
* Dùng **HAL format**
* `_links` được gửi **kèm trong response**
* Client phải **follow links**, không hard-code URL

📌 Nếu không hiểu `_links` → dùng Spring Data REST là **sai tư duy**

---

## 3️⃣ Endpoint structure mặc định

Bạn **phải thuộc**:

| Method | Endpoint         |
| ------ | ---------------- |
| GET    | `/entities`      |
| GET    | `/entities/{id}` |
| POST   | `/entities`      |
| PUT    | `/entities/{id}` |
| PATCH  | `/entities/{id}` |
| DELETE | `/entities/{id}` |

Ví dụ:

```http
GET /books
POST /books
DELETE /books/1
```

---

## 4️⃣ Paging & Sorting (luôn có)

Spring Data REST **luôn bật paging**:

```http
GET /books?page=0&size=10&sort=title,asc
```

👉 Và paging link nằm trong:

```json
_links.next.href
```

---

## 5️⃣ Repository events (CRUD lifecycle)

Phải biết các event này:

* `BeforeCreate`
* `AfterCreate`
* `BeforeSave`
* `AfterSave`
* `BeforeDelete`
* `AfterDelete`

👉 Dùng để:

* validate
* set field
* chặn thao tác

---

## 6️⃣ Exposure control (rất quan trọng)

Mặc định:

* **Expose tất cả Repository**
* **Expose tất cả method**

Phải biết cách:

* Ẩn repository
* Disable method (`DELETE`, `PUT`, …)

```java
@RepositoryRestResource(exported = false)
```

---

# 🟡 II. NÊN BIẾT (DÙNG CHO ĐÚNG)

## 7️⃣ Quan hệ Entity (JPA relationship)

* `@OneToMany`
* `@ManyToOne`
* Quan hệ được expose thành **link**

```json
"_links": {
  "author": { "href": "/books/1/author" }
}
```

👉 Không serialize nested object như DTO

---

## 8️⃣ Search endpoints

Repository method:

```java
List<Book> findByTitleContaining(String title);
```

→ tự động có:

```http
GET /books/search/findByTitleContaining?title=java
```

---

## 9️⃣ Projection & Excerpt

Giảm data trả về:

```java
@Projection(name = "summary", types = Book.class)
```

```http
GET /books?projection=summary
```

---

## 1️⃣0️⃣ Validation

* Bean Validation (`@NotNull`, `@Size`)
* Trigger khi POST / PUT
* Error trả về dạng HAL

---

# 🟢 III. NÂNG CAO / KIỂM SOÁT

## 1️⃣1️⃣ Customize path & rel

```java
@RepositoryRestResource(
  path = "my-books",
  collectionResourceRel = "items"
)
```

---

## 1️⃣2️⃣ Security

* Spring Security
* Method-level security
* Disable unsafe methods

---

## 1️⃣3️⃣ Spring Data REST vs Spring MVC (phải phân biệt)

| Spring Data REST | Spring MVC   |
| ---------------- | ------------ |
| Auto API         | Manual API   |
| HATEOAS          | JSON thuần   |
| Ít control       | Full control |
| Demo / admin     | Production   |

---

# 🔥 IV. Tổng kết

> ❌ **Nếu bạn cần:**
>
> * API cho mobile app
> * Response JSON sạch
> * Versioning
> * Business logic phức tạp
>
> 👉 **KHÔNG dùng Spring Data REST**

> ✅ **Dùng Spring Data REST khi:**
>
> * CRUD đơn giản
> * Admin API
> * Demo / PoC
> * Internal tool

## ❓ V. Trong thực tế khi nào người ta mới dùng Spring Data REST?

👉 **Rất hiếm trong production core system**

Spring Data REST **KHÔNG phải default choice** cho backend production hiện nay.

---

### ✅ 1️⃣ Người ta dùng Spring Data REST khi nào?

#### 🔹 1. Admin / Back-office / Internal tools

Ví dụ:

* Admin quản lý user
* CMS nội bộ
* Dashboard CRUD

**Lý do dùng:**

* CRUD đơn giản
* Không cần JSON đẹp
* Client có thể follow link
* Thay đổi DB không cần sửa frontend nhiều

👉 **Tiết kiệm thời gian viết controller**

#### 🔹 2. Rapid prototyping / PoC / Demo

Ví dụ:

* Demo idea cho khách
* Bài tập
* Hackathon
* Proof of Concept

**Lý do dùng:**

* 10 phút có API
* Có sẵn paging, sorting, search
* Không cần nghĩ design API

### 🔹 3. Generic CRUD system

Ví dụ:

* Inventory system
* HR internal
* CRM nội bộ

👉 Dữ liệu đơn giản, nghiệp vụ ít

#### 🔹 4. Hypermedia-driven client (hiếm)

Ví dụ:

* Generic REST client
* HAL browser
* Tool tự khám phá API

📌 Nhưng **rất hiếm frontend/mobile dùng đúng HATEOAS**

### ❌ Khi nào KHÔNG nên dùng Spring Data REST (quan trọng hơn)

#### 🚫 1. Mobile app / SPA frontend

❌ Frontend ghét:

* `_links`
* `_embedded`
* HAL format
* Nested paging

👉 Muốn JSON sạch, phẳng, DTO rõ ràng

#### 🚫 2. Business logic phức tạp

Ví dụ:

* Order → Payment → Inventory → Notification
* Workflow nhiều bước

👉 Spring Data REST chỉ giỏi CRUD, **không giỏi nghiệp vụ**

#### 🚫 3. Public API / API versioning

❌ Spring Data REST:

* Khó versioning
* API dễ bị “lộ” DB structure
* Khó backward compatibility

#### 🚫 4. Microservice-to-microservice

❌ HATEOAS không cần thiết
❌ Hard to debug
❌ Overhead

#### 🚫 5. Team lớn / API contract nghiêm ngặt

* FE & BE cần contract rõ
* Swagger / OpenAPI
* DTO chuẩn

👉 Spring Data REST **không phù hợp**


### ⚖️ So sánh quyết định nhanh

| Trường hợp         | Nên dùng           |
| ------------------ | ------------------ |
| CRUD nhanh         | ✅ Spring Data REST |
| Admin nội bộ       | ✅                  |
| Demo / học         | ✅                  |
| Mobile API         | ❌                  |
| Core backend       | ❌                  |
| Nghiệp vụ phức tạp | ❌                  |

---

### 🎯 Kết luận

> **Spring Data REST is typically used for rapid development 
> of simple CRUD-based APIs, internal admin tools, or prototypes. 
> It is rarely used for core production APIs where full control over API design,
> DTOs, and business logic is required.**



