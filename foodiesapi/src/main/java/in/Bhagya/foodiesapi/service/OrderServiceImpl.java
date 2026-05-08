package in.Bhagya.foodiesapi.service;


import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import in.Bhagya.foodiesapi.entity.OrderEntity;
import in.Bhagya.foodiesapi.io.OrderRequest;
import in.Bhagya.foodiesapi.io.OrderResponse;
import in.Bhagya.foodiesapi.repository.CartRepository;
import in.Bhagya.foodiesapi.repository.OrderRepository;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service

public class OrderServiceImpl implements OrderService{
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private  UserService userService;
    @Autowired
    private  OrderRepository orderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Value("${razorpay_key}")
    private String RAZORPAY_KEY;
    @Value("${razorpay_secret}")
    private String RAZORPAY_SECRET_KEY;
    @Override
    public OrderResponse createOrderWithPayment(OrderRequest request) throws RazorpayException {

        // Use the total amount passed from the frontend (which includes tax and shipping)
        double totalAmount = request.getAmount();
        log.info("Received order total: {} rupees", totalAmount);

        // Validate amount before calling Razorpay (minimum ₹1)
        if (totalAmount < 1.0) {
            throw new IllegalArgumentException("Order amount must be at least ₹1. Received: " + totalAmount);
        }

        // Create Razorpay order FIRST before saving to DB
        RazorpayClient razorpayClient = new RazorpayClient(RAZORPAY_KEY, RAZORPAY_SECRET_KEY);
        JSONObject orderRequest = new JSONObject();
        // Razorpay requires amount in paise (smallest currency unit), so multiply rupees by 100
        long amountInPaise = (long) (totalAmount * 100);
        log.info("Sending to Razorpay: {} paise", amountInPaise);
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);
        Order razorpayOrder = razorpayClient.orders.create(orderRequest);

        // Only save to DB after Razorpay order is successfully created
        OrderEntity newOrder = convertToEntity(request, totalAmount);
        String loggedInUserId = userService.findByUserId();
        newOrder.setUserId(loggedInUserId);
        newOrder.setRazorpayOrderId(razorpayOrder.get("id"));
        newOrder = orderRepository.save(newOrder);
        return convertToResponse(newOrder);
    }

    @Override
    public void verifyPayment(Map<String, String> paymentData, String status) {
        String razorpayOrderId =  paymentData.get("razorpay_order_id");
        OrderEntity existingOrder = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(()->new RuntimeException("Order not found"));
        existingOrder.setPaymentStatus(status);
        existingOrder.setRazorpaySignature(paymentData.get("razorpay_signature"));
        existingOrder.setRazorpayPaymentId(paymentData.get("razorpay_payment_id"));
        orderRepository.save(existingOrder);
        if("paid".equalsIgnoreCase(status)){
            cartRepository.deleteByUserId(existingOrder.getUserId());
        }




    }

    @Override
    public void removeOrder(String orderId) {
        orderRepository.deleteById(orderId);

    }

    @Override
    public List<OrderResponse> getOrdersOfAllUsers() {
        List<OrderEntity> list = orderRepository.findAll();
        return list.stream().map(entity -> convertToResponse(entity)).collect(Collectors.toList());
    }

    @Override
    public void updateOrderStatus(String orderId, String status) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(()-> new RuntimeException("Order not found"));
        entity.setOrderStatus(status);
        orderRepository.save(entity);
    }


    @Override
    public List<OrderResponse> getUserOrders(String userId) {
        String loggedInUserId = userService.findByUserId();
        List<OrderEntity> list = orderRepository.findByUserId(loggedInUserId);
        return list.stream().map(entity -> convertToResponse(entity)).collect(Collectors.toList());
    }

    private OrderResponse convertToResponse(OrderEntity newOrder) {
        return OrderResponse.builder()
                .id(newOrder.getId())
                .amount(newOrder.getAmount())
                .userAddress(newOrder.getUserAddress())
                .userId(newOrder.getUserId())
                .razorpayOrderId(newOrder.getRazorpayOrderId())
                .paymentStatus(newOrder.getOrderStatus())
                .orderStatus(newOrder.getOrderStatus())
                .email(newOrder.getEmail())
                .phoneNumber(newOrder.getPhoneNumber())
                .orderedItems(newOrder.getOrderedItems())
                .build();

    }

    private OrderEntity convertToEntity(OrderRequest request, double totalAmount) {
        return OrderEntity.builder()
                .userAddress(request.getUserAddress())
                .amount(totalAmount)
                .orderedItems(request.getOrderedItems())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .orderStatus(request.getOrderStatus())
                .build();
    }
}
