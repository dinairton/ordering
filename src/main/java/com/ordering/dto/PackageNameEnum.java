package com.ordering.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Package names")
public enum PackageNameEnum {

    Internet_250Mbps,
    Internet_1Gbps,
    TV_90_Channels,
    TV_140_Channels,
    Telephony_Free_On_net_Calls,
    Telephony_Unlimited_Calls,
    Mobile_Prepaid,
    Mobile_Postpaid;

}
