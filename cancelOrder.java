public void cancelOrder(Long orderId) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null; // Khai báo đối tượng Transaction

    try {
        // TODO: Khởi tạo và bắt đầu Transaction
        transaction = session.beginTransaction();

        Order order = session.get(Order.class, orderId);

        // Kiểm tra bẫy dữ liệu: Nếu đơn hàng không tồn tại
        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn hàng
        order.setStatus("CANCELLED");
        session.update(order);

        // Bước 2: Hoàn kho
        Long productId = order.getProductId();
        if (productId == null) {
            throw new Exception("Lỗi: Không tìm thấy thông tin sản phẩm trong đơn hàng!");
        }

        Product product = session.get(Product.class, productId);
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            session.update(product);
        } else {
            throw new Exception("Sản phẩm không tồn tại trong kho!");
        }

        // TODO: Xác nhận hoàn tất tất cả các bước trên
        transaction.commit();
        System.out.println("Hủy đơn hàng và hoàn kho thành công!");

    } catch (Exception e) {
        // TODO: Xử lý để khôi phục dữ liệu nếu có bất kỳ bước nào thất bại
        if (transaction != null) {
            transaction.rollback(); // Đưa CSDL về trạng thái trước khi hủy đơn
            System.out.println("Đã Rollback dữ liệu. Lỗi: " + e.getMessage());
        }
    } finally {
        // Luôn đóng session để giải phóng tài nguyên
        if (session != null) {
            session.close();
        }
    }
}