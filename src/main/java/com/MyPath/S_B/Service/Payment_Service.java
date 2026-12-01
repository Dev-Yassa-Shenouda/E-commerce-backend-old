package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.PAID.Wallet_Create;
import com.MyPath.S_B.DTOS.returns.Payment_R;
import com.MyPath.S_B.DataBase.Payment_Repo;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import com.MyPath.S_B.Entity.Enum.PaymentMethod;
import com.MyPath.S_B.Entity.Order.PAYMENT;
import com.MyPath.S_B.Exceptions.throwException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class Payment_Service {
    @Autowired
    private Payment_Repo payment_Repo;
    @Autowired
    private Wallet_Service wallet_Service;


    @PreAuthorize("@securityAuth.isAdmin()")
    public List<Payment_R> findAll() {
        return payment_Repo.findAll().stream().map(this::toPayment_R).toList();
    }


    public Payment_R findOne(UUID Id) {
        return payment_Repo.findById(Id).map(this::toPayment_R).orElseThrow(() -> throwException.Global("Payment not found", 404));
    }

    @PreAuthorize("@securityAuth.isOwner_Admin(#Id)")
    public List<Payment_R> findAllByAccount(UUID Id) {
        return payment_Repo.findAllByAccount_Id(Id)
                .stream().map(this::toPayment_R).toList();
    }

    @Transactional
    public PAYMENT payOrder(Wallet_Create walletCreate, PaymentMethod paymentMethod) {
        PAYMENT payment = new PAYMENT();
        if (paymentMethod.equals(PaymentMethod.WALLET)) {
            wallet_Service.transaction(walletCreate);
            payment.setPaidOrNo(PaidOrNo.PAID);
        } else if (paymentMethod.equals(PaymentMethod.CASH)) {
            payment.setPaidOrNo(PaidOrNo.UNPAID);
        } else {
            throw throwException.Global("Payment method not supported", 400);
        }
        payment.setMethod(paymentMethod);
        payment.setAmount(walletCreate.amount());

        return payment;
    }


    private Payment_R toPayment_R(PAYMENT payment) {
        return new Payment_R(
                payment.getId(),
                payment.getAccount().getId(),
                payment.getAccount().getUsername(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getPaidOrNo(),
                payment.getPaymentDate()
        );
    }


//    public PAYMENT payOrder(Payment_Create paymentCreate) {
//        ORDER,order = order_Repo.findById(paymentCreate.orderId()).orElseThrow(() -> throwException.Global("Order not found", 404));
//        Account account = account_Repo.findById(order.getAccount()).orElseThrow(() -> throwException.Global("Account not found", 404));
//        payment_Repo.findByOrder(order).ifPresent(p -> {throw throwException.Global("Order already paid", 400);});
//
//        PAYMENT payment = new PAYMENT();
//        payment.setAccount(account);
//        payment.setOrder(order);
//        payment.setMethod(paymentCreate.method());
//        payment.setPaymentStatus(PaymentStatus.PAID);
//        if (paymentCreate.method().equals(PaymentMethod.CASH)) {
//            order.setPayment(payment);
//            order_Repo.save(order);
//            return payment_Repo.save(payment);
//        }
//        if (paymentCreate.method().equals(PaymentMethod.WALLET)) {
//            Wallet wallet = wallet_Repo.findByAccount(account);
//            double sum = Double.parseDouble(order.getTotalPriceAfterDiscount().replace("$", ""));
//            if (wallet.getBalance() < sum) {
//                throw throwException.Global("Insufficient balance in wallet", 400);
//            }
//            wallet.setBalance(wallet.getBalance() -sum);
//            payment.setAmount(sum);
//            order.setPayment(payment);
//            order_Repo.save(order);
//            return payment_Repo.save(payment);
//        }
//        throw throwException.Global("Payment method not supported", 400);
//    }
}
