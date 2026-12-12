package com.framework.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Maps to the JSON shape of a post. Null fields are left out when sending. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Post(Integer id, Integer userId, String title, String body) { }
