# Bài 2 - Hủy Đơn Hàng Gấp

## Phần 1 - Phân tích logic

`@Query` chỉ khai báo câu JPQL. Với câu lệnh làm thay đổi dữ liệu như `UPDATE` hoặc `DELETE`, Spring Data JPA cần thêm `@Modifying` để biết đây không phải truy vấn đọc dữ liệu.

Ngoài ra, lệnh update phải chạy trong transaction. Nếu không có transaction, thay đổi có thể không được commit xuống database hoặc runtime có thể báo lỗi khi thực thi.

## Phần 2 - Code đúng

Repository:

```java
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("UPDATE OrderEntity o SET o.status = :cancelledStatus WHERE o.id = :orderId")
int cancelFraudulentOrder(
        @Param("orderId") Long orderId,
        @Param("cancelledStatus") OrderStatus cancelledStatus
);
```

Service:

```java
@Transactional
public String cancelFraudulentOrder(Long orderId) {
    if (orderId == null || orderId <= 0) {
        return "Mã đơn hàng không hợp lệ";
    }

    Order order = orderRepository.findById(orderId).orElse(null);
    if (order == null) {
        return "Không tìm thấy đơn hàng";
    }

    if (order.getStatus() == OrderStatus.DELIVERED) {
        return "Đơn hàng đã giao thành công, không thể hủy";
    }

    int updatedRows = orderRepository.cancelFraudulentOrder(orderId, OrderStatus.CANCELLED);
    return updatedRows > 0 ? "Hủy đơn hàng thành công" : "Không có đơn hàng nào được cập nhật";
}
```

## Edge case

- `orderId` âm hoặc bằng `0`: trả thông báo lỗi `Mã đơn hàng không hợp lệ`, không gọi repository update.
- Đơn hàng đã `DELIVERED`: trả thông báo `Đơn hàng đã giao thành công, không thể hủy`, không cập nhật database.
