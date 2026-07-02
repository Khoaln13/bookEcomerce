package vn.devpro.bookEcommerce.payment.controller;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.devpro.bookEcommerce.payment.dto.request.VnpayRequest;
import vn.devpro.bookEcommerce.payment.dto.response.PaymentResult;
import vn.devpro.bookEcommerce.payment.service.VnpayService;

@RestController
@RequestMapping("/api/payment/vnpay")
public class VnpayController {

	@Autowired
    private VnpayService vnpayService;
    

    @PostMapping("/create")
    public Map<String, Object> createPayment(
    		@RequestBody VnpayRequest paymentRequest
    		) {
    	Map<String, Object> res = new HashMap<String, Object>();
  
            String paymentUrl;
			try {
				paymentUrl = vnpayService.createPayment(paymentRequest);
				if(paymentUrl == null) {
					res.put("success", false);
					res.put("message", "Có lỗi xảy ra khi thực hiện thanh toán, order null");
				}
				res.put("success", true);
				res.put("paymentUrl" , paymentUrl);
			} catch (UnsupportedEncodingException e) {
				res.put("success", false);
				res.put("message", "Có lỗi xảy ra khi thực hiện thanh toán");
			}
            
            return res;
        
    }

    @GetMapping("/return")
    public void returnPayment(HttpServletRequest request,
                              HttpServletResponse response) throws IOException {

        PaymentResult result = vnpayService.handlePaymentReturn(request);

        if (result.isSuccess()) {

            response.sendRedirect(
                    "http://localhost:9090/customer/pages/payment-result.html?status=success&id="
                            + result.getOrderId());

        } else {
        	
        	String message = URLEncoder.encode(
        			result.getMessage(),
        	        StandardCharsets.UTF_8);

            response.sendRedirect(
                    "http://localhost:9090/customer/pages/payment-result.html?status=failed&id="
                            + result.getOrderId() + "&message=" + message  );

        }

    }
}
