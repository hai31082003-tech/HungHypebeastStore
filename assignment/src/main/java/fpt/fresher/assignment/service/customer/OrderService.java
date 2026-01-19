package fpt.fresher.assignment.service.customer;

import fpt.fresher.assignment.dto.customer.CheckoutRequestDTO;
import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.entity.Order;

public interface OrderService {
    OrderResponseDTO createOrder(CheckoutRequestDTO dto);
    void confirmPayment(String orderCode);
    OrderResponseDTO getOrderByCode(String orderCode);
}