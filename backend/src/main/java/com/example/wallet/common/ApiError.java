package com.example.wallet.common;

import org.springframework.http.HttpStatus;

public record ApiError(HttpStatus status, String message) {}
