package com.bumboo.shop.sales;

import com.bumboo.shop.Item.ItemRepository;
import com.bumboo.shop.Item.ItemService;
import com.bumboo.shop.Member.Member;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

@Service
@RequiredArgsConstructor
public class SalesService {
    private final SalesRepository salesRepository;
    private final ItemService itemService;

    @Transactional
    public void OrderSave(@ModelAttribute Sales sales,Long user_id, String user_name){
        var member = new Member();
        member.setId(user_id);
        member.setUsername(user_name);
        sales.setMember(member);

        Long ItemID = sales.getItem().getId();
        Integer count = sales.getCount();
        itemService.reduceItemCount(ItemID,count);

        salesRepository.save(sales);
    }

    @Getter
    public static class SalesDTO{
        private String itemName;
        private Integer price;
        private String username;

        public SalesDTO(String itemName, Integer price, String username){
            this.itemName = itemName;
            this.price = price;
            this.username = username;
        }
    }
}

