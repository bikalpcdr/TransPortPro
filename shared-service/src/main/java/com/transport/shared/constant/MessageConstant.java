package com.transport.shared.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageConstant {
    public static final String SUCCESS_TEMPLATE = "%s %s successfully!";
    public static final String CREATED = "created";
    public static final String UPDATED = "updated";
    public static final String DELETED = "deleted";
    public static final String FETCHED = "fetched";
    public static final String CHECKED = "checked";
    public static final String USER = "User";
    public static final String PASSWORD = "password";
    public static final String USER_STATS = "user stats";

    //auth
    public static final String LOGIN = "login";
    public static final String REGISTER = "registered";
    public static final String LOGOUT = "login";
    public static final String REFRESH = "refresh";
}
