package com.goodsmanagement.controller;

import com.goodsmanagement.model.Customer;
import com.goodsmanagement.repository.CustomerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Customer management controller (mirrors ManageCustomer).
 */
@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public String listCustomers(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("customers", customerRepository.findAllByOrderByIdAsc());
        Customer formCustomer = editId != null
                ? customerRepository.findById(editId).orElse(new Customer())
                : new Customer();
        model.addAttribute("formCustomer", formCustomer);
        model.addAttribute("isEdit", formCustomer.getId() != null);
        return "customers";
    }

    @PostMapping
    public String saveOrUpdateCustomer(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String mobileNumber,
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        if (!StringUtils.hasText(name) || !StringUtils.hasText(mobileNumber) || !StringUtils.hasText(email)) {
            redirectAttributes.addFlashAttribute("error", "All customer fields are required.");
            return "redirect:/customers" + (id != null ? "?editId=" + id : "");
        }

        Customer customer = id != null
                ? customerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Customer not found."))
                : new Customer();
        customer.setName(name.trim());
        customer.setMobileNumber(mobileNumber.trim());
        customer.setEmail(email.trim());
        customerRepository.save(customer);

        redirectAttributes.addFlashAttribute("success",
                id == null ? "Customer added successfully." : "Customer updated successfully.");
        return "redirect:/customers";
    }
}
