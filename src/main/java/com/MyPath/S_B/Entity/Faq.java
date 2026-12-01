package com.MyPath.S_B.Entity;

import com.MyPath.S_B.DTOS.FaqDto;
import com.MyPath.S_B.Entity.Products.Product;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Data
@Entity
@Table(name = "FAQ")
public class Faq {
    @Id
    @GeneratedValue(generator = "UUID")
    private UUID id;

    private String question;
    private String answer;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Product product;

    public FaqDto toDto() {
        FaqDto faqDto = new FaqDto();
        faqDto.setId(id);
        faqDto.setQuestion(question);
        faqDto.setAnswer(answer);
        faqDto.setProductId(product.getId());
        return faqDto;
    }

    public FaqDto getFaqDto() {
        FaqDto faqDto = new FaqDto();
        faqDto.setId(id);
        faqDto.setQuestion(question);
        faqDto.setAnswer(answer);
        faqDto.setProductId(product.getId());
        return faqDto;
    }
}
