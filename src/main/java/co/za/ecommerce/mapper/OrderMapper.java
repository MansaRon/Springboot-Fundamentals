package co.za.ecommerce.mapper;

import co.za.ecommerce.dto.order.*;
import co.za.ecommerce.model.Product;
import co.za.ecommerce.model.User;
import co.za.ecommerce.model.order.Address;
import co.za.ecommerce.model.order.Order;
import co.za.ecommerce.model.order.OrderItems;
import co.za.ecommerce.model.order.OrderStatusHistory;
import co.za.ecommerce.model.order.PaymentDetails;
import co.za.ecommerce.model.order.Refund;
import co.za.ecommerce.utils.DateUtil;

import java.util.List;
import java.util.stream.Collectors;

public class OrderMapper {

    public static OrderDTO mapToOrderDTO(Order order) {
        if (order == null) return null;

        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId() != null ? order.getId().toHexString() : null);
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setCustomerInfo(toUserDTO(order.getCustomerInfo()));
        dto.setOrderItems(order.getOrderItems().stream().map(OrderMapper::mapToOrderItemsDTO).collect(Collectors.toList()));
        dto.setPaymentDetails(mapToPaymentDetailsDTO(order.getPaymentDetails()));
        dto.setShippingAddress(toAddressDTO(order.getShippingAddress()));
        dto.setBillingAddress(toAddressDTO(order.getBillingAddress()));
        dto.setOrderStatus(order.getOrderStatus().toString());
        dto.setShippingMethod(order.getShippingMethod());
        dto.setEstimatedDeliveryDate(order.getEstimatedDeliveryDate());
        dto.setDeliveredDate(order.getDeliveredDate());
        dto.setSubtotal(order.getSubtotal());
        dto.setDiscount(order.getDiscount());
        dto.setTax(order.getTax());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setTransactionId(order.getTransactionId());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setShippingCost(order.getShippingCost());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setShippedDate(order.getShippedDate());
        dto.setStatusHistory(toStatusHistoryDTOList(order.getStatusHistory()));
        dto.setRefunds(toRefundDTOList(order.getRefunds()));
        dto.setDeleted(order.isDeleted());
        dto.setDeletedAt(order.getDeletedAt());

        return dto;
    }

    public static OrderTrackingDTO toTrackingDTO(Order order) {
        if (order == null) return null;
        return OrderTrackingDTO.builder()
                .orderNumber(order.getOrderNumber())
                .currentStatus(order.getOrderStatus() != null ? order.getOrderStatus().name() : null)
                .shippingMethod(order.getShippingMethod())
                .placedAt(order.getCreatedAt())
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                .shippedDate(order.getShippedDate())
                .deliveredDate(order.getDeliveredDate())
                .history(toStatusHistoryDTOList(order.getStatusHistory()))
                .build();
    }

    private static List<OrderStatusHistoryDTO> toStatusHistoryDTOList(List<OrderStatusHistory> history) {
        if (history == null) return null;
        return history.stream().map(OrderMapper::toStatusHistoryDTO).collect(Collectors.toList());
    }

    private static OrderStatusHistoryDTO toStatusHistoryDTO(OrderStatusHistory entry) {
        if (entry == null) return null;
        return OrderStatusHistoryDTO.builder()
                .status(entry.getStatus() != null ? entry.getStatus().name() : null)
                .timestamp(entry.getTimestamp())
                .notes(entry.getNotes())
                .updatedBy(entry.getUpdatedBy())
                .build();
    }

    public static List<RefundDTO> toRefundDTOList(List<Refund> refunds) {
        if (refunds == null) return List.of();
        return refunds.stream().map(OrderMapper::toRefundDTO).collect(Collectors.toList());
    }

    private static RefundDTO toRefundDTO(Refund refund) {
        if (refund == null) return null;
        return RefundDTO.builder()
                .id(refund.getId() != null ? refund.getId().toHexString() : null)
                .amount(refund.getAmount())
                .reason(refund.getReason())
                .status(refund.getStatus() != null ? refund.getStatus().name() : null)
                .createdAt(refund.getCreatedAt())
                .processedBy(refund.getProcessedBy())
                .build();
    }

    private static CustomerDTO toUserDTO(User user) {
        if (user == null) return null;
        CustomerDTO dto = new CustomerDTO();
        dto.setId(user.getId() != null ? user.getId().toHexString() : null);
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        return dto;
    }

    private static AddressDTO toAddressDTO(Address address) {
        if (address == null) return null;
        AddressDTO dto = new AddressDTO();
        dto.setFullName(address.getFullName());
        dto.setPhoneNumber(address.getPhoneNumber());
        dto.setEmail(address.getEmail());
        dto.setApartment(address.getApartment());
        dto.setStreetAddress(address.getStreetAddress());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setCountry(address.getCountry());
        dto.setPostalCode(address.getPostalCode());
        return dto;
    }

    public static OrderItemsDTO mapToOrderItemsDTO(OrderItems orderItems) {
        if (orderItems == null) return null;
        OrderItemsDTO dto = new OrderItemsDTO();
        dto.setId(orderItems.getId() != null ? orderItems.getId().toHexString() : null);
        dto.setCreatedAt(orderItems.getCreatedAt());
        dto.setUpdatedAt(orderItems.getUpdatedAt());
        // Prefer the snapshot captured on the item at order time; fall back to the live
        // product (a @DBRef) for older orders that predate the snapshot. A deleted product
        // resolves to null, so a snapshot-less item shows a placeholder.
        Product product = orderItems.getProduct();
        String title = orderItems.getProductTitle() != null
                ? orderItems.getProductTitle()
                : (product != null ? product.getTitle() : "[Deleted product]");
        List<String> images = orderItems.getImageUrls() != null
                ? orderItems.getImageUrls()
                : (product != null ? product.getImageUrls() : null);
        dto.setProductTitle(title);
        dto.setImageUrls(images);
        dto.setProductId(product != null && product.getId() != null ? product.getId().toHexString() : null);
        dto.setQuantity(orderItems.getQuantity());
        dto.setUnitPrice(orderItems.getUnitPrice());
        dto.setTotalPrice(orderItems.getTotalPrice());
        dto.setDiscount(orderItems.getDiscount());
        dto.setTax(orderItems.getTax());

        return dto;
    }

    public static PaymentDTO mapToPaymentDetailsDTO(PaymentDetails paymentDetails) {
        if (paymentDetails == null) return null;
        return PaymentDTO.builder()
                .paymentMethod(paymentDetails.getPaymentMethod())
                .paymentDate(paymentDetails.getPaymentDate())
                .paymentStatus(paymentDetails.getPaymentStatus())
                .transactionId(paymentDetails.getTransactionId())
                .build();
    }
}
