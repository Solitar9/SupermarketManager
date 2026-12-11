# SupermarketManager

Hệ thống quản lý siêu thị mini, đồ án môn Lập trình hướng đối tượng. Backend viết bằng Java, không dùng framework web; frontend dùng Angular.

## Mục lục

- [Giới thiệu](#giới-thiệu)
- [Kiến trúc](#kiến-trúc)
- [Công nghệ](#công-nghệ)
- [Cấu trúc thư mục](#cấu-trúc-thư-mục)
- [Điểm nổi bật về lập trình hướng đối tượng](#điểm-nổi-bật-về-lập-trình-hướng-đối-tượng)
- [API](#api)
- [Chạy hệ thống](#chạy-hệ-thống)
  - [Cài đặt công cụ](#2-cài-đặt-công-cụ)
  - [Cấu hình MinIO](#7-cấu-hình-minio)
  - [Cấu hình SePay](#8-cấu-hình-sepay-tuỳ-chọn)
  - [Lỗi thường gặp](#12-lỗi-thường-gặp)
- [Quy ước code và làm việc](#quy-ước-code-và-làm-việc)
- [Contributor](#contributor)
- [Ghi nhận](#ghi-nhận)

## Giới thiệu

Hệ thống phục vụ bán hàng tại quầy và quản lý kho cho cửa hàng nhỏ. Hàng nhập được quản lý theo lô và hạn dùng; khi bán, hệ thống trừ lô có hạn gần nhất trước và ghi giá vốn theo từng dòng hàng. Đơn hàng thanh toán bằng tiền mặt hoặc chuyển khoản qua mã QR, tiền về được đối soát qua SePay.

| Nhóm | Chức năng |
|---|---|
| Tài khoản | Đăng nhập bằng JWT, đổi mật khẩu, cập nhật thông tin cá nhân |
| Hàng hoá | Danh mục, mặt hàng, ảnh sản phẩm, phần trăm giảm giá |
| Kho | Phiếu nhập, lô và hạn dùng, điều chỉnh tồn kho |
| Bán hàng | Tạo đơn, huỷ đơn, thanh toán tiền mặt hoặc chuyển khoản QR, in hoá đơn PDF |
| Thống kê | Doanh thu, biến động hàng hoá, cảnh báo tồn kho và hạn dùng |
| Báo cáo | Báo cáo theo khoảng thời gian, xuất Excel |

## Kiến trúc

Backend chia nhiều tầng, mỗi tầng chỉ gọi tầng ngay dưới.

```text
 Angular SPA (cổng 4200)
        |
        |  HTTP / JSON, header Authorization: Bearer <token>
        v
 +---------------------------------------------------------+
 |  Backend Java (cổng 8080)                               |
 |                                                         |
 |  Filter        CorsFilter, AuthFilter                   |
 |  Controller    nhận request, khai báo route             |
 |  Service       xử lý nghiệp vụ, mở transaction          |
 |  Repository    truy vấn dữ liệu                         |
 |  Entity        ánh xạ bảng                              |
 +---------------------------------------------------------+
        |                    |                    |
        v                    v                    v
   PostgreSQL              MinIO                SePay
   (dữ liệu)            (ảnh sản phẩm)    (kiểm tra chuyển khoản)
```

- **Không dùng framework web.** Định tuyến, đọc body, xử lý lỗi và đóng gói response nằm trong `BaseController`.
- **Dependency injection thủ công.** `Main` tạo đối tượng theo thứ tự repository, service, controller và truyền phụ thuộc qua constructor.
- **Dịch vụ bên ngoài sau interface.** Nghiệp vụ chỉ phụ thuộc `StorageService` và `PaymentGateway`, không phụ thuộc trực tiếp MinIO hay SePay.
- **DTO tách khỏi Entity.** API nhận và trả DTO, không trả thẳng entity.
- **Mã lỗi riêng.** Mã lỗi trong `ErrorCodes`, thông báo trong `ErrorMessages`, mọi response dùng chung `ApiResponse<T>`.

## Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ backend | Java 26 |
| HTTP server | `com.sun.net.httpserver` của JDK, mỗi request chạy trên một virtual thread |
| ORM | Hibernate 6.6 (JPA), HikariCP |
| Cơ sở dữ liệu | PostgreSQL |
| Lưu trữ ảnh | MinIO (MinIO Java SDK 8.5) |
| Thanh toán | SePay API v2, mã QR theo chuẩn VietQR |
| Xác thực | java-jwt |
| Thư viện khác | Gson, ModelMapper, OpenPDF, FastExcel, Swagger UI |
| Frontend | Angular 21, TypeScript, PrimeNG, Tailwind CSS 4, Chart.js |
| Công cụ build | Maven, npm |

## Cấu trúc thư mục

```text
sp.be/                                Backend Java
  db/                                 Script nâng cấp cơ sở dữ liệu
  src/main/java/com/src/
    Main.java                         Khởi tạo và nối các đối tượng, mở HTTP server
    Controller/                       API, kèm Base/ và Filter/
    Service/                          Interface/, Impl/, Base/
    DbContext/                        Kết nối, seeder, repository
    Entity/                           Thực thể, kế thừa BaseEntity
    Dto/                              Request/ và Response/, chia theo module
    External/                         Storage/ (MinIO), Payment/ (SePay)
    Exception/                        BaseException, UserFriendlyException
    Shared/                           Cấu hình, hằng số, phân trang, mã lỗi, Swagger
    Util/                             JWT, băm mật khẩu, xuất PDF và Excel
  src/main/resources/
    application.example.properties    File cấu hình mẫu
    seed/                             Dữ liệu và ảnh mẫu
sp.fe/                                Frontend Angular
  src/app/
    layout/                           Khung giao diện
    pages/                            Các màn hình
    services/                         Gọi API
    models/                           Kiểu dữ liệu
    shared/                           Component dùng chung, guard, hằng số
  src/environments/                   Địa chỉ API
```

## Điểm nổi bật về lập trình hướng đối tượng

### Trừu tượng

Service nghiệp vụ làm việc với interface, không phụ thuộc cách cài đặt.

```java
public interface PaymentGateway {
    boolean isConfigured();
    String createQrUrl(String transferCode, BigDecimal amount);
    BigDecimal findReceivedAmount(String transferCode, LocalDateTime from, LocalDateTime to);
}
```

Đổi cổng thanh toán chỉ cần thêm một lớp cài đặt `PaymentGateway` và đổi một dòng trong `Main`. `StorageService` và 9 interface trong `Service/Interface` theo cùng cách.

### Kế thừa

| Lớp cha | Lớp con | Phần dùng chung |
|---|---|---|
| `BaseEntity` | 11 entity | id, thời điểm tạo và sửa, người tạo |
| `BaseRepository<T>` | 13 repository | tìm theo id, khoá dòng, lưu |
| `BaseService` | 9 service | transaction, logger, HttpClient, mapper |
| `BaseController` | 8 controller | định tuyến, đọc request, xử lý lỗi, trả response |
| `BaseRequestPagingDto` | các DTO phân trang | tham số phân trang |
| `BaseComponent` (frontend) | các màn hình | thông báo, hộp thoại, kiểm tra form |

### Đóng gói

- `BaseEntity` chỉ cho đọc `id`, `createdAt`, `updatedAt`; thời gian gán tự động bằng `@PrePersist` và `@PreUpdate`.
- `SpDbContext` giấu `EntityManagerFactory`. Mỗi luồng có `EntityManager` riêng, truy cập ngoài transaction bị từ chối.
- `MinioStorageService` giữ `MinioClient` và tên bucket ở dạng `private final`; chỉ lớp này biết thư viện MinIO.
- `PriceCalculator` gom công thức giá sau giảm vào một chỗ, dùng chung cho danh sách mặt hàng và lúc tạo đơn.

### Đa hình

- `Main` giữ `List<BaseController>` và gọi `register` như nhau cho mọi controller.
- `UserFriendlyException` ghi đè `getMessage()` để lấy thông báo mặc định theo mã lỗi; `BaseController` chỉ cần bắt `BaseException`.
- Nạp chồng phương thức: `get(path, requireAuth, action)` và `get(path, requireAuth, queryType, action)`.
- Ở frontend, màn hình ghi đè `onRouteActivated()` để tải lại dữ liệu khi được mở lại.

### Generic và mẫu thiết kế

| Kỹ thuật | Nơi áp dụng |
|---|---|
| Generic | `BaseRepository<T extends BaseEntity>`, `ApiResponse<T>`, `BaseResponsePagingDto<T>` |
| Singleton | `SpDbContext.getInstance()` |
| Repository | `DbContext/Repository` |
| Data Transfer Object | `Dto/Request`, `Dto/Response` |
| Dependency Injection qua constructor | `Main`, các service và controller |

## API

Mọi đường dẫn bắt đầu bằng `/api`. Trừ `POST /api/auth/login`, mọi API cần header `Authorization: Bearer <token>`; token có hạn 8 giờ. Tham số chi tiết xem trên Swagger tại `/swagger`.

| Nhóm | Đường dẫn | Chức năng |
|---|---|---|
| Tài khoản | `/auth/login`, `/auth/me`, `/auth/me/password` | Đăng nhập, hồ sơ, đổi mật khẩu |
| Danh mục | `/categories` | Danh sách, thêm, sửa, xoá |
| Mặt hàng | `/products`, `/products/{id}/images`, `/products/{id}/discount` | Danh sách, thêm, sửa, xoá, ảnh, giảm giá |
| Phiếu nhập | `/import-receipts` | Danh sách, chi tiết, tạo |
| Điều chỉnh kho | `/stock-adjustments` | Danh sách, tạo |
| Đơn hàng | `/orders`, `/orders/{id}/pay`, `/orders/{id}/cancel` | Tạo, thanh toán, huỷ |
| Thanh toán, hoá đơn | `/orders/{id}/payment-status`, `/orders/{id}/invoice` | Kiểm tra tiền về, tải PDF |
| Dashboard | `/dashboard/revenue/monthly`, `/dashboard/revenue/yearly`, `/dashboard/product-movement`, `/dashboard/stock-alerts` | Thống kê và cảnh báo |
| Báo cáo | `/reports`, `/reports/excel` | Xem và xuất Excel |

Các API trả JSON dùng chung một khung (API tải file trả thẳng nội dung file):

```json
{ "status": "SUCCESS", "data": {}, "code": 200, "message": "Ok" }
```

Khi lỗi, `status` là `ERROR`, `code` là mã trong `ErrorCodes`, `message` là câu hiển thị cho người dùng.

## Chạy hệ thống

Hướng dẫn cho máy Windows chưa cài gì; lệnh dùng PowerShell trừ khi ghi khác. Trên macOS/Linux dùng các công cụ tương đương, lệnh bash được ghi kèm ở những bước khác nhau.

### 1. Yêu cầu phiên bản

| Công cụ | Phiên bản | Căn cứ |
|---|---|---|
| JDK | 26 | `maven.compiler.release=26` trong `sp.be/pom.xml` |
| Maven | 3.9 trở lên (hoặc Maven có sẵn trong IntelliJ IDEA) | `maven-compiler-plugin` 3.14, `exec-maven-plugin` 3.5 |
| PostgreSQL | Bản đang được hỗ trợ | Kết nối qua JDBC |
| Node.js | 20.19+, 22.12+ hoặc 24+ | Yêu cầu của Angular 21 |
| Git | Bản mới nhất | Lấy mã nguồn |
| Docker Desktop | Bản mới nhất | Chạy MinIO trên máy (bước 7) |

### 2. Cài đặt công cụ

**Git.** Tải tại `https://git-scm.com/downloads/win`, cài với tuỳ chọn mặc định.

**JDK 26.** Chọn một trong hai:

- Eclipse Temurin: `https://adoptium.net/temurin/releases/?version=26`, tải bản `.msi` cho Windows x64. Trong trình cài, bật mục **Set JAVA_HOME variable** và **Add to PATH**.
- Oracle JDK: `https://www.oracle.com/java/technologies/downloads/`, chọn JDK 26, bản Windows x64 Installer.

Nếu trình cài không đặt `JAVA_HOME`, đặt thủ công (thay đường dẫn đúng thư mục JDK trên máy):

```powershell
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Eclipse Adoptium\jdk-26.<x>-hotspot", "User")
```

Sau đó mở **Edit the system environment variables** > **Environment Variables**, thêm `%JAVA_HOME%\bin` vào `Path` của User. Đóng và mở lại terminal để nhận biến mới.

**Maven.** Tải file `apache-maven-3.9.x-bin.zip` tại `https://maven.apache.org/download.cgi`, giải nén (ví dụ `C:\tools\apache-maven-3.9.x`) và thêm thư mục `bin` vào `Path`. Bỏ qua bước này nếu chạy backend bằng IntelliJ IDEA (bước 9).

**PostgreSQL.** Tải trình cài tại `https://www.postgresql.org/download/windows/`. Khi cài, ghi lại mật khẩu của user `postgres` và cổng (mặc định `5432`). Thêm `C:\Program Files\PostgreSQL\<phiên bản>\bin` vào `Path` để dùng `psql`.

**Node.js.** Tải bản LTS tại `https://nodejs.org/en/download`, cài với tuỳ chọn mặc định (kèm npm).

**Docker Desktop.** Tải tại `https://www.docker.com/products/docker-desktop/`. Chỉ cần nếu tự chạy MinIO trên máy.

### 3. Kiểm tra phiên bản

Mở terminal mới rồi chạy:

```powershell
git --version
java -version          # phải là 26
javac -version         # phải là 26
echo $env:JAVA_HOME    # bash: echo $JAVA_HOME
mvn -v                 # dòng "Java version" phải là 26
psql --version
node -v
npm -v
docker --version
```

### 4. Lấy mã nguồn

```bash
git clone https://github.com/Solitar9/SupermarketManager.git
cd SupermarketManager
```

### 5. Tạo cơ sở dữ liệu

```powershell
psql -U postgres
```

Nhập mật khẩu của `postgres`, rồi chạy:

```sql
CREATE DATABASE "Sp_Db";
\q
```

Có thể tạo bằng pgAdmin thay cho `psql`. Hibernate tự tạo schema và bảng khi backend khởi động. Cơ sở dữ liệu tạo trước ngày 07/12/2026 cần chạy thêm `sp.be/db/upgrade-2026-12-07.sql` một lần.

### 6. Tạo file cấu hình backend

PowerShell:

```powershell
Copy-Item sp.be\src\main\resources\application.example.properties sp.be\src\main\resources\application.properties
```

bash:

```bash
cp sp.be/src/main/resources/application.example.properties sp.be/src/main/resources/application.properties
```

Mở `application.properties` và điền giá trị:

| Khoá | Bắt buộc | Ý nghĩa |
|---|---|---|
| `server.port` | Có | Cổng backend, file mẫu đặt `8080` |
| `cors.allowed-origins` | Có | Origin của frontend, nhiều origin cách nhau dấu phẩy |
| `db.url`, `db.username`, `db.password` | Có | Kết nối PostgreSQL |
| `jwt.secret` | Có | Chuỗi ngẫu nhiên dài ít nhất 32 ký tự |
| `admin.username`, `admin.password` | Có | Tài khoản quản trị tạo ở lần chạy đầu |
| `minio.endpoint`, `minio.access-key`, `minio.secret-key`, `minio.bucket` | Có | Lưu ảnh, xem bước 7 |
| `sepay.base-url`, `sepay.api-token`, `sepay.bank`, `sepay.account-number`, `sepay.va-number` | Không | Chuyển khoản, xem bước 8; thiếu một trong bốn khoá đầu thì chỉ thu tiền mặt |
| `store.name`, `store.address` | Không | In trên hoá đơn |
| `seed.enabled` | Không | Nạp dữ liệu và ảnh mẫu khi cơ sở dữ liệu còn trống; mặc định bật, đặt `false` để tắt |

**Ghi đè bằng biến môi trường (tuỳ chọn).** `AppConfig` đọc biến môi trường trước, nếu biến có giá trị thì dùng thay cho giá trị trong file. Tên biến là tên khoá viết hoa, thay `.` và `-` bằng `_`: `db.password` thành `DB_PASSWORD`, `minio.access-key` thành `MINIO_ACCESS_KEY`. File `application.properties` vẫn phải tồn tại. Đặt biến trong chính terminal chạy backend:

```powershell
$env:DB_PASSWORD = "<db_password>"
$env:SEPAY_API_TOKEN = "<sepay_api_token>"
```

```bash
export DB_PASSWORD="<db_password>"
export SEPAY_API_TOKEN="<sepay_api_token>"
```

### 7. Cấu hình MinIO

#### Cách backend dùng MinIO

- Kết nối bằng `minio.endpoint`, `minio.access-key`, `minio.secret-key`; mọi file nằm trong bucket `minio.bucket`.
- Link ảnh trả cho frontend có dạng `<minio.endpoint>/<bucket>/<key>`, không ký. Vì vậy:
  - bucket phải cho phép đọc công khai (anonymous `s3:GetObject`), nếu không trình duyệt không tải được ảnh;
  - `minio.endpoint` phải là địa chỉ mà trình duyệt truy cập được, không chỉ backend.
- Backend chỉ tự tạo bucket khi nạp dữ liệu mẫu (`seed.enabled` bật và cơ sở dữ liệu trống). Upload ảnh thông thường không tạo bucket. Backend không đặt chính sách đọc công khai.

Vì vậy cần tạo bucket và đặt quyền đọc công khai trước khi chạy backend.

#### Tình trạng MinIO bản cộng đồng

- Kho mã nguồn `minio/minio` trên GitHub đã ngừng bảo trì và chuyển sang chỉ đọc.
- Bản cộng đồng chỉ phát hành dạng mã nguồn; MinIO không còn cung cấp Docker image chính thức hay binary mới cho bản này. Binary cũ có thể vẫn còn nhưng không được cập nhật.
- Giao diện web của bản cộng đồng chỉ còn trình duyệt object (tạo bucket, tải file lên, xem file); các chức năng quản trị như tạo access key và đặt policy đã bị gỡ. Các việc này làm bằng công cụ dòng lệnh `mc`.

#### Dựng MinIO trên máy bằng Docker

Ví dụ dưới dùng image do Chainguard build lại từ mã nguồn MinIO (`cgr.dev/chainguard/minio`, `cgr.dev/chainguard/minio-client`), miễn phí, không cần tài khoản. Đây là image bên thứ ba, không phải của MinIO. Cách khác: build từ mã nguồn bằng `go install github.com/minio/minio@latest` (Go 1.24 trở lên) hoặc build image từ Dockerfile trong kho `minio/minio`.

Các lệnh dưới viết cho bash; trong PowerShell thay dấu `\` cuối dòng bằng dấu `` ` ``.

1. Tạo mạng Docker và chạy MinIO. API ở cổng 9000, giao diện web ở cổng 9001.

   ```bash
   docker network create sp-net
   docker run -d --name sp-minio --network sp-net \
     -p 9000:9000 -p 9001:9001 \
     -e MINIO_ROOT_USER=<root_user> \
     -e MINIO_ROOT_PASSWORD=<root_password_toi_thieu_8_ky_tu> \
     -v sp-minio-data:/data \
     cgr.dev/chainguard/minio server /data --console-address :9001
   ```

2. Tạo bucket. `mc` nhận thông tin kết nối qua biến môi trường `MC_HOST_<alias>`.

   ```bash
   docker run --rm --network sp-net \
     -e MC_HOST_local=http://<root_user>:<root_password>@sp-minio:9000 \
     cgr.dev/chainguard/minio-client mb local/supermarket
   ```

   Có thể tạo bucket trên giao diện web `http://localhost:9001` thay cho bước này.

3. Cho phép đọc công khai bucket (chỉ đọc file, không cho liệt kê hay ghi):

   ```bash
   docker run --rm --network sp-net \
     -e MC_HOST_local=http://<root_user>:<root_password>@sp-minio:9000 \
     cgr.dev/chainguard/minio-client anonymous set download local/supermarket
   ```

4. Access key. Trên máy cá nhân có thể dùng chính root user và root password làm access key và secret key. Nếu muốn khoá riêng cho ứng dụng:

   ```bash
   docker run --rm --network sp-net \
     -e MC_HOST_local=http://<root_user>:<root_password>@sp-minio:9000 \
     cgr.dev/chainguard/minio-client admin user svcacct add local <root_user>
   ```

   Lệnh in ra `Access Key` và `Secret Key`; lưu lại vì secret key chỉ hiển thị một lần.

5. Điền vào `application.properties`:

   ```properties
   minio.endpoint=http://localhost:9000
   minio.access-key=<access_key>
   minio.secret-key=<secret_key>
   minio.bucket=supermarket
   ```

6. Kiểm tra: sau khi backend chạy và có ảnh, mở link ảnh trả về từ API (dạng `http://localhost:9000/supermarket/...`) trên trình duyệt; ảnh phải hiển thị mà không cần đăng nhập.

Khi dùng MinIO do người khác quản lý (ví dụ máy chủ của người hướng dẫn), xin endpoint, access key, secret key, tên bucket và xác nhận bucket đã bật đọc công khai.

### 8. Cấu hình SePay (tuỳ chọn)

Bỏ qua bước này nếu chỉ cần thu tiền mặt.

#### Cách backend dùng SePay

- Mã QR tạo theo chuẩn VietQR từ `sepay.bank` và số tài khoản (`sepay.va-number` nếu có, ngược lại `sepay.account-number`); nội dung chuyển khoản là mã thanh toán dạng `SPM00000012`.
- Kiểm tra tiền về bằng `GET {sepay.base-url}/transactions?transfer_type=in&per_page=100&q=<mã>` với header `Authorization: Bearer {sepay.api-token}`. Backend cộng các giao dịch đúng số tài khoản, có chứa mã và nằm trong thời hạn thanh toán.
- Không dùng webhook, nên backend không cần địa chỉ công khai.

| Môi trường | `sepay.base-url` | Token |
|---|---|---|
| Test mode (sandbox) | `https://userapi-sandbox.sepay.vn/v2` | Token tạo khi đang bật Test mode |
| Live | `https://userapi.sepay.vn/v2` | Token tạo ở chế độ Live |

Token Test mode chỉ dùng được với địa chỉ sandbox và ngược lại.

#### Thử nghiệm với Test mode (không cần ngân hàng thật)

1. Đăng ký và đăng nhập `https://my.sepay.vn`.
2. Bật **Test mode** ở thanh bên. Thanh báo Test mode màu vàng xuất hiện ở đầu trang.
3. Tạo tài khoản ngân hàng giả lập: **Test mode** > **Tài khoản ngân hàng** > **Thêm mới**, chọn **Tạo mới**, chọn ngân hàng và loại tài khoản. Hệ thống cấp số tài khoản 10 chữ số. Ghi lại tên ngân hàng và số tài khoản.
4. Tạo API token: **Cấu hình công ty** > **API Access** (khi đang ở Test mode) > **+ Thêm API**, đặt tên, trạng thái **Hoạt động**, bấm **Thêm**. Sao chép token ngay, token chỉ hiển thị đầy đủ một lần.
5. Kiểm tra token:

   ```bash
   curl https://userapi-sandbox.sepay.vn/v2/bank-accounts -H "Authorization: Bearer <sandbox_api_token>"
   ```

   Trong PowerShell dùng `curl.exe` thay cho `curl`.

6. Điền vào `application.properties`:

   ```properties
   sepay.base-url=https://userapi-sandbox.sepay.vn/v2
   sepay.api-token=<sandbox_api_token>
   sepay.bank=<ten_ngan_hang_theo_sepay>
   sepay.account-number=<so_tai_khoan_test>
   sepay.va-number=
   ```

7. Thử thanh toán: tạo đơn trên hệ thống, chọn chuyển khoản, ghi lại mã thanh toán. Trên SePay mở **Mô phỏng giao dịch**, chọn tài khoản vừa tạo, loại **Tiền vào**, nhập đúng số tiền và ghi mã thanh toán vào nội dung chuyển khoản, rồi gửi. Màn hình QR của hệ thống chuyển sang đã thanh toán ở lần kiểm tra kế tiếp.

#### Chạy thật (Live)

1. Tắt Test mode.
2. Liên kết tài khoản ngân hàng: menu **Ngân hàng** > **Kết nối tài khoản**, chọn loại tài khoản (cá nhân hoặc doanh nghiệp) và ngân hàng, làm theo hướng dẫn riêng của từng ngân hàng (thường gồm số tài khoản, tên chủ tài khoản, số điện thoại hoặc CCCD và xác thực OTP).
3. Tạo API token ở chế độ Live như bước 4 phần trên.
4. Cập nhật cấu hình:

   ```properties
   sepay.base-url=https://userapi.sepay.vn/v2
   sepay.api-token=<live_api_token>
   sepay.bank=<ten_ngan_hang_theo_sepay>
   sepay.account-number=<so_tai_khoan_that>
   sepay.va-number=<so_VA_day_du_neu_ngan_hang_bat_buoc>
   ```

`sepay.va-number` chỉ điền khi ngân hàng bắt buộc nhận tiền qua tài khoản ảo (VA), ví dụ BIDV cá nhân; khi đó QR chuyển vào số VA. Ngân hàng khác để trống.

Tài liệu chính thức: `https://developer.sepay.vn` (SePay API v2, Test mode).

### 9. Chạy backend

```bash
cd sp.be
mvn compile exec:java
```

Với IntelliJ IDEA: mở thư mục dự án, vào **File** > **Project Structure** chọn SDK là JDK 26, chuột phải `sp.be/pom.xml` chọn **Add as Maven Project**, rồi chạy lớp `com.src.Main`.

Khởi động thành công khi log in ra:

```text
Supermarket API đang chạy tại http://localhost:8080
Swagger: http://localhost:8080/swagger
```

### 10. Chạy frontend

Mở terminal khác tại thư mục gốc của dự án:

```bash
cd sp.fe
npm install
npm start
```

Frontend gọi API tại `http://localhost:8080` (khai báo trong `sp.fe/src/environments/`). Đổi `server.port` thì sửa `baseUrl` ở đây cho khớp.

### 11. Đăng nhập lần đầu

Mở `http://localhost:4200`, đăng nhập bằng `admin.username` và `admin.password` đã cấu hình ở bước 6. Sau khi đăng nhập, đổi mật khẩu trong trang thông tin cá nhân.

### 12. Lỗi thường gặp

| Thông báo | Nguyên nhân | Cách xử lý |
|---|---|---|
| `Thiếu file application.properties trong src/main/resources` | Chưa tạo file cấu hình | Làm bước 6 |
| `Thiếu cấu hình: <khoá>` | Khoá bắt buộc bị bỏ trống và không có biến môi trường tương ứng | Điền khoá đó trong `application.properties` |
| `Không tải được file lên, vui lòng thử lại` | Không kết nối được MinIO, sai access key/secret key hoặc bucket chưa tồn tại | Kiểm tra MinIO đang chạy, các khoá `minio.*` và bucket (bước 7) |
| Ảnh không hiển thị trên giao diện | Bucket chưa bật đọc công khai hoặc `minio.endpoint` trình duyệt không truy cập được | Chạy lệnh `anonymous set download` ở bước 7 |
| `Chưa cấu hình thanh toán chuyển khoản (sepay.* trong application.properties)` | Thiếu một trong `sepay.base-url`, `sepay.api-token`, `sepay.bank`, `sepay.account-number` | Điền đủ bốn khoá (bước 8) |
| `Không kết nối được cổng thanh toán, thử lại sau` | SePay trả lỗi (thường do token sai hoặc dùng token Test mode với địa chỉ Live và ngược lại) hoặc mất mạng | Kiểm tra token bằng lệnh `curl` ở bước 8 |
| `Token không hợp lệ hoặc đã hết hạn` | Token đăng nhập hết hạn (8 giờ) hoặc `jwt.secret` đã đổi | Đăng nhập lại |

## Quy ước code và làm việc

### Đặt tên (backend)

| Đối tượng | Quy ước | Ví dụ |
|---|---|---|
| Package | Thư mục viết hoa chữ đầu, theo tầng | `Controller`, `Service/Impl`, `Dto/Request/Product` |
| Controller | `<Module>Controller`, kế thừa `BaseController` | `ProductController` |
| Service | Interface `<Module>Service` trong `Service/Interface`, cài đặt `<Module>ServiceImpl` trong `Service/Impl`, kế thừa `BaseService` | `OrderService`, `OrderServiceImpl` |
| Repository | `<Entity>Repository` trong `DbContext/Repository/Impl`, kế thừa `BaseRepository<T>` | `StockLotRepository` |
| Dịch vụ bên ngoài | Interface trong `External/<Nhóm>/Interface`, cài đặt trong `External/<Nhóm>/Impl` | `PaymentGateway`, `SepayGateway` |
| DTO | `<Hành động><Đối tượng>RequestDto` / `ResponseDto`, chia thư mục theo module | `CreateProductRequestDto`, `GetPagingProductRequestDto`, `GetProductDetailResponseDto` |
| REST path | Gốc `/api`, danh từ số nhiều, chữ thường nối bằng `-` | `/api/import-receipts`, `/api/orders/{id}/payment-status` |
| Schema | Mỗi module một schema PostgreSQL, khai báo trong `DbSchemas` | `auth`, `catalog`, `inventory`, `sales` |
| Bảng | snake_case, số nhiều | `import_receipt_items`, `stock_lots` |
| Cột khoá ngoại | camelCase | `productId`, `receiptId` |

### Trách nhiệm từng tầng

- **Controller** chỉ khai báo route, đọc path/query/body và gọi service; không chứa nghiệp vụ.
- **Service** kiểm tra dữ liệu, xử lý nghiệp vụ và mở transaction bằng `db.inTransaction(...)` (có kết quả) hoặc `db.runInTransaction(...)` (không có kết quả).
- **Repository** chỉ truy vấn dữ liệu, chạy bên trong transaction do service mở.
- **Gọi SePay** để kiểm tra tiền về đặt ngoài transaction, không giữ khoá cơ sở dữ liệu trong lúc chờ mạng.

### Lỗi và ngoại lệ

- Lỗi nghiệp vụ ném `UserFriendlyException(ErrorCodes.X)`; thông báo mặc định lấy từ `ErrorMessages`, có thể truyền câu thông báo riêng.
- Mỗi lỗi một mã riêng, không dùng chung `BAD_REQUEST`. Mã 400-599 đồng thời là mã HTTP; mã khác trả HTTP 400.

| Dải mã | Nhóm |
|---|---|
| 1001 - 1099 | Dữ liệu request chung |
| 1101 - 1199 | Tài khoản |
| 1201 - 1299 | Danh mục |
| 1301 - 1399 | Mặt hàng |
| 1401 - 1499 | Ảnh tải lên |
| 1501 - 1599 | Phiếu nhập |
| 1601 - 1699 | Điều chỉnh tồn kho |
| 1701 - 1799 | Đơn hàng và thanh toán |
| 1801 - 1899 | Thống kê và báo cáo |

### DTO và ánh xạ

- API chỉ nhận và trả DTO. Ánh xạ Entity sang DTO dùng `mapper` (ModelMapper) có sẵn trong `BaseService`, phần còn thiếu gán tay trong `toResponse(...)`.
- DTO phân trang kế thừa `BaseRequestPagingDto`, kết quả trả về `BaseResponsePagingDto<T>`.

### Hàm và comment

- Không tách hàm `private` nhỏ; logic đặt trong hàm chính. Phần cần dùng lại khai báo `public` hoặc `protected` (ví dụ `toResponse`, `isBlank` trong `BaseService`).
- Comment viết bằng tiếng Việt, đặt ngay trên lớp, hàm hoặc route, nói rõ đoạn đó làm gì và vì sao. Route trong controller có comment dạng `// GET /api/products/{id}: chi tiết mặt hàng kèm ảnh`.

### Frontend

- `pages/<module>/` chứa màn hình: `<module>.ts`, `<module>.html`, `<module>.route.ts`; màn hình kế thừa `BaseComponent`.
- `services/<module>.service.ts` gọi API, khai báo `providedIn: 'root'`.
- `models/<module>.models.ts` chứa kiểu dữ liệu; import dùng alias `@/`.
- Định dạng theo `.editorconfig` và `.prettierrc.json`: UTF-8, thụt lề 4 dấu cách, nháy đơn, có dấu chấm phẩy, không dấu phẩy cuối (`trailingComma: none`), `printWidth` 250, file luôn kết thúc bằng dòng trống.

### Nhánh và commit

- Mỗi thành viên làm trên nhánh `feature/<tên>`, xong mở pull request vào `main`.
- Commit theo dạng `loại(phạm vi): mô tả`, mô tả bằng tiếng Việt.

```text
feat(Order): thêm orderController
fix(payment): bù độ lệch giờ máy khi kiểm tra tiền về qua SePay
```

## Contributor

| Thành viên | GitHub |
|---|---|
| Đăng | [@Solitar9](https://github.com/Solitar9) |
| Nhân | [@nguyentnhan](https://github.com/nguyentnhan) |
| Sơn | [@arctic2k7-code](https://github.com/arctic2k7-code) |
| Đức | [@caramel0ngt](https://github.com/caramel0ngt) |
| Đan | [@decemelon](https://github.com/decemelon) |

## Ghi nhận

- Giao diện dựng trên template [Sakai](https://github.com/primefaces/sakai-ng) của PrimeTek, giấy phép MIT (`sp.fe/LICENSE.md`).
- Ảnh sản phẩm mẫu lấy từ [Open Food Facts](https://world.openfoodfacts.org), giấy phép CC BY-SA 3.0. Chi tiết trong `sp.be/src/main/resources/seed/SOURCES.md`.

