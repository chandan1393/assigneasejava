package com.assignease.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.assignease.entity.Assignment;
import com.assignease.entity.Payment;
import com.assignease.entity.User;
import com.assignease.repository.AssignmentRepository;
import com.assignease.repository.PaymentRepository;
import com.assignease.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    public Map<String, Object> createOrder(Long assignmentId, String studentEmail) throws Exception {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (assignment.getPrice() == null || assignment.getPrice() <= 0) {
            throw new RuntimeException("Assignment price not set by admin yet");
        }

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Create Razorpay order via REST API
        long amountInPaise = (long) (assignment.getPrice() * 100);
        String orderId = createRazorpayOrder(amountInPaise);

        // Save payment record
        Payment payment = Payment.builder()
                .assignment(assignment)
                .student(student)
                .amount(assignment.getPrice())
                .razorpayOrderId(orderId)
                .status(Payment.PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("amount", amountInPaise);
        response.put("currency", "INR");
        response.put("keyId", razorpayKeyId);
        response.put("assignmentTitle", assignment.getTitle());
        return response;
    }

    public void verifyAndCapturePayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) throws Exception {
        // Verify signature
        String data = razorpayOrderId + "|" + razorpayPaymentId;
        String generatedSignature = hmacSHA256(data, razorpayKeySecret);

        if (!generatedSignature.equals(razorpaySignature)) {
            throw new RuntimeException("Payment verification failed - invalid signature");
        }

        // Update payment record
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new RuntimeException("Payment record not found"));

        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(razorpaySignature);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        log.info("Payment verified successfully: {}", razorpayPaymentId);
    }

    private String createRazorpayOrder(long amountInPaise) throws Exception {
        // Using Razorpay REST API directly
        String credentials = java.util.Base64.getEncoder()
                .encodeToString((razorpayKeyId + ":" + razorpayKeySecret).getBytes());

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "rcpt_" + System.currentTimeMillis());

        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create("https://api.razorpay.com/v1/orders"))
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(orderRequest.toString()))
                .build();

        java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
        JSONObject responseJson = new JSONObject(response.body());
        return responseJson.getString("id");
    }

    private String hmacSHA256(String data, String secret) throws Exception {
		/*
		 * Mac mac = Mac.getInstance("HmacSHA256"); SecretKeySpec secretKey = new
		 * SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		 * mac.init(secretKey); byte[] hash =
		 * mac.doFinal(data.getBytes(StandardCharsets.UTF_8)); return
		 * HexFormat.of().formatHex(hash);
		 */
    	
    	return null;
    }
}
