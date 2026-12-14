package com.example.gep.application.auth;

import com.example.gep.domain.user.UserAccount;

/** Output of a successful login: who logged in and their token. */
public record AuthenticationResult(UserAccount account, AccessToken token) {
}
