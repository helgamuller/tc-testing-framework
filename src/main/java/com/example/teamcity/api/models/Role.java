package com.example.teamcity.api.models;

import com.example.teamcity.api.annotations.Optional;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Role extends BaseModel{
    @Optional
    private  String roleId;
    @Optional
    private String scope;
    //@Builder.Default
    //private  String roleId = "SYSTEM_ADMIN";
//    @Builder.Default
//    private String scope  = "g";
}
