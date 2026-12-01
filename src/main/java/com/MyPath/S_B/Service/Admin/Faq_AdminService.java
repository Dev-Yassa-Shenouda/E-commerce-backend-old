package com.MyPath.S_B.Service.Admin;

import com.MyPath.S_B.DTOS.FaqDto;
import com.MyPath.S_B.DataBase.Faq_Repo;
import com.MyPath.S_B.DataBase.Product_Repo;
import com.MyPath.S_B.Entity.Faq;
import com.MyPath.S_B.Entity.Products.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Faq_AdminService {

    private  Faq_Repo faq_repo;
    private Product_Repo product_repo;
    public FaqDto postFaq(UUID productId, FaqDto fawDto) {
        Optional<Product> optionalProduct = product_repo.findById(productId);
        if(optionalProduct.isPresent()){
            Faq faq = new Faq();

            faq.setQuestion(fawDto.getQuestion());
            faq.setAnswer(fawDto.getAnswer());
            faq.setProduct(optionalProduct.get());
            return faq_repo.save(faq).toDto();
        }
        return  null;
    }


}
