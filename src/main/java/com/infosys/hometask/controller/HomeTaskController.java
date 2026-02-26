package com.infosys.hometask.controller;

import com.infosys.hometask.dto.FieldDataResponse;
import com.infosys.hometask.service.HomeTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HomeTaskController {

    private final HomeTaskService homeTaskService;

    @GetMapping("/GetItemsFromField")
    public FieldDataResponse getItemsFromField(@RequestParam String fieldName) {
        return homeTaskService.getItemsFromField(fieldName);
    }
}
