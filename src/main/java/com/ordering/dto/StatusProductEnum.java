package com.ordering.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Status order")
public enum StatusProductEnum {

    Pending,
    Approved

}
