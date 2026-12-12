package com.huahua.auth.dto;

import java.util.List;

public record BatchTokenResponse(int count, List<String> tokens) {
}
