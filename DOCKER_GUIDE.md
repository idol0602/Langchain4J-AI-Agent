# 🐳 Hướng dẫn sử dụng Docker & PostgreSQL + pgAdmin

## 📋 Yêu cầu
- Docker Desktop installed
- Docker Compose (đã bao gồm trong Docker Desktop)

## 🚀 Bước 1: Khởi động PostgreSQL + pgAdmin

```bash
# Mở terminal/cmd tại thư mục project
cd D:\PersonalProject\langchain4j-ai-agent

# Khởi động containers
docker-compose up -d

# Xem logs (optional)
docker-compose logs -f postgres-db
```

## 📊 Bước 2: Truy cập pgAdmin

1. Mở trình duyệt: **http://localhost:5050**
2. Đăng nhập với:
   - Email: `admin@example.com`
   - Password: `admin123`

## 🔗 Bước 3: Kết nối PostgreSQL trong pgAdmin

1. Nhấp vào **"Add New Server"**
2. Tab "General":
   - Name: `langchain4j-postgres`
3. Tab "Connection":
   - Host name/address: `postgres-db` (hoặc `localhost`)
   - Port: `5432`
   - Maintenance database: `langchain4j_db`
   - Username: `admin`
   - Password: `secure_password`
   - Tick "Save password?"
4. Nhấp **Save**

## 🛠️ Bước 4: Kiểm tra Database

1. Expand **"Servers"** → **"langchain4j-postgres"** → **"Databases"** → **"langchain4j_db"**
2. Expand **"Schemas"** → **"public"** → **"Tables"**
3. Bạn sẽ thấy bảng `products`

## 💾 Bước 5: Kiểm tra dữ liệu

1. Clic phải vào bảng `products` → **"View/Edit Data"** → **"All Rows"**
2. Bạn sẽ thấy 10 sản phẩm mẫu đã được insert

## 🧪 Chạy ứng dụng Spring Boot

```bash
# Trong IDE hoặc terminal khác
mvn spring-boot:run

# Hoặc chạy qua mvnw
./mvnw spring-boot:run
```

## 🌐 Kiểm tra API

```bash
# Test API chat
curl "http://localhost:8080/api/ai/stream?message=Kiểm%20tra%20tồn%20kho%20SKU-100"

# Hoặc vào http://localhost:8080 mở index.html
```

## 📝 Cấu hình Application

File `application.properties` đã được cấu hình:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/langchain4j_db
spring.datasource.username=admin
spring.datasource.password=secure_password
spring.jpa.hibernate.ddl-auto=create-drop
```

## 🛑 Dừng containers

```bash
# Dừng nhưng không xóa
docker-compose stop

# Dừng và xóa (mất dữ liệu)
docker-compose down

# Dừng, xóa container và volume (xóa hết dữ liệu)
docker-compose down -v
```

## 📌 Lưu ý quan trọng

- Cổng PostgreSQL: `5432`
- Cổng pgAdmin: `5050`
- Database name: `langchain4j_db`
- Username: `admin`
- Dữ liệu lưu trong volume `postgres_data` (persistent)

## 🐛 Troubleshooting

### Lỗi: "Connection refused"
- Kiểm tra container đang chạy: `docker ps`
- Kiểm tra logs: `docker-compose logs postgres-db`

### Lỗi: "Database already exists"
- Xóa volume: `docker volume rm langchain4j-ai-agent_postgres_data`
- Khởi động lại: `docker-compose up -d`

### Không kết nối được pgAdmin
- Restart pgAdmin: `docker-compose restart pgadmin`
- Clear browser cache (Ctrl+Shift+Delete)

