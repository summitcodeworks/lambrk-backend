package com.lambrk.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateGroupDto {
    
    @NotBlank(message = "Group name is required")
    private String name;
    
    @NotEmpty(message = "At least one member is required")
    private List<Long> members;
}