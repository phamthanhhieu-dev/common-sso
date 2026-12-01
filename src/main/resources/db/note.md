1. Nhóm quản lý danh tính và tài khoản (Identity Management)
   Bảng	Mô tả
   principal	Lưu danh tính chung của tất cả đối tượng sử dụng hệ thống SSO. Mỗi danh tính có một mã định danh duy nhất và loại danh tính là USER (người dùng) hoặc SERVICE (dịch vụ). Đây là bảng gốc để liên kết với các bảng tài khoản, dịch vụ và phân quyền.
   account	Lưu thông tin tài khoản của người dùng như username, email, tên hiển thị, trạng thái tài khoản và thời điểm đăng nhập gần nhất. Mỗi tài khoản liên kết với một principal.
   account_credential	Lưu thông tin xác thực của tài khoản, chủ yếu là mật khẩu đã được mã hóa bằng thuật toán băm an toàn (Argon2id), thời điểm đổi mật khẩu, số lần đăng nhập sai và thời gian khóa tài khoản. Tách riêng khỏi account để quản lý bảo mật thông tin đăng nhập.
   service_identity	Lưu danh tính của các ứng dụng hoặc dịch vụ muốn sử dụng hệ thống SSO, ví dụ Video Service, Subtitle Service. Mỗi service có mã định danh, tên, mô tả và trạng thái hoạt động.
   user_session	Theo dõi các phiên đăng nhập của người dùng, bao gồm thiết bị, địa chỉ IP, trình duyệt, thời gian hết hạn và trạng thái thu hồi. Dùng để quản lý đăng xuất, đăng xuất khỏi tất cả thiết bị và kiểm soát các phiên đăng nhập.

2. Nhóm quản lý phân quyền (Authorization)
   Bảng	Mô tả
   security_role	Lưu danh sách các vai trò trong hệ thống, ví dụ ADMIN, USER, VIDEO_MANAGER. Mỗi role có tên, mã định danh, mô tả và loại đối tượng được phép sử dụng: USER, SERVICE hoặc BOTH.
   security_permission	Lưu danh sách các quyền cụ thể mà hệ thống hỗ trợ, ví dụ video:read, video:delete, subtitle:download. Mỗi permission thuộc một miền nghiệp vụ như VIDEO, SUBTITLE hoặc IAM.
   principal_role	Lưu thông tin gán vai trò cho từng người dùng hoặc service. Một principal có thể có nhiều role và một role có thể được gán cho nhiều principal.
   role_permission	Lưu danh sách quyền thuộc từng role. Ví dụ role VIDEO_MANAGER có thể được cấp các quyền video:read, video:create và video:delete.
   principal_permission_version	Lưu phiên bản phân quyền hiện tại của mỗi principal. Khi role hoặc permission của một người dùng/service thay đổi, phiên bản được tăng lên để các service khác nhận biết dữ liệu phân quyền đã thay đổi và cập nhật cache tương ứng.

3. Nhóm quản lý OAuth2 / OpenID Connect
   Đây là nhóm bảng phục vụ cơ chế đăng nhập tập trung, cấp token và xác thực giữa các ứng dụng thông qua Spring Authorization Server.
   Bảng	Mô tả
   oauth2_registered_client	Lưu thông tin các ứng dụng được phép kết nối và sử dụng hệ thống SSO. Bao gồm client ID, client secret đã mã hóa, phương thức xác thực, loại grant được hỗ trợ, redirect URI và scope. Ví dụ Web App, Mobile App, Video Service.
   oauth2_authorization	Lưu thông tin các lần cấp quyền và token cho client, bao gồm authorization code, access token, refresh token, ID token và trạng thái tương ứng. Đây là bảng quản lý vòng đời authorization và token của Spring Authorization Server.
   oauth2_authorization_consent	Lưu thông tin người dùng đã đồng ý cấp những quyền nào cho một OAuth2 Client. Ví dụ người dùng đồng ý cho một ứng dụng truy cập thông tin hồ sơ của họ.

Ba bảng OAuth2 này cần tuân thủ schema JDBC chính thức của Spring Authorization Server, không tự ý thay đổi cấu trúc cột.
4. Nhóm liên kết Service và quản lý hệ thống
   Bảng	Mô tả
   service_oauth_client	Liên kết một service_identity với OAuth2 Client tương ứng. Giúp IAM xác định OAuth2 Client nào đại diện cho service nào. Ví dụ Client ID của Video Service thuộc về danh tính Video Service.
   security_audit	Lưu lịch sử các hoạt động liên quan đến bảo mật như đăng nhập thành công/thất bại, khóa tài khoản, thay đổi mật khẩu, thay đổi quyền, tạo client và thu hồi session. Dùng để kiểm tra, điều tra và truy vết các sự kiện bảo mật.
   outbox_event	Lưu các sự kiện phát sinh khi dữ liệu IAM thay đổi, trước khi gửi sự kiện lên Kafka. Ví dụ khi người dùng bị khóa hoặc bị thay đổi quyền, hệ thống lưu sự kiện vào bảng này trong cùng transaction với dữ liệu nghiệp vụ, sau đó một tiến trình riêng sẽ gửi sự kiện lên Kafka để các service khác cập nhật dữ liệu.

Giả sử hệ thống có hai service là Video Service và Subtitle Service.

Một người dùng tên Hieu đăng nhập vào hệ thống:
1. principal: tạo danh tính USER cho Hieu.
2. account: lưu username, email và thông tin hồ sơ của Hieu.
3. account_credential: lưu password hash của Hieu.
4. user_session: theo dõi phiên đăng nhập.
5. security_role: hệ thống có role USER và VIDEO_MANAGER.
6. security_permission: hệ thống có các quyền video:read, video:delete, subtitle:download.
7. principal_role: gán role USER cho Hieu.
8. role_permission: role USER được cấp quyền video:read và subtitle:download.
9. oauth2_registered_client: lưu thông tin các ứng dụng được phép sử dụng SSO.
10. oauth2_authorization: lưu authorization và token được cấp cho ứng dụng.
11. Khi Hieu bị thu hồi quyền, principal_permission_version tăng phiên bản và outbox_event lưu sự kiện để gửi qua Kafka.
12. security_audit ghi nhận hoạt động thay đổi quyền.