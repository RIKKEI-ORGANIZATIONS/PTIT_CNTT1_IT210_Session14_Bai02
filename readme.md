1. Tại sao đơn hàng vẫn bị đổi trạng thái dù bước "Hoàn kho" thất bại?
   Khi không có một Transaction (Giao dịch) bao bọc, Hibernate/JDBC sẽ hoạt động ở chế độ "rời rạc". Khi bạn gọi session.update(order), lệnh cập nhật trạng thái đơn hàng có thể được gửi và xác nhận ngay lập tức xuống Cơ sở dữ liệu (Database). Nếu sau đó mã nguồn gặp lỗi (như null hoặc lỗi logic) ở phần tính toán kho hàng, luồng xử lý sẽ nhảy ngay vào khối catch. Lúc này, lệnh cập nhật đơn hàng đã "vượt rào" thành công và được ghi lại vĩnh viễn, trong khi lệnh cập nhật kho thì chưa bao giờ được thực thi.

2. Điều này gây thiệt hại gì cho kho hàng?
   Đây là một lỗi cực kỳ nghiêm trọng trong thực tế:

Sai lệch tồn kho: Hệ thống ghi nhận đơn hàng đã hủy (hàng không bán được), nhưng số lượng hàng thực tế trong kho lại không tăng lên.

Mất cơ hội bán hàng: Hệ thống sẽ báo "Hết hàng" sớm hơn thực tế, khiến những khách hàng khác không thể mua món đồ đó mặc dù trong kho vẫn còn hàng.

Sai báo cáo tài chính: Toàn bộ dữ liệu tồn kho và giá trị tài sản của doanh nghiệp sẽ bị sai lệch, gây khó khăn cho việc quản lý và kiểm kê.