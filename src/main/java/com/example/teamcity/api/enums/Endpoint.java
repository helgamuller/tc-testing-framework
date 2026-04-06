package com.example.teamcity.api.enums;

import com.example.teamcity.api.models.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Endpoint {
    BUILD_QUEUE("/app/rest/buildQueue", Build.class),
    BUILD_TYPES("/app/rest/buildTypes", BuildType.class),
    PROJECT("/app/rest/projects", Project.class),
    BUILDS("/app/rest/builds", Build.class),
    PROJECTS("/app/rest/projects", Projects.class),
    USERS("/app/rest/users", UserResponse.class);

    protected final String url;
    protected final Class<? extends BaseModel> modelClass;

}
