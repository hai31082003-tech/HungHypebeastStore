package fpt.fresher.assignment.dto.customer;

import fpt.fresher.assignment.entity.Order;
import lombok.Data;

@Data
public class OrderStatusUpdateDTO {
    private Order.OrderStatus status;
}