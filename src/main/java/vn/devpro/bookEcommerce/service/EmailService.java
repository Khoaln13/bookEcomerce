package vn.devpro.bookEcommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.model.SaleOrder;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOrderEmail(SaleOrder saleOrder) {

        if(saleOrder.getCustomerEmail() == null
                || saleOrder.getCustomerEmail().isBlank()) {
            return;
        }

        String subject = "Xac nhan dat hang";

        String body =
                "Xin chao " + saleOrder.getCustomerName()
                + "\n\nMa don hang: " + saleOrder.getCode()
                + "\nTong tien: " + saleOrder.getTotal()
                + "\n\nBan co the dung ma don hang nay de tra cuu don hang."
                + "\n\nCam on ban da mua hang.";

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(saleOrder.getCustomerEmail());

        message.setSubject(subject);

        message.setText(body);

        mailSender.send(message);
    }
}
