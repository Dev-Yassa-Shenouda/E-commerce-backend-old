package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface Faq_Repo extends JpaRepository<Faq, UUID> {

    List<Faq> findAllByProductId(UUID productId);
}
