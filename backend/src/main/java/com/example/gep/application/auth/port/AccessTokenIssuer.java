package com.example.gep.application.auth.port;

import com.example.gep.application.auth.AccessToken;
import com.example.gep.domain.user.UserAccount;

/** Output port: creates a signed access token (a JWT in the infrastructure adapter). */
public interface AccessTokenIssuer {

    AccessToken issue(UserAccount account);
}
