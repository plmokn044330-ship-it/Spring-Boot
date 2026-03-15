package com.bumboo.shop.Item;

import com.bumboo.shop.comment.Comment;
import com.bumboo.shop.comment.CommentRepository;
import com.bumboo.shop.sales.Sales;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ItemController {

    private final ItemRepository itemRepository;
    private final ItemService itemService;


    private final CommentRepository commentRepository;
    private final S3Service s3Service;

    @GetMapping("/list")
    public String list(@RequestParam(value = "page", defaultValue = "1") Integer page, Model model) {

        Pageable pageable = PageRequest.of(page-1, 5);
        Page<Item> result;

        result = itemRepository.findPageBy(pageable);
        model.addAttribute("searchKeyword", null);
        model.addAttribute("items", result.getContent());
        model.addAttribute("pageCount", result.getTotalPages());
        return "list.html";
    }

    @GetMapping("/write")
    String write() {
        return "write.html";
    }
    @PostMapping("/add")
    String addPost(@ModelAttribute Item item, Authentication auth) {
        User user = (User)auth.getPrincipal();

        itemService.saveItem(item,user.getUsername());

        return "redirect:/list";
    }

    @GetMapping("/detail/{id}")
    String showDetail(Model model,@PathVariable Long id) throws Exception{

        Item result = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("해당 아이템이 없습니다."));
        List<Comment> comments = commentRepository.findByParentIdOrderByCreatedAtAsc(id);

        model.addAttribute("item", result);
        model.addAttribute("parentId",id);
        model.addAttribute("comments",comments);
        return "detail.html";
    }

    @GetMapping("/edit/{id}")
    String edit(Model model,@PathVariable Long id) throws Exception{
        Item result = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("해당 아이템이 없습니다."));
        model.addAttribute("pre",result);
        return "edit.html";
    }

    @PostMapping("/edit/{id}")
    String editPost(@ModelAttribute Item item, @PathVariable Long id){
        itemService.updateItem(item,id);
        return "redirect:/list";
    }

    @DeleteMapping("/delete")
     ResponseEntity deletePost(@RequestParam Long docid) {
        itemService.deleteItem(docid);
        return ResponseEntity.ok("삭제 성공");
    }

    @GetMapping("/presigned-url")
    @ResponseBody
    public String getURL(@RequestParam String filename){
        // 클라이언트 보안을 위해 서버를 거치지 않고 S3로 직접 업로드하는 Presigned URL 방식 도입
        String result = s3Service.createPresignedUrl("test/" + filename);
        //@ResponseBody를 통해 생성된 Presigned URL을 유저(JS)에 전달
        return result;
    }

    @GetMapping("/search")
    public String search(@RequestParam String keyword, @RequestParam(value = "page", defaultValue = "1") Integer page, Model model) {
        Pageable pageable = PageRequest.of(page-1, 5);
        Page<Item> resultPage = itemRepository.fullTextSearch(keyword, pageable);

        model.addAttribute("items", resultPage.getContent());
        model.addAttribute("pageCount", resultPage.getTotalPages());
        model.addAttribute("searchKeyword", keyword);
        return "list.html";
    }

    @PostMapping("/search")
    public String searchPage(@RequestParam String keyword, @PageableDefault(size = 5) Pageable pageable, Model model) {
        Page<Item> resultPage = itemRepository.fullTextSearch(keyword, pageable);

        model.addAttribute("items", resultPage.getContent());
        model.addAttribute("pageCount", resultPage.getTotalPages());
        model.addAttribute("searchKeyword", keyword);
        return "list.html";
    }


}

