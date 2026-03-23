package com.example.BaiTap2.controller;

import com.example.BaiTap2.model.CartItem;
import com.example.BaiTap2.model.Order;
import com.example.BaiTap2.model.OrderDetail;
import com.example.BaiTap2.model.Product;
import com.example.BaiTap2.repository.OrderDetailRepository;
import com.example.BaiTap2.repository.OrderRepository;
import com.example.BaiTap2.repository.ProductRepository;
import com.example.BaiTap2.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "cart/view";
    }

    @PostMapping("/add/{id}")
    public String addCart(@PathVariable("id") Integer id) {
        Product product = productRepository.findById(id).orElseThrow();
        CartItem item = new CartItem(product.getId(), product.getName(), product.getPrice(), 1, product.getImage());
        cartService.add(item);
        return "redirect:/cart";
    }

    @PostMapping("/update/{id}")
    public String updateCart(@PathVariable("id") Integer id, @RequestParam("quantity") int quantity) {
        cartService.update(id, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String removeCart(@PathVariable("id") Integer id) {
        cartService.remove(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clear();
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        if (cartService.getItems().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "cart/checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("customerName") String customerName,
                                  @RequestParam("phone") String phone,
                                  @RequestParam("address") String address) {
        if (cartService.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setTotalAmount(cartService.getAmount());
        order.setOrderDate(new Date());

        order = orderRepository.save(order);

        for (CartItem item : cartService.getItems()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(productRepository.findById(item.getProductId()).orElse(null));
            detail.setPrice(Double.valueOf(item.getPrice()));
            detail.setQuantity(item.getQuantity());
            orderDetailRepository.save(detail);
        }

        cartService.clear();

        return "redirect:/products?checkoutSuccess";
    }
}
