package vn.devpro.bookEcommerce.payment.service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import vn.devpro.bookEcommerce.model.OrderStatus;
import vn.devpro.bookEcommerce.model.SaleOrder;
import vn.devpro.bookEcommerce.payment.config.VnpayConfig;
import vn.devpro.bookEcommerce.payment.dto.request.VnpayRequest;
import vn.devpro.bookEcommerce.payment.dto.response.PaymentResult;
import vn.devpro.bookEcommerce.repository.OrderStatusRepository;
import vn.devpro.bookEcommerce.repository.SaleOrderRepository;

@Service
public class VnpayService {

	@Autowired
	private SaleOrderRepository orderRepo;
	
	@Autowired
	private OrderStatusRepository osRepo;
	
    public String createPayment(VnpayRequest paymentRequest) 
    		throws UnsupportedEncodingException {
    	SaleOrder order = orderRepo.findById(paymentRequest.getOrderId()).orElse(null);
    	if(order == null) {
    		return null;
    	}
        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String orderType = "other";

        long amount = 0;
        try {
        	amount = order.getTotal().longValue() * 100;
        } catch (NumberFormatException e) {
        	
            throw new IllegalArgumentException("Số tiền không hợp lệ");
        }

        String bankCode = "";
        String vnp_TxnRef = paymentRequest.getOrderId().toString();
        String vnp_IpAddr = "127.0.0.1";
        String vnp_TmnCode = VnpayConfig.vnp_TmnCode;

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");

        vnp_Params.put("vnp_BankCode", bankCode);
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + vnp_TxnRef);
        vnp_Params.put("vnp_OrderType", orderType);
        vnp_Params.put("vnp_Locale", "vn");
        vnp_Params.put("vnp_ReturnUrl", VnpayConfig.vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

        cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
        Collections.sort(fieldNames);
        
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        for (String fieldName : fieldNames) {
            String fieldValue = vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                hashData.append(fieldName).append('=')
                        .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));
                query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII))
                        .append('=')
                        .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));
                query.append('&');
                hashData.append('&');
            }
        }

        if (query.length() > 0)
            query.setLength(query.length() - 1);
        if (hashData.length() > 0)
            hashData.setLength(hashData.length() - 1);

        String vnp_SecureHash = VnpayConfig.hmacSHA512(VnpayConfig.secretKey, hashData.toString());
        query.append("&vnp_SecureHash=").append(vnp_SecureHash);
        return VnpayConfig.vnp_PayUrl + "?" + query;
    }

    public PaymentResult handlePaymentReturn(HttpServletRequest request) {

        Map<String, String> fields = new HashMap<>();

        Enumeration<String> params = request.getParameterNames();

        while (params.hasMoreElements()) {
            String fieldName = params.nextElement();

            String fieldValue = request.getParameter(fieldName);

            if (fieldValue != null && !fieldValue.isEmpty()) {
                fields.put(fieldName, fieldValue);
            }
        }

        fields.entrySet()
        .stream()
        .sorted(Map.Entry.comparingByKey())
        .forEach(System.out::println);
        // Lấy SecureHash gửi từ VNPay
        String vnpSecureHash = fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");
        
        // Tính lại chữ ký
        String signValue = VnpayConfig.hashAllFields(fields);
        
        Integer orderId = Integer.valueOf(fields.get("vnp_TxnRef"));
        SaleOrder order = orderRepo.findById(orderId).orElse(null);
        // Sai chữ ký
        if (!signValue.equals(vnpSecureHash)) {

            return new PaymentResult(
                    false,
                    orderId,
                    "Chữ ký không hợp lệ"
            );
        }
        if (order == null) {

            return new PaymentResult(
                    false,
                    orderId,
                    "Không tìm thấy đơn hàng"
            );
        }

        String responseCode = fields.get("vnp_ResponseCode");

        if ("00".equals(responseCode)) {

            // Thanh toán thành công

            OrderStatus paidStatus = osRepo.findByName("PAID");

            order.setOrderStatus(paidStatus);

            orderRepo.save(order);

            return new PaymentResult(
                    true,
                    orderId,
                    "Thanh toán thành công"
            );

        } else {

//            OrderStatus failedStatus = osRepo.findByName("PAYMENT_FAILED");
//
//            order.setOrderStatus(failedStatus);
//
//            orderRepo.save(order);

            return new PaymentResult(
                    false,
                    orderId,
                    "Thanh toán thất bại. Mã lỗi: " + responseCode
            );
        }
    }

    
}
