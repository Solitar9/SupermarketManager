1. Cách chạy dự án trên IntelliJ Idea
   *Cài SDK cho dự án
   - Ở dự án này, ta sẽ làm trên IntelliJ Idea phiên bản 2026.3
   - Khi tải xong và vào IntelliJ, sẽ có một cửa sổ hỏi có import setting từ VS code vào hay không thì hãy import vào
   - Sau khi tải và mở dự án trên IntelliJ, hãy vào phần file trên menu(menu ở góc trái màn hình), lúc này sẽ hiện ra cửa sổ sau
   - <img width="383" height="750" alt="image" src="https://github.com/user-attachments/assets/21d4cb0d-9803-4b22-aec6-9b27d7333967" />
   - Lúc này hãy vào phần Project Structure để kiểm tra cài đặt thư viện của Java, khi vào thì sẽ hiện ra cửa sổ sau
   - <img width="1100" height="850" alt="image" src="https://github.com/user-attachments/assets/eb074662-455f-450f-9ef8-605ab237b1b7" />
   - Nhìn vào mục SDK, khi mới cài đặt thì mục này sẽ hiện là No SDK
   - <img width="745" height="287" alt="image" src="https://github.com/user-attachments/assets/62edbcb5-5a84-4ba7-962a-7081480855aa" />
   - Nếu đã cài đặt thư viện JDK 26 của java từ trước thì chỉ cần chuyển sang sử dụng JDK 26 là xong (như trong ảnh)
   - Nếu chưa cài đặt thì lên google gõ JDK 26 rồi tải về phiên bản đúng cho hệ điều hành của mình về (tải của Oracle nhé)
   - Xong vào lại project đổi SDK từ No SDK sang JDK 26 là xong
   *Cài đặt Application properties
   - Mở cây thư mục của dự án
   - <img width="410" height="547" alt="image" src="https://github.com/user-attachments/assets/1246f8d4-5b8e-4472-972b-ef294ec31ba0" />
   - Ban đầu khi mở phần Resources thì sẽ chưa có file application.properties mà chỉ có file application.example.properties
   - Click chuột phải vào phần resources, sau đó tạo new file
   - <img width="995" height="1145" alt="image" src="https://github.com/user-attachments/assets/e70eabb1-3cf2-45fc-9055-4a8f94c4ed47" />
   - Đặt tên file vừa tạo là application.properties, sau đó copy nội dung từ file application.example.properties vào file vừa tạo
   - Sau đó thay đổi nội dung file application.properties theo ảnh dưới đây
   - <img width="1277" height="662" alt="image" src="https://github.com/user-attachments/assets/29594bea-e8e3-4318-94f2-00040746b788" />
   - Đến đây chưa chạy dự án được đâu, sang phần tiếp theo đã

   *Cài đặt PostgreSQL
   - Lên google cài đặt PostgreSQL, cài như bình thường và khi cài xong thì vào phần search tìm kiếm pgAdmin (tìm PostgreSQL thì không thấy đâu)
   - Sẽ đến một đoạn nó hỏi mình đặt mật khẩu cho tài khoản SuperAdmin, đặt mật khẩu đấy là Nopassword@123 nhé (tại vì ở ảnh trên t bảo cmay thiết lập mật khẩu trong file application.properties là như vậy)
   - Sẽ có một đoạn bắt mình chọn Port thì để nguyên mặc định 5432 xong bấm next
   - Còn lại bấm next hết rồi tải thôi
   - Mở PostgreSQL lên (bấm vào pgAdmin ấy)
   - Tạo database bằng cách bấm vào phần Object trên thanh công cụ góc trái phía trên màn hình rồi bấm vào Create
   - <img width="362" height="1072" alt="image" src="https://github.com/user-attachments/assets/316450bc-71e8-4a06-814d-dfc1e74cd078" />
   - Chọn create Database, sau đó hiện ra cửa số để thiết lập các thông tin của database
   - Chỉ cần thiết lập tên thôi
   - <img width="862" height="302" alt="image" src="https://github.com/user-attachments/assets/b5ea8a60-3b68-43ad-917e-66140c06e292" />
   - Tên của database là phần db.username trong ảnh trên ấy, postgres, rồi bấm tạo ở góc dưới bên phải của cửa sổ thiết lập database là xong
  
   - Sau đó quay lại IntelliJ Idea, click chuột phải vào phần file pom.xml và sẽ hiện ra ảnh này
   - <img width="628" height="932" alt="image" src="https://github.com/user-attachments/assets/9697a532-2f9b-4281-841a-efb7dcb5416d" />
   - Tìm cái dòng có ghi Add as Maven Project rồi bấm vào
   - Sau đó tìm file Main trong dự án, bấm vào file đó
   - Hiện ra đoạn code của file đó như trong ảnh sau
   - <img width="1906" height="770" alt="image" src="https://github.com/user-attachments/assets/5ed6eda0-b07c-41a7-9e19-e5b6bfa79c89" />
   - Bấm vào nút Run (biểu tượng tam giác mà t khoanh tròn trên ảnh ấy) rồi chọn Run Main.main() để chạy code lần đầu, lúc này terminal trả về kết quả như ảnh này
   - <img width="1832" height="322" alt="image" src="https://github.com/user-attachments/assets/3f551440-036e-4b2e-80ff-8d4ff54bc11a" />
   - Có 2 cái link một link swagger dùng để đọc api đã được trừu tượng hóa, link local host 8080 còn lại chính là link trang web của mình, nhưng bây giờ web chưa có frontend nên chưa có gì cả đâu






   
