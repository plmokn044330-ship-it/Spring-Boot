package com.bumboo.shop.sales;

import com.bumboo.shop.Item.Item;
import com.bumboo.shop.Item.ItemRepository;
import com.bumboo.shop.Member.Member;
import com.bumboo.shop.Member.MemberRepository;
import com.bumboo.shop.Member.MemberService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class SalesController {

    private final ItemRepository itemRepository;
    private final SalesService salesService;
    private final SalesRepository salesRepository;

    @GetMapping("/order/{id}")
    public String orderPage(@PathVariable Long id, Model model){
        Item result = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("해당 아이템이 없습니다."));
        model.addAttribute("item",result);
        return "orderPage.html";
    }

    @PostMapping("/order")
    public String RequestOrder(@ModelAttribute Sales sales, Model model,
       @AuthenticationPrincipal MemberService.CustomUser customUser)
    {

        Long user_id = customUser.getId();
        String user_name = customUser.getUsername();

        salesService.OrderSave(sales,user_id,user_name);

        model.addAttribute("sales",sales);
        return "myPage.html";
    }


    @GetMapping("/order/all")
    String getOrderAll(Model model){

        List<Sales> result = salesRepository.customFindAll();
        model.addAttribute("sales",result);
        return "Admin.html";
    }
}
